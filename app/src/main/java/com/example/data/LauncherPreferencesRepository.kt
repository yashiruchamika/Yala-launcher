package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSortOption
import com.example.model.ClockAlignment
import com.example.model.ClockStyle
import com.example.model.CustomWidgetPlacement
import com.example.model.DrawerViewMode
import com.example.model.GroupingMode
import com.example.model.HomeScreenLayoutMode
import com.example.model.HomeWidgetId
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.LauncherPreferences
import com.example.model.QuickNoteItem
import com.example.model.SearchBarPosition
import com.example.model.WallpaperPreset
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "kova_launcher_prefs")

data class LauncherPersistedData(
    val preferences: LauncherPreferences = LauncherPreferences(),
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val appAliases: Map<String, String> = emptyMap(),
    val appTags: Map<String, List<String>> = emptyMap(),
    val launchCounts: Map<String, Int> = emptyMap(),
    val lastLaunchedTimestamps: Map<String, Long> = emptyMap(),
    val customAppOrder: List<String> = emptyList(),
    val quickNotes: List<QuickNoteItem> = emptyList()
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val SORT_OPTION = stringPreferencesKey("sort_option")
        val DRAWER_VIEW_MODE = stringPreferencesKey("drawer_view_mode")
        val HOME_LAYOUT_MODE = stringPreferencesKey("home_layout_mode")
        val GROUPING_MODE = stringPreferencesKey("grouping_mode")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val DRAWER_PAGE_ROWS = intPreferencesKey("drawer_page_rows")
        val FAVORITES_COLUMNS = intPreferencesKey("favorites_columns")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val SHOW_PINNED_LABELS = booleanPreferencesKey("show_pinned_labels")
        val SHOW_HIDDEN_APPS = booleanPreferencesKey("show_hidden_apps")
        val SEARCH_BAR_POSITION = stringPreferencesKey("search_bar_position")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_ALIGNMENT = stringPreferencesKey("clock_alignment")
        val SHOW_CLOCK_SECONDS = booleanPreferencesKey("show_clock_seconds")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val CARD_CORNER_RADIUS = floatPreferencesKey("card_corner_radius")
        val SURFACE_OPACITY = floatPreferencesKey("surface_opacity")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val ENABLED_WIDGETS = stringSetPreferencesKey("enabled_widgets")
        val WIDGET_ORDER_JSON = stringPreferencesKey("widget_order_json")
        val PINNED_PACKAGES_JSON = stringPreferencesKey("pinned_packages_json")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val APP_ALIASES_JSON = stringPreferencesKey("app_aliases_json")
        val APP_TAGS_JSON = stringPreferencesKey("app_tags_json")
        val LAUNCH_COUNTS_JSON = stringPreferencesKey("launch_counts_json")
        val LAST_LAUNCHED_JSON = stringPreferencesKey("last_launched_json")
        val CUSTOM_APP_ORDER_JSON = stringPreferencesKey("custom_app_order_json")
        val QUICK_NOTES_JSON = stringPreferencesKey("quick_notes_json")
        val MOST_USED_WIDGET_SEEDED = booleanPreferencesKey("most_used_widget_seeded")
        val CUSTOM_H_SPACING_DP = floatPreferencesKey("custom_h_spacing_dp")
        val CUSTOM_V_SPACING_DP = floatPreferencesKey("custom_v_spacing_dp")
        val CUSTOM_PAGE_WIDGETS_JSON = stringPreferencesKey("custom_page_widgets_json")
        val ADAPT_COLORS_TO_WALLPAPER = booleanPreferencesKey("adapt_colors_to_wallpaper")
        val THEMED_APP_ICONS = booleanPreferencesKey("themed_app_icons")
    }

    val persistedDataFlow: Flow<LauncherPersistedData> = context.launcherDataStore.data.map { prefs ->
        val defaultPrefs = LauncherPreferences()
        val parsedEnabled = prefs[Keys.ENABLED_WIDGETS]
            ?.mapNotNull { runCatching { HomeWidgetId.valueOf(it) }.getOrNull() }
            ?.toSet()
        val enabledWidgets = when {
            parsedEnabled == null -> defaultPrefs.enabledWidgets
            prefs[Keys.MOST_USED_WIDGET_SEEDED] != true -> parsedEnabled + HomeWidgetId.MOST_USED
            else -> parsedEnabled
        }

        val widgetOrder = parseEnumList(prefs[Keys.WIDGET_ORDER_JSON], HomeWidgetId::valueOf)
            .let { parsed ->
                val missing = HomeWidgetId.entries.filterNot { it in parsed }
                if (parsed.isEmpty()) defaultPrefs.widgetOrder else parsed + missing
            }

        val preferences = LauncherPreferences(
            sortOption = parseEnum(prefs[Keys.SORT_OPTION], defaultPrefs.sortOption),
            drawerViewMode = parseEnum(prefs[Keys.DRAWER_VIEW_MODE], defaultPrefs.drawerViewMode),
            homeLayoutMode = parseEnum(prefs[Keys.HOME_LAYOUT_MODE], defaultPrefs.homeLayoutMode),
            groupingMode = parseEnum(prefs[Keys.GROUPING_MODE], defaultPrefs.groupingMode),
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: defaultPrefs.gridColumns,
            drawerPageRows = prefs[Keys.DRAWER_PAGE_ROWS] ?: defaultPrefs.drawerPageRows,
            favoritesColumns = prefs[Keys.FAVORITES_COLUMNS] ?: defaultPrefs.favoritesColumns,
            iconShape = parseEnum(prefs[Keys.ICON_SHAPE], defaultPrefs.iconShape),
            iconSize = parseEnum(prefs[Keys.ICON_SIZE], defaultPrefs.iconSize),
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: defaultPrefs.showAppLabels,
            showPinnedLabels = prefs[Keys.SHOW_PINNED_LABELS] ?: defaultPrefs.showPinnedLabels,
            showHiddenApps = prefs[Keys.SHOW_HIDDEN_APPS] ?: defaultPrefs.showHiddenApps,
            searchBarPosition = parseEnum(prefs[Keys.SEARCH_BAR_POSITION], defaultPrefs.searchBarPosition),
            clockStyle = parseEnum(prefs[Keys.CLOCK_STYLE], defaultPrefs.clockStyle),
            clockAlignment = parseEnum(prefs[Keys.CLOCK_ALIGNMENT], defaultPrefs.clockAlignment),
            showClockSeconds = prefs[Keys.SHOW_CLOCK_SECONDS] ?: defaultPrefs.showClockSeconds,
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: defaultPrefs.use24HourClock,
            cardCornerRadiusDp = prefs[Keys.CARD_CORNER_RADIUS] ?: defaultPrefs.cardCornerRadiusDp,
            surfaceOpacity = prefs[Keys.SURFACE_OPACITY] ?: defaultPrefs.surfaceOpacity,
            wallpaperPreset = parseEnum(prefs[Keys.WALLPAPER_PRESET], defaultPrefs.wallpaperPreset),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: defaultPrefs.wallpaperDim,
            accentPalette = parseEnum(prefs[Keys.ACCENT_PALETTE], defaultPrefs.accentPalette),
            themeMode = parseEnum(prefs[Keys.THEME_MODE], defaultPrefs.themeMode),
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: defaultPrefs.useDynamicColor,
            adaptColorsToWallpaper = prefs[Keys.ADAPT_COLORS_TO_WALLPAPER] ?: defaultPrefs.adaptColorsToWallpaper,
            themedAppIcons = prefs[Keys.THEMED_APP_ICONS] ?: defaultPrefs.themedAppIcons,
            enabledWidgets = enabledWidgets,
            widgetOrder = widgetOrder,
            customHorizontalSpacingDp = prefs[Keys.CUSTOM_H_SPACING_DP] ?: defaultPrefs.customHorizontalSpacingDp,
            customVerticalSpacingDp = prefs[Keys.CUSTOM_V_SPACING_DP] ?: defaultPrefs.customVerticalSpacingDp,
            customPageWidgets = parseCustomPageWidgets(prefs[Keys.CUSTOM_PAGE_WIDGETS_JSON])
        )

        LauncherPersistedData(
            preferences = preferences,
            pinnedPackages = parseStringList(prefs[Keys.PINNED_PACKAGES_JSON]),
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            appAliases = parseStringMap(prefs[Keys.APP_ALIASES_JSON]),
            appTags = parseTagsMap(prefs[Keys.APP_TAGS_JSON]),
            launchCounts = parseIntMap(prefs[Keys.LAUNCH_COUNTS_JSON]),
            lastLaunchedTimestamps = parseLongMap(prefs[Keys.LAST_LAUNCHED_JSON]),
            customAppOrder = parseStringList(prefs[Keys.CUSTOM_APP_ORDER_JSON]),
            quickNotes = parseQuickNotes(prefs[Keys.QUICK_NOTES_JSON])
        )
    }

    suspend fun updatePreferences(transform: (LauncherPreferences) -> LauncherPreferences) {
        context.launcherDataStore.edit { prefs ->
            val current = prefsToModel(prefs)
            val updated = transform(current)
            prefs[Keys.SORT_OPTION] = updated.sortOption.name
            prefs[Keys.DRAWER_VIEW_MODE] = updated.drawerViewMode.name
            prefs[Keys.HOME_LAYOUT_MODE] = updated.homeLayoutMode.name
            prefs[Keys.GROUPING_MODE] = updated.groupingMode.name
            prefs[Keys.GRID_COLUMNS] = updated.gridColumns.coerceIn(3, 6)
            prefs[Keys.DRAWER_PAGE_ROWS] = updated.drawerPageRows.coerceIn(3, 7)
            prefs[Keys.FAVORITES_COLUMNS] = updated.favoritesColumns.coerceIn(3, 6)
            prefs[Keys.ICON_SHAPE] = updated.iconShape.name
            prefs[Keys.ICON_SIZE] = updated.iconSize.name
            prefs[Keys.SHOW_APP_LABELS] = updated.showAppLabels
            prefs[Keys.SHOW_PINNED_LABELS] = updated.showPinnedLabels
            prefs[Keys.SHOW_HIDDEN_APPS] = updated.showHiddenApps
            prefs[Keys.SEARCH_BAR_POSITION] = updated.searchBarPosition.name
            prefs[Keys.CLOCK_STYLE] = updated.clockStyle.name
            prefs[Keys.CLOCK_ALIGNMENT] = updated.clockAlignment.name
            prefs[Keys.SHOW_CLOCK_SECONDS] = updated.showClockSeconds
            prefs[Keys.USE_24H_CLOCK] = updated.use24HourClock
            prefs[Keys.CARD_CORNER_RADIUS] = updated.cardCornerRadiusDp.coerceIn(4f, 34f)
            prefs[Keys.SURFACE_OPACITY] = updated.surfaceOpacity.coerceIn(0.2f, 0.96f)
            prefs[Keys.WALLPAPER_PRESET] = updated.wallpaperPreset.name
            if (updated.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = updated.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.WALLPAPER_DIM] = updated.wallpaperDim.coerceIn(0f, 0.8f)
            prefs[Keys.ACCENT_PALETTE] = updated.accentPalette.name
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.USE_DYNAMIC_COLOR] = updated.useDynamicColor
            prefs[Keys.ADAPT_COLORS_TO_WALLPAPER] = updated.adaptColorsToWallpaper
            prefs[Keys.THEMED_APP_ICONS] = updated.themedAppIcons
            prefs[Keys.ENABLED_WIDGETS] = updated.enabledWidgets.map { it.name }.toSet()
            prefs[Keys.WIDGET_ORDER_JSON] = JSONArray(updated.widgetOrder.map { it.name }).toString()
            prefs[Keys.CUSTOM_H_SPACING_DP] = updated.customHorizontalSpacingDp.coerceIn(0f, 24f)
            prefs[Keys.CUSTOM_V_SPACING_DP] = updated.customVerticalSpacingDp.coerceIn(2f, 28f)
            prefs[Keys.CUSTOM_PAGE_WIDGETS_JSON] = encodeCustomPageWidgets(updated.customPageWidgets)
            prefs[Keys.MOST_USED_WIDGET_SEEDED] = true
        }
    }

    suspend fun seedMostUsedWidgetIfNeeded() {
        context.launcherDataStore.edit { prefs ->
            if (prefs[Keys.MOST_USED_WIDGET_SEEDED] != true) {
                val currentEnabled = prefs[Keys.ENABLED_WIDGETS]
                    ?.mapNotNull { runCatching { HomeWidgetId.valueOf(it) }.getOrNull() }
                    ?.toSet()
                    ?: LauncherPreferences().enabledWidgets
                prefs[Keys.ENABLED_WIDGETS] = (currentEnabled + HomeWidgetId.MOST_USED).map { it.name }.toSet()
                prefs[Keys.MOST_USED_WIDGET_SEEDED] = true
            }
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val counts = parseIntMap(prefs[Keys.LAUNCH_COUNTS_JSON]).toMutableMap()
            counts[packageName] = (counts[packageName] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNTS_JSON] = JSONObject(counts as Map<*, *>).toString()

            val times = parseLongMap(prefs[Keys.LAST_LAUNCHED_JSON]).toMutableMap()
            times[packageName] = System.currentTimeMillis()
            prefs[Keys.LAST_LAUNCHED_JSON] = JSONObject(times as Map<*, *>).toString()
        }
    }

    suspend fun togglePinPackage(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val pinned = parseStringList(prefs[Keys.PINNED_PACKAGES_JSON]).toMutableList()
            if (packageName in pinned) pinned.remove(packageName) else pinned.add(packageName)
            prefs[Keys.PINNED_PACKAGES_JSON] = JSONArray(pinned).toString()
        }
    }

    suspend fun ensureInitialPins(defaultPackages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            if (!prefs.contains(Keys.PINNED_PACKAGES_JSON) && defaultPackages.isNotEmpty()) {
                prefs[Keys.PINNED_PACKAGES_JSON] = JSONArray(defaultPackages).toString()
            }
        }
    }

    suspend fun toggleHidePackage(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val hidden = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
            if (packageName in hidden) hidden.remove(packageName) else hidden.add(packageName)
            prefs[Keys.HIDDEN_PACKAGES] = hidden
        }
    }

    suspend fun setAppAlias(packageName: String, alias: String?) {
        context.launcherDataStore.edit { prefs ->
            val map = parseStringMap(prefs[Keys.APP_ALIASES_JSON]).toMutableMap()
            val clean = alias?.trim()
            if (clean.isNullOrEmpty()) map.remove(packageName) else map[packageName] = clean
            prefs[Keys.APP_ALIASES_JSON] = JSONObject(map as Map<*, *>).toString()
        }
    }

    suspend fun setAppTags(packageName: String, tags: List<String>) {
        context.launcherDataStore.edit { prefs ->
            val map = parseTagsMap(prefs[Keys.APP_TAGS_JSON]).toMutableMap()
            val cleaned = tags.map { it.trim().removePrefix("#") }.filter { it.isNotEmpty() }.distinct()
            if (cleaned.isEmpty()) map.remove(packageName) else map[packageName] = cleaned
            val jsonObj = JSONObject()
            map.forEach { (k, v) -> jsonObj.put(k, JSONArray(v)) }
            prefs[Keys.APP_TAGS_JSON] = jsonObj.toString()
        }
    }

    suspend fun saveCustomAppOrder(order: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_APP_ORDER_JSON] = JSONArray(order.distinct()).toString()
        }
    }

    suspend fun addQuickNote(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        context.launcherDataStore.edit { prefs ->
            val notes = parseQuickNotes(prefs[Keys.QUICK_NOTES_JSON]).toMutableList()
            notes.add(
                0,
                QuickNoteItem(
                    id = "${System.currentTimeMillis()}_${notes.size}",
                    text = clean,
                    isDone = false
                )
            )
            prefs[Keys.QUICK_NOTES_JSON] = encodeQuickNotes(notes)
        }
    }

    suspend fun toggleQuickNote(id: String) {
        context.launcherDataStore.edit { prefs ->
            val notes = parseQuickNotes(prefs[Keys.QUICK_NOTES_JSON]).map {
                if (it.id == id) it.copy(isDone = !it.isDone) else it
            }
            prefs[Keys.QUICK_NOTES_JSON] = encodeQuickNotes(notes)
        }
    }

    suspend fun deleteQuickNote(id: String) {
        context.launcherDataStore.edit { prefs ->
            val notes = parseQuickNotes(prefs[Keys.QUICK_NOTES_JSON]).filterNot { it.id == id }
            prefs[Keys.QUICK_NOTES_JSON] = encodeQuickNotes(notes)
        }
    }

    suspend fun resetAllCustomization() {
        context.launcherDataStore.edit { prefs ->
            val defaultPrefs = LauncherPreferences()
            prefs[Keys.SORT_OPTION] = defaultPrefs.sortOption.name
            prefs[Keys.DRAWER_VIEW_MODE] = defaultPrefs.drawerViewMode.name
            prefs[Keys.HOME_LAYOUT_MODE] = defaultPrefs.homeLayoutMode.name
            prefs[Keys.GROUPING_MODE] = defaultPrefs.groupingMode.name
            prefs[Keys.GRID_COLUMNS] = defaultPrefs.gridColumns
            prefs[Keys.DRAWER_PAGE_ROWS] = defaultPrefs.drawerPageRows
            prefs[Keys.FAVORITES_COLUMNS] = defaultPrefs.favoritesColumns
            prefs[Keys.ICON_SHAPE] = defaultPrefs.iconShape.name
            prefs[Keys.ICON_SIZE] = defaultPrefs.iconSize.name
            prefs[Keys.SHOW_APP_LABELS] = defaultPrefs.showAppLabels
            prefs[Keys.SHOW_PINNED_LABELS] = defaultPrefs.showPinnedLabels
            prefs[Keys.SHOW_HIDDEN_APPS] = defaultPrefs.showHiddenApps
            prefs[Keys.SEARCH_BAR_POSITION] = defaultPrefs.searchBarPosition.name
            prefs[Keys.CLOCK_STYLE] = defaultPrefs.clockStyle.name
            prefs[Keys.CLOCK_ALIGNMENT] = defaultPrefs.clockAlignment.name
            prefs[Keys.SHOW_CLOCK_SECONDS] = defaultPrefs.showClockSeconds
            prefs[Keys.USE_24H_CLOCK] = defaultPrefs.use24HourClock
            prefs[Keys.CARD_CORNER_RADIUS] = defaultPrefs.cardCornerRadiusDp
            prefs[Keys.SURFACE_OPACITY] = defaultPrefs.surfaceOpacity
            prefs[Keys.WALLPAPER_PRESET] = defaultPrefs.wallpaperPreset.name
            prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            prefs[Keys.WALLPAPER_DIM] = defaultPrefs.wallpaperDim
            prefs[Keys.ACCENT_PALETTE] = defaultPrefs.accentPalette.name
            prefs[Keys.THEME_MODE] = defaultPrefs.themeMode.name
            prefs[Keys.USE_DYNAMIC_COLOR] = defaultPrefs.useDynamicColor
            prefs[Keys.ADAPT_COLORS_TO_WALLPAPER] = defaultPrefs.adaptColorsToWallpaper
            prefs[Keys.THEMED_APP_ICONS] = defaultPrefs.themedAppIcons
            prefs[Keys.ENABLED_WIDGETS] = defaultPrefs.enabledWidgets.map { it.name }.toSet()
            prefs[Keys.WIDGET_ORDER_JSON] = JSONArray(defaultPrefs.widgetOrder.map { it.name }).toString()
            prefs[Keys.CUSTOM_H_SPACING_DP] = defaultPrefs.customHorizontalSpacingDp
            prefs[Keys.CUSTOM_V_SPACING_DP] = defaultPrefs.customVerticalSpacingDp
            prefs[Keys.CUSTOM_PAGE_WIDGETS_JSON] = encodeCustomPageWidgets(defaultPrefs.customPageWidgets)
            prefs[Keys.MOST_USED_WIDGET_SEEDED] = true
        }
    }

    private fun prefsToModel(prefs: Preferences): LauncherPreferences {
        val defaultPrefs = LauncherPreferences()
        val parsedEnabled = prefs[Keys.ENABLED_WIDGETS]
            ?.mapNotNull { runCatching { HomeWidgetId.valueOf(it) }.getOrNull() }
            ?.toSet()
        val enabledWidgets = when {
            parsedEnabled == null -> defaultPrefs.enabledWidgets
            prefs[Keys.MOST_USED_WIDGET_SEEDED] != true -> parsedEnabled + HomeWidgetId.MOST_USED
            else -> parsedEnabled
        }

        val widgetOrder = parseEnumList(prefs[Keys.WIDGET_ORDER_JSON], HomeWidgetId::valueOf)
            .let { parsed ->
                val missing = HomeWidgetId.entries.filterNot { it in parsed }
                if (parsed.isEmpty()) defaultPrefs.widgetOrder else parsed + missing
            }

        return LauncherPreferences(
            sortOption = parseEnum(prefs[Keys.SORT_OPTION], defaultPrefs.sortOption),
            drawerViewMode = parseEnum(prefs[Keys.DRAWER_VIEW_MODE], defaultPrefs.drawerViewMode),
            homeLayoutMode = parseEnum(prefs[Keys.HOME_LAYOUT_MODE], defaultPrefs.homeLayoutMode),
            groupingMode = parseEnum(prefs[Keys.GROUPING_MODE], defaultPrefs.groupingMode),
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: defaultPrefs.gridColumns,
            drawerPageRows = prefs[Keys.DRAWER_PAGE_ROWS] ?: defaultPrefs.drawerPageRows,
            favoritesColumns = prefs[Keys.FAVORITES_COLUMNS] ?: defaultPrefs.favoritesColumns,
            iconShape = parseEnum(prefs[Keys.ICON_SHAPE], defaultPrefs.iconShape),
            iconSize = parseEnum(prefs[Keys.ICON_SIZE], defaultPrefs.iconSize),
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: defaultPrefs.showAppLabels,
            showPinnedLabels = prefs[Keys.SHOW_PINNED_LABELS] ?: defaultPrefs.showPinnedLabels,
            showHiddenApps = prefs[Keys.SHOW_HIDDEN_APPS] ?: defaultPrefs.showHiddenApps,
            searchBarPosition = parseEnum(prefs[Keys.SEARCH_BAR_POSITION], defaultPrefs.searchBarPosition),
            clockStyle = parseEnum(prefs[Keys.CLOCK_STYLE], defaultPrefs.clockStyle),
            clockAlignment = parseEnum(prefs[Keys.CLOCK_ALIGNMENT], defaultPrefs.clockAlignment),
            showClockSeconds = prefs[Keys.SHOW_CLOCK_SECONDS] ?: defaultPrefs.showClockSeconds,
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: defaultPrefs.use24HourClock,
            cardCornerRadiusDp = prefs[Keys.CARD_CORNER_RADIUS] ?: defaultPrefs.cardCornerRadiusDp,
            surfaceOpacity = prefs[Keys.SURFACE_OPACITY] ?: defaultPrefs.surfaceOpacity,
            wallpaperPreset = parseEnum(prefs[Keys.WALLPAPER_PRESET], defaultPrefs.wallpaperPreset),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: defaultPrefs.wallpaperDim,
            accentPalette = parseEnum(prefs[Keys.ACCENT_PALETTE], defaultPrefs.accentPalette),
            themeMode = parseEnum(prefs[Keys.THEME_MODE], defaultPrefs.themeMode),
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: defaultPrefs.useDynamicColor,
            adaptColorsToWallpaper = prefs[Keys.ADAPT_COLORS_TO_WALLPAPER] ?: defaultPrefs.adaptColorsToWallpaper,
            themedAppIcons = prefs[Keys.THEMED_APP_ICONS] ?: defaultPrefs.themedAppIcons,
            enabledWidgets = enabledWidgets,
            widgetOrder = widgetOrder,
            customHorizontalSpacingDp = prefs[Keys.CUSTOM_H_SPACING_DP] ?: defaultPrefs.customHorizontalSpacingDp,
            customVerticalSpacingDp = prefs[Keys.CUSTOM_V_SPACING_DP] ?: defaultPrefs.customVerticalSpacingDp,
            customPageWidgets = parseCustomPageWidgets(prefs[Keys.CUSTOM_PAGE_WIDGETS_JSON])
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }

    private fun <T> parseEnumList(raw: String?, mapper: (String) -> T): List<T> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                runCatching { mapper(arr.getString(idx)) }.getOrNull()
            }
        }.getOrDefault(emptyList())
    }

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    private fun parseStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key -> put(key, obj.optString(key)) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun parseIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key -> put(key, obj.optInt(key, 0)) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun parseLongMap(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key -> put(key, obj.optLong(key, 0L)) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun parseTagsMap(raw: String?): Map<String, List<String>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val arr = obj.optJSONArray(key) ?: JSONArray()
                    val list = (0 until arr.length()).map { arr.getString(it) }
                    if (list.isNotEmpty()) put(key, list)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun parseQuickNotes(raw: String?): List<QuickNoteItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                QuickNoteItem(
                    id = obj.getString("id"),
                    text = obj.getString("text"),
                    isDone = obj.optBoolean("isDone", false),
                    createdAt = obj.optLong("createdAt", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeQuickNotes(notes: List<QuickNoteItem>): String {
        val arr = JSONArray()
        notes.forEach { note ->
            arr.put(
                JSONObject().apply {
                    put("id", note.id)
                    put("text", note.text)
                    put("isDone", note.isDone)
                    put("createdAt", note.createdAt)
                }
            )
        }
        return arr.toString()
    }

    private fun parseCustomPageWidgets(raw: String?): List<CustomWidgetPlacement> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.getJSONObject(idx)
                val widgetId = runCatching { HomeWidgetId.valueOf(obj.getString("widgetId")) }.getOrNull()
                    ?: return@mapNotNull null
                val pageIndex = obj.optInt("pageIndex", 0).coerceAtLeast(0)
                CustomWidgetPlacement(widgetId = widgetId, pageIndex = pageIndex)
            }.distinctBy { it.widgetId }
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomPageWidgets(items: List<CustomWidgetPlacement>): String {
        val arr = JSONArray()
        items.distinctBy { it.widgetId }.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("widgetId", item.widgetId.name)
                    put("pageIndex", item.pageIndex.coerceAtLeast(0))
                }
            )
        }
        return arr.toString()
    }
}
