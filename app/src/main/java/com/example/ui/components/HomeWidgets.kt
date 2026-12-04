package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.DeviceTelemetry
import com.example.model.HomeWidgetId
import com.example.model.LauncherPreferences
import com.example.model.QuickNoteItem
import java.util.Locale

@Composable
fun HomeWidgetSection(
    widgetId: HomeWidgetId,
    preferences: LauncherPreferences,
    pinnedApps: List<AppItem>,
    mostUsedApps: List<AppItem>,
    hasUsageAccess: Boolean,
    availableTags: List<String>,
    activeTagFilter: String?,
    telemetry: DeviceTelemetry,
    quickNotes: List<QuickNoteItem>,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onOpenDrawerWithTag: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenMostUsedDrawer: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onAddQuickNote: (String) -> Unit,
    onToggleQuickNote: (String) -> Unit,
    onDeleteQuickNote: (String) -> Unit,
    onOpenSystemSettings: (String) -> Unit,
    onOpenCustomize: () -> Unit
) {
    when (widgetId) {
        HomeWidgetId.PINNED_FAVORITES -> PinnedFavoritesWidget(
            pinnedApps = pinnedApps,
            preferences = preferences,
            onLaunchApp = onLaunchApp,
            onLongPressApp = onLongPressApp,
            onOpenDrawer = onOpenDrawer
        )
        HomeWidgetId.MOST_USED -> MostFrequentWidget(
            mostUsedApps = mostUsedApps,
            hasUsageAccess = hasUsageAccess,
            preferences = preferences,
            onLaunchApp = onLaunchApp,
            onLongPressApp = onLongPressApp,
            onOpenMostUsedDrawer = onOpenMostUsedDrawer,
            onRequestUsageAccess = onRequestUsageAccess,
            onOpenDrawer = onOpenDrawer
        )
        HomeWidgetId.TAG_FILTERS -> TagFiltersWidget(
            availableTags = availableTags,
            activeTagFilter = activeTagFilter,
            cornerRadiusDp = preferences.cardCornerRadiusDp,
            surfaceOpacity = preferences.surfaceOpacity,
            onTagClick = onOpenDrawerWithTag
        )
        HomeWidgetId.DEVICE_PULSE -> DevicePulseWidget(
            telemetry = telemetry,
            cornerRadiusDp = preferences.cardCornerRadiusDp,
            surfaceOpacity = preferences.surfaceOpacity
        )
        HomeWidgetId.FOCUS_SCRATCHPAD -> FocusScratchpadWidget(
            notes = quickNotes,
            cornerRadiusDp = preferences.cardCornerRadiusDp,
            surfaceOpacity = preferences.surfaceOpacity,
            onAddNote = onAddQuickNote,
            onToggleNote = onToggleQuickNote,
            onDeleteNote = onDeleteQuickNote
        )
        HomeWidgetId.QUICK_ACTIONS -> QuickActionsWidget(
            cornerRadiusDp = preferences.cardCornerRadiusDp,
            surfaceOpacity = preferences.surfaceOpacity,
            onOpenSystemSettings = onOpenSystemSettings,
            onOpenCustomize = onOpenCustomize
        )
    }
}

