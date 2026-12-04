package com.example.model

import androidx.compose.ui.graphics.ImageBitmap
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode

enum class AppCategory(val displayName: String) {
    SOCIAL("Social & Comms"),
    GAMES("Games"),
    PRODUCTIVITY("Productivity"),
    MEDIA("Media & Audio"),
    TOOLS("Utilities & Tools"),
    NEWS_INFO("News & Reading"),
    OTHER("Other")
}

enum class AppSortOption(val label: String, val shortLabel: String) {
    ALPHABETICAL_ASC("Alphabetical (A → Z)", "A → Z"),
    ALPHABETICAL_DESC("Reverse (Z → A)", "Z → A"),
    MOST_USED("Most Frequently Used", "Most Used"),
    RECENTLY_USED("Recently Launched", "Recent"),
    RECENTLY_INSTALLED("Recently Installed", "Newest"),
    RECENTLY_UPDATED("Recently Updated", "Updated"),
    PINNED_FIRST("Pinned Favorites First", "Pinned"),
    BY_CATEGORY("By App Category", "Category"),
    CUSTOM_MANUAL("Custom Order (Manual)", "Manual")
}

enum class DrawerViewMode(val label: String) {
    GRID("Vertical"),
    PAGED_ONE_UI("Custom"),
    CATEGORIES("Categories"),
    LIST("List")
}

enum class HomeScreenLayoutMode(val label: String, val description: String) {
    HOME_AND_DRAWER("Home & Apps", "Clean home screen with swipe-up app drawer"),
    HOME_ONLY("Home Only (One UI)", "All apps directly on the home screen, no separate drawer")
}

enum class GroupingMode(val label: String) {
    NONE("Flat"),
    ALPHABETICAL("A–Z Sections"),
    CATEGORY("Category Sections")
}

enum class IconShapeStyle(val label: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    ROUNDED_SQUARE("Rounded"),
    TEARDROP("Teardrop"),
    PEBBLE("Pebble")
}

enum class IconSizeOption(val label: String, val dpValue: Int) {
    COMPACT("Compact", 44),
    MEDIUM("Balanced", 54),
    LARGE("Large", 64)
}

enum class SearchBarPosition(val label: String) {
    TOP("Top"),
    MIDDLE("Middle"),
    BOTTOM("Dock Bottom")
}

enum class ClockStyle(val label: String) {
    EDITORIAL("Editorial"),
    STACKED("Stacked Bold"),
    COMPACT_PILL("Compact Pill"),
    HIDDEN("Hidden")
}

enum class ClockAlignment(val label: String) {
    START("Left"),
    CENTER("Center")
}

enum class WallpaperPreset(val label: String) {
    NORDIC_DUSK("Nordic Dusk"),
    TOPO_DARK("Obsidian Topo"),
    BOTANICAL_SAGE("Sage Glass"),
    AURORA_MESH("Mesh Gradient"),
    CUSTOM_PHOTO("Custom Photo")
}

enum class HomeWidgetId(val label: String, val description: String) {
    PINNED_FAVORITES("Pinned Favorites", "Quick-launch row or grid of starred apps"),
    MOST_USED("Most Frequent", "Real-time widget of your most frequently opened apps"),
    TAG_FILTERS("Tag & Category Bar", "One-tap chips to filter apps by custom tags"),
    DEVICE_PULSE("Device Pulse", "Live battery, storage, uptime & network stats"),
    FOCUS_SCRATCHPAD("Focus Scratchpad", "Inline quick notes and tasks on your home screen"),
    QUICK_ACTIONS("System Shortcuts", "Fast access to Wi-Fi, Bluetooth, Display & Sound")
}

data class CustomWidgetPlacement(
    val widgetId: HomeWidgetId,
    val pageIndex: Int = 0
)

data class AppItem(
    val packageName: String,
    val activityName: String,
    val originalLabel: String,
    val customLabel: String? = null,
    val category: AppCategory = AppCategory.OTHER,
    val installTime: Long = 0L,
    val updateTime: Long = 0L,
    val isSystemApp: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L,
    val isPinned: Boolean = false,
    val isHidden: Boolean = false,
    val tags: List<String> = emptyList(),
    val icon: ImageBitmap? = null
) {
    val displayLabel: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: originalLabel

    val componentKey: String
        get() = "$packageName/$activityName"
}

data class QuickNoteItem(
    val id: String,
    val text: String,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class DeviceTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val freeStorageGb: Double = 0.0,
    val totalStorageGb: Double = 0.0,
    val uptimeFormatted: String = "0m",
    val networkLabel: String = "Offline"
)

data class AppUsageSnapshot(
    val launchCount: Int = 0,
    val lastUsedAt: Long = 0L,
    val totalForegroundMinutes: Int = 0
)

sealed interface SearchInstantResult {
    data class Calculator(val expression: String, val result: String) : SearchInstantResult
    data class UnitConversion(val query: String, val converted: String) : SearchInstantResult
}

data class LauncherPreferences(
    val sortOption: AppSortOption = AppSortOption.ALPHABETICAL_ASC,
    val drawerViewMode: DrawerViewMode = DrawerViewMode.GRID,
    val homeLayoutMode: HomeScreenLayoutMode = HomeScreenLayoutMode.HOME_AND_DRAWER,
    val groupingMode: GroupingMode = GroupingMode.NONE,
    val gridColumns: Int = 4,
    val drawerPageRows: Int = 5,
    val favoritesColumns: Int = 4,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val iconSize: IconSizeOption = IconSizeOption.MEDIUM,
    val showAppLabels: Boolean = true,
    val showPinnedLabels: Boolean = true,
    val showHiddenApps: Boolean = false,
    val searchBarPosition: SearchBarPosition = SearchBarPosition.TOP,
    val clockStyle: ClockStyle = ClockStyle.EDITORIAL,
    val clockAlignment: ClockAlignment = ClockAlignment.START,
    val showClockSeconds: Boolean = false,
    val use24HourClock: Boolean = false,
    val cardCornerRadiusDp: Float = 22f,
    val surfaceOpacity: Float = 0.72f,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.NORDIC_DUSK,
    val customWallpaperUri: String? = null,
    val wallpaperDim: Float = 0.25f,
    val accentPalette: AccentPalette = AccentPalette.NORDIC_FROST,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val useDynamicColor: Boolean = false,
    val adaptColorsToWallpaper: Boolean = true,
    val themedAppIcons: Boolean = true,
    val enabledWidgets: Set<HomeWidgetId> = setOf(
        HomeWidgetId.PINNED_FAVORITES,
        HomeWidgetId.MOST_USED,
        HomeWidgetId.TAG_FILTERS,
        HomeWidgetId.DEVICE_PULSE,
        HomeWidgetId.FOCUS_SCRATCHPAD
    ),
    val widgetOrder: List<HomeWidgetId> = HomeWidgetId.entries.toList(),
    val customHorizontalSpacingDp: Float = 6f,
    val customVerticalSpacingDp: Float = 10f,
    val customPageWidgets: List<CustomWidgetPlacement> = emptyList()
)
