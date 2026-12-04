package com.example.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPersistedData
import com.example.data.LauncherPreferencesRepository
import com.example.data.SearchEngine
import com.example.model.AppItem
import com.example.model.AppSortOption
import com.example.model.AppUsageSnapshot
import com.example.model.ClockAlignment
import com.example.model.ClockStyle
import com.example.model.CustomWidgetPlacement
import com.example.model.DeviceTelemetry
import com.example.model.DrawerViewMode
import com.example.model.GroupingMode
import com.example.model.HomeScreenLayoutMode
import com.example.model.HomeWidgetId
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.LauncherPreferences
import com.example.model.QuickNoteItem
import com.example.model.SearchBarPosition
import com.example.model.SearchInstantResult
import com.example.model.WallpaperPreset
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AppSection(
    val title: String,
    val apps: List<AppItem>
)

data class LauncherUiState(
    val preferences: LauncherPreferences = LauncherPreferences(),
    val allApps: List<AppItem> = emptyList(),
    val pinnedApps: List<AppItem> = emptyList(),
    val mostUsedApps: List<AppItem> = emptyList(),
    val drawerApps: List<AppItem> = emptyList(),
    val groupedDrawerApps: List<AppSection> = emptyList(),
    val searchResults: List<AppItem> = emptyList(),
    val instantResult: SearchInstantResult? = null,
    val availableTags: List<String> = emptyList(),
    val activeTagFilter: String? = null,
    val searchQuery: String = "",
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val quickNotes: List<QuickNoteItem> = emptyList(),
    val hasUsageAccess: Boolean = false,
    val isDrawerOpen: Boolean = false,
    val isCustomizeSheetOpen: Boolean = false,
    val isEditingLayout: Boolean = false,
    val movingAppPackage: String? = null,
    val showCustomModeTip: Boolean = false,
    val selectedAppForMenu: AppItem? = null,
    val hiddenCount: Int = 0,
    val isLoadingApps: Boolean = true
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = LauncherPreferencesRepository(application)
    private val appsRepo = InstalledAppsRepository(application)

    private val rawAppsFlow = MutableStateFlow<List<AppItem>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(true)
    private val searchQueryFlow = MutableStateFlow("")
    private val activeTagFlow = MutableStateFlow<String?>(null)
    private val isDrawerOpenFlow = MutableStateFlow(false)
    private val isCustomizeOpenFlow = MutableStateFlow(false)
    private val isEditingLayoutFlow = MutableStateFlow(false)
    private val movingAppPkgFlow = MutableStateFlow<String?>(null)
    private val customModeTipFlow = MutableStateFlow(false)
    private val selectedAppPkgFlow = MutableStateFlow<String?>(null)
    private var tipDismissJob: kotlinx.coroutines.Job? = null
    private val clockMillisFlow = MutableStateFlow(System.currentTimeMillis())
    private val telemetryFlow = MutableStateFlow(appsRepo.readDeviceTelemetry())
    private val systemUsageFlow = MutableStateFlow<Map<String, AppUsageSnapshot>>(emptyMap())
    private val hasUsageAccessFlow = MutableStateFlow(appsRepo.hasUsageAccess())

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshInstalledApps()
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        runCatching {
            ContextCompat.registerReceiver(
                application,
                packageReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }

        viewModelScope.launch {
            prefsRepo.seedMostUsedWidgetIfNeeded()
        }
        refreshInstalledApps()
        refreshUsageStats()

        viewModelScope.launch {
            while (isActive) {
                clockMillisFlow.value = System.currentTimeMillis()
                delay(1000L)
            }
        }

        viewModelScope.launch {
            while (isActive) {
                telemetryFlow.value = appsRepo.readDeviceTelemetry()
                refreshUsageStats()
                delay(10_000L)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { getApplication<Application>().unregisterReceiver(packageReceiver) }
    }

    private data class EphemeralState(
        val rawApps: List<AppItem>,
        val isLoading: Boolean,
        val query: String,
        val activeTag: String?,
        val isDrawerOpen: Boolean,
        val isCustomizeOpen: Boolean,
        val isEditingLayout: Boolean,
        val movingAppPackage: String?,
        val showCustomModeTip: Boolean,
        val selectedPkg: String?,
        val clockMillis: Long,
        val telemetry: DeviceTelemetry,
        val systemUsage: Map<String, AppUsageSnapshot>,
        val hasUsageAccess: Boolean
    )

    private val ephemeralFlow = combine(
        rawAppsFlow,
        isLoadingFlow,
        searchQueryFlow,
        activeTagFlow,
        isDrawerOpenFlow
    ) { rawApps, isLoading, query, tag, drawerOpen ->
        listOf(rawApps, isLoading, query, tag, drawerOpen)
    }.combine(
        combine(
            isCustomizeOpenFlow,
            isEditingLayoutFlow,
            movingAppPkgFlow,
            customModeTipFlow,
            selectedAppPkgFlow
        ) { customizeOpen, editingLayout, movingPkg, showTip, selectedPkg ->
            listOf(customizeOpen, editingLayout, movingPkg, showTip, selectedPkg)
        }.combine(
            combine(
                clockMillisFlow,
                telemetryFlow,
                systemUsageFlow,
                hasUsageAccessFlow
            ) { clockMillis, telemetry, systemUsage, hasUsageAccess ->
                listOf(clockMillis, telemetry, systemUsage, hasUsageAccess)
            }
        ) { a, b -> a + b }
    ) { part1, part2 ->
        @Suppress("UNCHECKED_CAST")
        EphemeralState(
            rawApps = part1[0] as List<AppItem>,
            isLoading = part1[1] as Boolean,
            query = part1[2] as String,
            activeTag = part1[3] as String?,
            isDrawerOpen = part1[4] as Boolean,
            isCustomizeOpen = part2[0] as Boolean,
            isEditingLayout = part2[1] as Boolean,
            movingAppPackage = part2[2] as String?,
            showCustomModeTip = part2[3] as Boolean,
            selectedPkg = part2[4] as String?,
            clockMillis = part2[5] as Long,
            telemetry = part2[6] as DeviceTelemetry,
            systemUsage = part2[7] as Map<String, AppUsageSnapshot>,
            hasUsageAccess = part2[8] as Boolean
        )
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        prefsRepo.persistedDataFlow,
        ephemeralFlow
    ) { persisted: LauncherPersistedData, eph: EphemeralState ->
        val prefs = persisted.preferences
        val pinnedSet = persisted.pinnedPackages.toSet()

        val enrichedApps = eph.rawApps.map { app ->
            val localCount = persisted.launchCounts[app.packageName] ?: 0
            val localLastLaunched = persisted.lastLaunchedTimestamps[app.packageName] ?: 0L
            val sysUsage = eph.systemUsage[app.packageName]
            app.copy(
                customLabel = persisted.appAliases[app.packageName],
                tags = persisted.appTags[app.packageName].orEmpty(),
                launchCount = maxOf(localCount, sysUsage?.launchCount ?: 0),
                lastLaunchedAt = maxOf(localLastLaunched, sysUsage?.lastUsedAt ?: 0L),
                isPinned = app.packageName in pinnedSet,
                isHidden = app.packageName in persisted.hiddenPackages
            )
        }

        val appByPkg = enrichedApps.associateBy { it.packageName }
        val pinnedApps = persisted.pinnedPackages.mapNotNull { pkg -> appByPkg[pkg] }

        val visibleApps = if (prefs.showHiddenApps) {
            enrichedApps
        } else {
            enrichedApps.filterNot { it.isHidden }
        }

        val mostUsedApps = visibleApps
            .filter { it.launchCount > 0 || it.lastLaunchedAt > 0L }
            .sortedWith(
                compareByDescending<AppItem> { it.launchCount }
                    .thenByDescending { it.lastLaunchedAt }
                    .thenBy { it.displayLabel.lowercase() }
            )
            .take(8)

        val allTags = visibleApps
            .flatMap { it.tags }
            .distinct()
            .sorted()

        val tagFiltered = if (eph.activeTag != null) {
            visibleApps.filter { app ->
                app.tags.any { it.equals(eph.activeTag, ignoreCase = true) } ||
                    app.category.displayName.equals(eph.activeTag, ignoreCase = true)
            }
        } else {
            visibleApps
        }

        val effectiveSort = if (prefs.drawerViewMode == DrawerViewMode.CATEGORIES &&
            prefs.sortOption == AppSortOption.CUSTOM_MANUAL
        ) {
            AppSortOption.BY_CATEGORY
        } else {
            prefs.sortOption
        }
        val sortedDrawerApps = sortApps(tagFiltered, effectiveSort, persisted.customAppOrder)
        val drawerDisplayApps = if (eph.isDrawerOpen && eph.query.isNotBlank()) {
            SearchEngine.filterAndRankApps(sortedDrawerApps, eph.query)
        } else {
            sortedDrawerApps
        }
        val effectiveGrouping = if (prefs.drawerViewMode == DrawerViewMode.CATEGORIES) {
            GroupingMode.CATEGORY
        } else {
            prefs.groupingMode
        }
        val groupedSections = groupApps(drawerDisplayApps, effectiveGrouping)

        val searchResults = if (eph.query.isNotBlank()) {
            SearchEngine.filterAndRankApps(visibleApps, eph.query)
        } else {
            emptyList()
        }

        val instantResult = SearchEngine.evaluateInstant(eph.query)
        val selectedApp = eph.selectedPkg?.let { appByPkg[it] }

        LauncherUiState(
            preferences = prefs,
            allApps = enrichedApps,
            pinnedApps = pinnedApps,
            mostUsedApps = mostUsedApps,
            drawerApps = sortedDrawerApps,
            groupedDrawerApps = groupedSections,
            searchResults = searchResults,
            instantResult = instantResult,
            availableTags = allTags,
            activeTagFilter = eph.activeTag,
            searchQuery = eph.query,
            currentTimeMillis = eph.clockMillis,
            telemetry = eph.telemetry,
            quickNotes = persisted.quickNotes,
            hasUsageAccess = eph.hasUsageAccess,
            isDrawerOpen = eph.isDrawerOpen,
            isCustomizeSheetOpen = eph.isCustomizeOpen,
            isEditingLayout = eph.isEditingLayout,
            movingAppPackage = eph.movingAppPackage,
            showCustomModeTip = eph.showCustomModeTip,
            selectedAppForMenu = selectedApp,
            hiddenCount = persisted.hiddenPackages.size,
            isLoadingApps = eph.isLoading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    fun onHostResumed() {
        telemetryFlow.value = appsRepo.readDeviceTelemetry()
        refreshUsageStats()
    }

    fun refreshUsageStats() {
        val allowed = appsRepo.hasUsageAccess()
        hasUsageAccessFlow.value = allowed
        if (!allowed) {
            systemUsageFlow.value = emptyMap()
            return
        }
        viewModelScope.launch {
            systemUsageFlow.value = appsRepo.queryDeviceUsageStats()
        }
    }

    fun openUsageAccessSettings() {
        appsRepo.openUsageAccessSettings()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            isLoadingFlow.value = true
            val loaded = appsRepo.loadLaunchableApps()
            rawAppsFlow.value = loaded
            isLoadingFlow.value = false
            // Seed initial pinned favorites on very first launch
            val defaultCandidates = pickDefaultPinnedPackages(loaded)
            prefsRepo.ensureInitialPins(defaultCandidates)
        }
    }

    private fun pickDefaultPinnedPackages(apps: List<AppItem>): List<String> {
        val preferredKeywords = listOf(
            "dialer", "phone", "messaging", "sms", "chrome", "browser",
            "camera", "photos", "gallery", "settings", "clock", "play"
        )
        val picked = mutableListOf<String>()
        for (keyword in preferredKeywords) {
            val match = apps.firstOrNull { app ->
                app.packageName !in picked &&
                    (app.packageName.lowercase().contains(keyword) ||
                        app.originalLabel.lowercase().contains(keyword))
            }
            if (match != null) picked.add(match.packageName)
            if (picked.size >= 4) break
        }
        if (picked.size < 4) {
            apps.forEach { app ->
                if (app.packageName !in picked && picked.size < 4) {
                    picked.add(app.packageName)
                }
            }
        }
        return picked
    }

    private fun sortApps(
        apps: List<AppItem>,
        sortOption: AppSortOption,
        customOrder: List<String> = emptyList()
    ): List<AppItem> {
        return when (sortOption) {
            AppSortOption.ALPHABETICAL_ASC ->
                apps.sortedBy { it.displayLabel.lowercase() }
            AppSortOption.ALPHABETICAL_DESC ->
                apps.sortedByDescending { it.displayLabel.lowercase() }
            AppSortOption.MOST_USED ->
                apps.sortedWith(
                    compareByDescending<AppItem> { it.launchCount }
                        .thenByDescending { it.lastLaunchedAt }
                        .thenBy { it.displayLabel.lowercase() }
                )
            AppSortOption.RECENTLY_USED ->
                apps.sortedWith(
                    compareByDescending<AppItem> { it.lastLaunchedAt }
                        .thenByDescending { it.launchCount }
                        .thenBy { it.displayLabel.lowercase() }
                )
            AppSortOption.RECENTLY_INSTALLED ->
                apps.sortedWith(
                    compareByDescending<AppItem> { it.installTime }
                        .thenBy { it.displayLabel.lowercase() }
                )
            AppSortOption.RECENTLY_UPDATED ->
                apps.sortedWith(
                    compareByDescending<AppItem> { it.updateTime }
                        .thenBy { it.displayLabel.lowercase() }
                )
            AppSortOption.PINNED_FIRST ->
                apps.sortedWith(
                    compareByDescending<AppItem> { it.isPinned }
                        .thenBy { it.displayLabel.lowercase() }
                )
            AppSortOption.BY_CATEGORY ->
                apps.sortedWith(
                    compareBy<AppItem> { it.category.ordinal }
                        .thenBy { it.displayLabel.lowercase() }
                )
            AppSortOption.CUSTOM_MANUAL -> {
                val indexMap = customOrder.withIndex().associate { it.value to it.index }
                apps.sortedWith(
                    compareBy<AppItem> { indexMap[it.packageName] ?: Int.MAX_VALUE }
                        .thenBy { it.displayLabel.lowercase() }
                )
            }
        }
    }

    private fun groupApps(apps: List<AppItem>, groupingMode: GroupingMode): List<AppSection> {
        if (apps.isEmpty()) return emptyList()
        return when (groupingMode) {
            GroupingMode.NONE -> listOf(AppSection(title = "", apps = apps))
            GroupingMode.ALPHABETICAL -> {
                apps.groupBy { app ->
                    val first = app.displayLabel.trim().firstOrNull()?.uppercaseChar()
                    if (first != null && first in 'A'..'Z') first.toString() else "#"
                }.entries.sortedBy { it.key }.map { (letter, group) ->
                    AppSection(title = letter, apps = group)
                }
            }
            GroupingMode.CATEGORY -> {
                apps.groupBy { it.category }
                    .entries
                    .sortedBy { it.key.ordinal }
                    .map { (cat, group) ->
                        AppSection(title = cat.displayName, apps = group)
                    }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun clearSearch() {
        searchQueryFlow.value = ""
    }

    fun selectTagFilter(tag: String?) {
        activeTagFlow.update { current -> if (current == tag) null else tag }
    }

    fun setDrawerOpen(open: Boolean) {
        isDrawerOpenFlow.value = open
        if (!open) {
            isEditingLayoutFlow.value = false
            movingAppPkgFlow.value = null
        }
    }

    fun setCustomizeSheetOpen(open: Boolean) {
        isCustomizeOpenFlow.value = open
    }

    fun setEditingLayout(editing: Boolean) {
        isEditingLayoutFlow.value = editing
        if (!editing) {
            movingAppPkgFlow.value = null
        }
    }

    fun toggleEditLayoutMode() {
        setEditingLayout(!isEditingLayoutFlow.value)
    }

    fun startMovingApp(packageName: String) {
        isEditingLayoutFlow.value = true
        movingAppPkgFlow.value = packageName
        dismissAppContextMenu()
    }

    fun clearMovingSelection() {
        movingAppPkgFlow.value = null
    }

    fun onAppTapInEditMode(targetPackageName: String) {
        val movingPkg = movingAppPkgFlow.value
        if (movingPkg == null) {
            movingAppPkgFlow.value = targetPackageName
            return
        }
        if (movingPkg == targetPackageName) {
            movingAppPkgFlow.value = null
            return
        }
        moveAppToTargetSlot(movingPkg, targetPackageName)
        movingAppPkgFlow.value = null
    }

    fun nudgeMovingApp(delta: Int) {
        val movingPkg = movingAppPkgFlow.value ?: return
        val currentList = uiState.value.drawerApps.map { it.packageName }.toMutableList()
        val fromIdx = currentList.indexOf(movingPkg)
        if (fromIdx == -1) return
        val toIdx = (fromIdx + delta).coerceIn(0, currentList.lastIndex)
        if (fromIdx == toIdx) return
        currentList.removeAt(fromIdx)
        currentList.add(toIdx, movingPkg)
        viewModelScope.launch {
            prefsRepo.saveCustomAppOrder(currentList)
            if (uiState.value.preferences.sortOption != AppSortOption.CUSTOM_MANUAL) {
                prefsRepo.updatePreferences { it.copy(sortOption = AppSortOption.CUSTOM_MANUAL) }
            }
        }
    }

    private fun moveAppToTargetSlot(fromPkg: String, toPkg: String) {
        val currentList = uiState.value.drawerApps.map { it.packageName }.toMutableList()
        val fromIdx = currentList.indexOf(fromPkg)
        val toIdx = currentList.indexOf(toPkg)
        if (fromIdx == -1 || toIdx == -1 || fromIdx == toIdx) return
        currentList.removeAt(fromIdx)
        currentList.add(toIdx, fromPkg)
        viewModelScope.launch {
            prefsRepo.saveCustomAppOrder(currentList)
            if (uiState.value.preferences.sortOption != AppSortOption.CUSTOM_MANUAL) {
                prefsRepo.updatePreferences { it.copy(sortOption = AppSortOption.CUSTOM_MANUAL) }
            }
        }
    }

    fun openAppContextMenu(app: AppItem) {
        selectedAppPkgFlow.value = app.packageName
    }

    fun dismissAppContextMenu() {
        selectedAppPkgFlow.value = null
    }

    fun launchApp(app: AppItem) {
        val launched = appsRepo.launchApp(app)
        if (launched) {
            viewModelScope.launch {
                prefsRepo.recordAppLaunch(app.packageName)
            }
        }
    }

    fun openAppInfo(packageName: String) {
        appsRepo.openAppInfo(packageName)
        dismissAppContextMenu()
    }

    fun uninstallApp(packageName: String) {
        appsRepo.uninstallApp(packageName)
        dismissAppContextMenu()
    }

    fun openSystemSettings(action: String) {
        appsRepo.openSystemSettings(action)
    }

    fun openDefaultHomeSettings() {
        appsRepo.openSystemSettings(Settings.ACTION_HOME_SETTINGS)
    }

    fun searchWeb(query: String) {
        val encoded = Uri.encode(query.trim())
        appsRepo.openWebUrl("https://www.google.com/search?q=$encoded")
    }

    fun togglePinApp(packageName: String) {
        viewModelScope.launch {
            prefsRepo.togglePinPackage(packageName)
        }
    }

    fun toggleHideApp(packageName: String) {
        viewModelScope.launch {
            prefsRepo.toggleHidePackage(packageName)
            dismissAppContextMenu()
        }
    }

    fun setAppAlias(packageName: String, alias: String?) {
        viewModelScope.launch {
            prefsRepo.setAppAlias(packageName, alias)
        }
    }

    fun setAppTags(packageName: String, tags: List<String>) {
        viewModelScope.launch {
            prefsRepo.setAppTags(packageName, tags)
        }
    }

    fun addQuickNote(text: String) {
        viewModelScope.launch {
            prefsRepo.addQuickNote(text)
        }
    }

    fun toggleQuickNote(id: String) {
        viewModelScope.launch {
            prefsRepo.toggleQuickNote(id)
        }
    }

    fun deleteQuickNote(id: String) {
        viewModelScope.launch {
            prefsRepo.deleteQuickNote(id)
        }
    }

    // Customization setters
    fun setSortOption(option: AppSortOption) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(sortOption = option) }
        }
        if (option == AppSortOption.CUSTOM_MANUAL) {
            triggerCustomModeTip()
        }
    }

    fun setDrawerViewMode(mode: DrawerViewMode) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { current ->
                if (mode == DrawerViewMode.CATEGORIES) {
                    current.copy(drawerViewMode = mode, sortOption = AppSortOption.BY_CATEGORY)
                } else {
                    current.copy(drawerViewMode = mode)
                }
            }
        }
        if (mode == DrawerViewMode.PAGED_ONE_UI) {
            triggerCustomModeTip()
        } else {
            dismissCustomModeTip()
        }
        if (mode == DrawerViewMode.CATEGORIES || mode == DrawerViewMode.LIST) {
            setEditingLayout(false)
        }
    }

    fun triggerCustomModeTip() {
        customModeTipFlow.value = true
        tipDismissJob?.cancel()
        tipDismissJob = viewModelScope.launch {
            delay(5_500L)
            customModeTipFlow.value = false
        }
    }

    fun dismissCustomModeTip() {
        tipDismissJob?.cancel()
        customModeTipFlow.value = false
    }

    fun setHomeLayoutMode(mode: HomeScreenLayoutMode) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(homeLayoutMode = mode) }
            if (mode == HomeScreenLayoutMode.HOME_ONLY) {
                isDrawerOpenFlow.value = false
            }
        }
    }

    fun setGroupingMode(mode: GroupingMode) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(groupingMode = mode) }
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(gridColumns = columns) }
        }
    }

    fun setDrawerPageRows(rows: Int) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(drawerPageRows = rows) }
        }
    }

    fun setFavoritesColumns(columns: Int) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(favoritesColumns = columns) }
        }
    }

    fun setIconShape(shape: IconShapeStyle) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(iconShape = shape) }
        }
    }

    fun setIconSize(size: IconSizeOption) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(iconSize = size) }
        }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(showAppLabels = show) }
        }
    }

    fun setShowPinnedLabels(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(showPinnedLabels = show) }
        }
    }

    fun setShowHiddenApps(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(showHiddenApps = show) }
        }
    }

    fun setSearchBarPosition(position: SearchBarPosition) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(searchBarPosition = position) }
        }
    }

    fun setClockStyle(style: ClockStyle) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(clockStyle = style) }
        }
    }

    fun setClockAlignment(alignment: ClockAlignment) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(clockAlignment = alignment) }
        }
    }

    fun setShowClockSeconds(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(showClockSeconds = show) }
        }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(use24HourClock = use24h) }
        }
    }

    fun setCardCornerRadius(radiusDp: Float) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(cardCornerRadiusDp = radiusDp) }
        }
    }

    fun setSurfaceOpacity(opacity: Float) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(surfaceOpacity = opacity) }
        }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(wallpaperPreset = preset) }
        }
    }

    fun setCustomWallpaperUri(uri: String?) {
        viewModelScope.launch {
            prefsRepo.updatePreferences {
                it.copy(
                    customWallpaperUri = uri,
                    wallpaperPreset = if (uri != null) WallpaperPreset.CUSTOM_PHOTO else WallpaperPreset.NORDIC_DUSK
                )
            }
        }
    }

    fun setWallpaperDim(dim: Float) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(wallpaperDim = dim) }
        }
    }

    fun setAccentPalette(palette: AccentPalette) {
        viewModelScope.launch {
            prefsRepo.updatePreferences {
                it.copy(
                    accentPalette = palette,
                    useDynamicColor = false,
                    adaptColorsToWallpaper = false
                )
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(themeMode = mode) }
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(useDynamicColor = enabled) }
        }
    }

    fun setAdaptColorsToWallpaper(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences {
                it.copy(
                    adaptColorsToWallpaper = enabled,
                    useDynamicColor = if (enabled) false else it.useDynamicColor
                )
            }
        }
    }

    fun setThemedAppIcons(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(themedAppIcons = enabled) }
        }
    }

    fun toggleWidget(widgetId: HomeWidgetId) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { current ->
                val updated = current.enabledWidgets.toMutableSet()
                if (widgetId in updated) updated.remove(widgetId) else updated.add(widgetId)
                current.copy(enabledWidgets = updated)
            }
        }
    }

    fun moveWidget(widgetId: HomeWidgetId, direction: Int) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { current ->
                val list = current.widgetOrder.toMutableList()
                val idx = list.indexOf(widgetId)
                if (idx == -1) return@updatePreferences current
                val newIdx = (idx + direction).coerceIn(0, list.lastIndex)
                if (newIdx == idx) return@updatePreferences current
                list.removeAt(idx)
                list.add(newIdx, widgetId)
                current.copy(widgetOrder = list)
            }
        }
    }

    fun setCustomHorizontalSpacing(dp: Float) {
        viewModelScope.launch {
            prefsRepo.updatePreferences {
                it.copy(customHorizontalSpacingDp = dp.coerceIn(0f, 24f))
            }
        }
    }

    fun setCustomVerticalSpacing(dp: Float) {
        viewModelScope.launch {
            prefsRepo.updatePreferences {
                it.copy(customVerticalSpacingDp = dp.coerceIn(2f, 28f))
            }
        }
    }

    fun addOrMoveCustomPageWidget(widgetId: HomeWidgetId, pageIndex: Int) {
        val targetPage = pageIndex.coerceAtLeast(0)
        viewModelScope.launch {
            prefsRepo.updatePreferences { current ->
                val filtered = current.customPageWidgets.filterNot { it.widgetId == widgetId }
                current.copy(
                    customPageWidgets = filtered + CustomWidgetPlacement(
                        widgetId = widgetId,
                        pageIndex = targetPage
                    )
                )
            }
        }
    }

    fun removeCustomPageWidget(widgetId: HomeWidgetId) {
        viewModelScope.launch {
            prefsRepo.updatePreferences { current ->
                current.copy(
                    customPageWidgets = current.customPageWidgets.filterNot { it.widgetId == widgetId }
                )
            }
        }
    }

    fun toggleCustomPageWidget(widgetId: HomeWidgetId, pageIndex: Int = 0) {
        val targetPage = pageIndex.coerceAtLeast(0)
        viewModelScope.launch {
            prefsRepo.updatePreferences { current ->
                val exists = current.customPageWidgets.any { it.widgetId == widgetId }
                val updated = if (exists) {
                    current.customPageWidgets.filterNot { it.widgetId == widgetId }
                } else {
                    current.customPageWidgets + CustomWidgetPlacement(widgetId, targetPage)
                }
                current.copy(customPageWidgets = updated)
            }
        }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            prefsRepo.resetAllCustomization()
        }
    }
}