@Composable
private fun MostFrequentWidget(
    mostUsedApps: List<AppItem>,
    hasUsageAccess: Boolean,
    preferences: LauncherPreferences,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onOpenMostUsedDrawer: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val liveDotAlpha by pulseTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    val cols = preferences.favoritesColumns.coerceIn(3, 6)
    val displayedApps = remember(mostUsedApps, cols) {
        mostUsedApps.take((cols * 2).coerceAtMost(8))
    }
    val topCount = displayedApps.firstOrNull()?.launchCount?.coerceAtLeast(1) ?: 1

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f))
            .testTag("most_frequent_widget"),
        shape = RoundedCornerShape(preferences.cardCornerRadiusDp.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = preferences.surfaceOpacity),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.most_used_title).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .alpha(liveDotAlpha)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (hasUsageAccess) "LIVE • SYNC" else "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!hasUsageAccess) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onRequestUsageAccess)
                                .testTag("most_frequent_sync_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sync,
                                    contentDescription = "Enable system usage sync",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Sync",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenMostUsedDrawer)
                            .testTag("most_frequent_all_button")
                    ) {
                        Text(
                            text = "Rank",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (displayedApps.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f))
                        .clickable(onClick = onOpenDrawer)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Open apps to build your real-time most frequent grid.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                val rows = displayedApps.chunked(cols)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEachIndexed { rowIdx, rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowApps.forEachIndexed { colIdx, app ->
                                val rank = rowIdx * cols + colIdx + 1
                                val share = (app.launchCount.toFloat() / topCount.toFloat()).coerceIn(0.15f, 1f)
                                Box(modifier = Modifier.weight(1f)) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AppIconGridItem(
                                            app = app,
                                            iconShape = preferences.iconShape,
                                            iconSize = preferences.iconSize,
                                            showLabel = preferences.showPinnedLabels,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onLongPressApp(app) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.68f)
                                                .height(3.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(share)
                                                    .height(3.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (rank == 1) {
                                                            MaterialTheme.colorScheme.primary
                                                        } else {
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                                        }
                                                    )
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = if (rank == 1) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f)
                                        },
                                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.2f)),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 2.dp, end = 4.dp)
                                    ) {
                                        Text(
                                            text = if (rank == 1) "#1 · ${app.launchCount}×" else "${app.launchCount}×",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = if (rank == 1) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            },
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            repeat(cols - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinnedFavoritesWidget(
    pinnedApps: List<AppItem>,
    preferences: LauncherPreferences,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onOpenDrawer: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(preferences.cardCornerRadiusDp.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = preferences.surfaceOpacity),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.favorites_title).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenDrawer)
                        .testTag("open_all_apps_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "All apps",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.all_apps),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (pinnedApps.isEmpty()) {
                Text(
                    text = "Long-press any app in All Apps to pin it to your home screen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                val cols = preferences.favoritesColumns.coerceIn(3, 6)
                val rows = pinnedApps.chunked(cols)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowApps.forEach { app ->
                                AppIconGridItem(
                                    app = app,
                                    iconShape = preferences.iconShape,
                                    iconSize = preferences.iconSize,
                                    showLabel = preferences.showPinnedLabels,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongPressApp(app) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TagFiltersWidget(
    availableTags: List<String>,
    activeTagFilter: String?,
    cornerRadiusDp: Float,
    surfaceOpacity: Float,
    onTagClick: (String) -> Unit
) {
    val chips = remember(availableTags) {
        val baseCategories = listOf(
            AppCategory.PRODUCTIVITY.displayName,
            AppCategory.SOCIAL.displayName,
            AppCategory.MEDIA.displayName,
            AppCategory.TOOLS.displayName,
            AppCategory.GAMES.displayName
        )
        (availableTags.map { "#$it" to it } + baseCategories.map { it to it }).distinctBy { it.second }
    }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(chips, key = { it.second }) { (display, value) ->
            val selected = activeTagFilter.equals(value, ignoreCase = true)
            FilterChip(
                selected = selected,
                onClick = { onTagClick(value) },
                label = {
                    Text(
                        text = display,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Label,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                },
                shape = RoundedCornerShape((cornerRadiusDp * 0.7f).dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = surfaceOpacity),
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    iconColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = Color.White.copy(alpha = 0.14f)
                )
            )
        }
    }
}

@Composable
private fun DevicePulseWidget(
    telemetry: DeviceTelemetry,
    cornerRadiusDp: Float,
    surfaceOpacity: Float
) {
    val usedGb = (telemetry.totalStorageGb - telemetry.freeStorageGb).coerceAtLeast(0.0)
    val storageProgress = if (telemetry.totalStorageGb > 0) {
        (usedGb / telemetry.totalStorageGb).toFloat().coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadiusDp.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = surfaceOpacity),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.device_pulse_title).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = telemetry.networkLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryBadge(
                    icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    label = "Battery",
                    value = "${telemetry.batteryPercent}%",
                    modifier = Modifier.weight(1f)
                )
                TelemetryBadge(
                    icon = Icons.Rounded.SdStorage,
                    label = "Free Space",
                    value = String.format(Locale.US, "%.1f GB", telemetry.freeStorageGb),
                    modifier = Modifier.weight(1f)
                )
                TelemetryBadge(
                    icon = Icons.Rounded.Schedule,
                    label = "Uptime",
                    value = telemetry.uptimeFormatted,
                    modifier = Modifier.weight(1f)
                )
            }

            LinearProgressIndicator(
                progress = { storageProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun TelemetryBadge(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FocusScratchpadWidget(
    notes: List<QuickNoteItem>,
    cornerRadiusDp: Float,
    surfaceOpacity: Float,
    onAddNote: (String) -> Unit,
    onToggleNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadiusDp.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = surfaceOpacity),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.quick_notes_title).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (draft.isNotBlank()) {
                            onAddNote(draft)
                            draft = ""
                        }
                    }),
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp)
                        .testTag("scratchpad_input"),
                    decorationBox = { inner ->
                        if (draft.isEmpty()) {
                            Text(
                                text = stringResource(R.string.add_note_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                        inner()
                    }
                )

                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAddNote(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("add_scratchpad_note_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add note",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            notes.take(4).forEach { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleNote(note.id) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (note.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (note.isDone) "Completed" else "Pending",
                        tint = if (note.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = note.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (note.isDone) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onDeleteNote(note.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete note",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsWidget(
    cornerRadiusDp: Float,
    surfaceOpacity: Float,
    onOpenSystemSettings: (String) -> Unit,
    onOpenCustomize: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadiusDp.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = surfaceOpacity),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickShortcutButton(
                icon = Icons.Rounded.Wifi,
                label = "Wi-Fi",
                onClick = { onOpenSystemSettings(Settings.ACTION_WIFI_SETTINGS) }
            )
            QuickShortcutButton(
                icon = Icons.Rounded.Bluetooth,
                label = "Bluetooth",
                onClick = { onOpenSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS) }
            )
            QuickShortcutButton(
                icon = Icons.Rounded.Brightness6,
                label = "Display",
                onClick = { onOpenSystemSettings(Settings.ACTION_DISPLAY_SETTINGS) }
            )
            QuickShortcutButton(
                icon = Icons.Rounded.VolumeUp,
                label = "Sound",
                onClick = { onOpenSystemSettings(Settings.ACTION_SOUND_SETTINGS) }
            )
            QuickShortcutButton(
                icon = Icons.Rounded.Tune,
                label = "Layout",
                onClick = onOpenCustomize
            )
        }
    }
}

@Composable
private fun QuickShortcutButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
