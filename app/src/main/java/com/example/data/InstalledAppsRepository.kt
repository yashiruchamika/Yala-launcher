package com.example.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.Process
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.AppUsageSnapshot
import com.example.model.DeviceTelemetry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class InstalledAppsRepository(private val context: Context) {

    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun loadLaunchableApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val selfPackage = context.packageName
        val seenKeys = HashSet<String>()

        resolveInfos
            .mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                val pkg = activityInfo.packageName
                if (pkg == selfPackage) return@mapNotNull null
                val key = "$pkg/${activityInfo.name}"
                if (!seenKeys.add(key)) return@mapNotNull null

                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                val appInfo = activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                val pkgInfo = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getPackageInfo(pkg, 0)
                    }
                }.getOrNull()

                val iconBitmap = iconCache.getOrPut(key) {
                    val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
                    drawableToImageBitmap(drawable)
                }

                AppItem(
                    packageName = pkg,
                    activityName = activityInfo.name,
                    originalLabel = label,
                    category = resolveCategory(appInfo, pkg, label),
                    installTime = pkgInfo?.firstInstallTime ?: 0L,
                    updateTime = pkgInfo?.lastUpdateTime ?: 0L,
                    isSystemApp = isSystem,
                    icon = iconBitmap
                )
            }
            .sortedBy { it.originalLabel.lowercase() }
    }

    fun launchApp(app: AppItem): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (fallback != null) {
                runCatching {
                    context.startActivity(fallback)
                    true
                }.getOrDefault(false)
            } else {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun openSystemSettings(action: String) {
        val intent = Intent(action).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWebUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun hasUsageAccess(): Boolean {
        return runCatching {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
    }

    fun openUsageAccessSettings() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
            .onFailure { openAppInfo(context.packageName) }
    }

    suspend fun queryDeviceUsageStats(daysBack: Int = 7): Map<String, AppUsageSnapshot> = withContext(Dispatchers.IO) {
        if (!hasUsageAccess()) return@withContext emptyMap()
        runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return@runCatching emptyMap()
            val end = System.currentTimeMillis()
            val start = end - daysBack.toLong() * 24L * 60L * 60L * 1000L

            val counts = HashMap<String, Int>()
            val lastUsed = HashMap<String, Long>()
            val fgMinutes = HashMap<String, Int>()

            // Count actual foreground transition events for accurate open frequency
            val events = usm.queryEvents(start, end)
            val event = UsageEvents.Event()
            var lastForegroundPkg: String? = null
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                val isResume = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
                } else {
                    @Suppress("DEPRECATION")
                    event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
                }
                if (isResume) {
                    if (pkg != lastForegroundPkg) {
                        counts[pkg] = (counts[pkg] ?: 0) + 1
                        lastForegroundPkg = pkg
                    }
                    val prevLast = lastUsed[pkg] ?: 0L
                    if (event.timeStamp > prevLast) {
                        lastUsed[pkg] = event.timeStamp
                    }
                }
            }

            // Also incorporate aggregate lastTimeUsed and foreground time
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_WEEKLY, start, end).orEmpty()
            stats.forEach { usage ->
                val pkg = usage.packageName ?: return@forEach
                val prevLast = lastUsed[pkg] ?: 0L
                if (usage.lastTimeUsed > prevLast) {
                    lastUsed[pkg] = usage.lastTimeUsed
                }
                val mins = (usage.totalTimeInForeground / 60_000L).toInt().coerceAtLeast(0)
                if (mins > (fgMinutes[pkg] ?: 0)) {
                    fgMinutes[pkg] = mins
                }
            }

            val allPkgs = counts.keys + lastUsed.keys
            buildMap {
                allPkgs.forEach { pkg ->
                    val count = counts[pkg] ?: 0
                    val last = lastUsed[pkg] ?: 0L
                    val mins = fgMinutes[pkg] ?: 0
                    if (count > 0 || mins > 0) {
                        put(
                            pkg,
                            AppUsageSnapshot(
                                launchCount = if (count > 0) count else if (mins > 0) 1 else 0,
                                lastUsedAt = last,
                                totalForegroundMinutes = mins
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun readDeviceTelemetry(): DeviceTelemetry {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val batteryPct = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 100
        val isCharging = batteryManager?.isCharging ?: false

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.totalBytes
        val availBytes = statFs.availableBytes
        val gbDiv = 1024.0 * 1024.0 * 1024.0

        val uptimeMinutes = (SystemClock.elapsedRealtime() / 60_000L).coerceAtLeast(0L)
        val hours = uptimeMinutes / 60L
        val mins = uptimeMinutes % 60L
        val uptimeStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

        val networkLabel = runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
            when {
                caps == null -> "Offline"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "Connected"
            }
        }.getOrDefault("Unavailable")

        return DeviceTelemetry(
            batteryPercent = batteryPct,
            isCharging = isCharging,
            freeStorageGb = availBytes / gbDiv,
            totalStorageGb = totalBytes / gbDiv,
            uptimeFormatted = uptimeStr,
            networkLabel = networkLabel
        )
    }

    private fun resolveCategory(appInfo: ApplicationInfo, pkg: String, label: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.NEWS_INFO
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS,
                ApplicationInfo.CATEGORY_ACCESSIBILITY -> return AppCategory.TOOLS
            }
        }
        @Suppress("DEPRECATION")
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
            return AppCategory.GAMES
        }

        val combined = "${pkg.lowercase()} ${label.lowercase()}"
        return when {
            combined.containsAny(
                "game", "chess", "puzzle", "arcade", "racing", "casino", "playgames", "solitaire"
            ) -> AppCategory.GAMES
            combined.containsAny(
                "messaging", "messages", "dialer", "phone", "contacts", "whatsapp",
                "telegram", "discord", "instagram", "facebook", "snapchat", "signal",
                "slack", "teams", "zoom", "meet", "chat", "sms", "mms"
            ) -> AppCategory.SOCIAL
            combined.containsAny(
                "music", "camera", "gallery", "photos", "youtube", "spotify",
                "netflix", "twitch", "vlc", "podcast", "radio", "video", "recorder", "player"
            ) -> AppCategory.MEDIA
            combined.containsAny(
                "calendar", "docs", "sheets", "slides", "notes", "keep", "mail",
                "gmail", "outlook", "drive", "notion", "trello", "todo", "task", "office", "pdf"
            ) -> AppCategory.PRODUCTIVITY
            combined.containsAny(
                "news", "reddit", "reader", "kindle", "pocket", "medium", "wiki", "weather"
            ) -> AppCategory.NEWS_INFO
            combined.containsAny(
                "settings", "calculator", "clock", "alarm", "files", "maps",
                "browser", "chrome", "firefox", "edge", "compass", "flashlight", "terminal", "vending"
            ) -> AppCategory.TOOLS
            else -> AppCategory.OTHER
        }
    }

    private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }

    private fun drawableToImageBitmap(drawable: Drawable?): ImageBitmap {
        if (drawable == null) {
            return Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).asImageBitmap()
        }
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap.asImageBitmap()
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(192) ?: 128
        val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(192) ?: 128
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
