package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppSortOption
import com.example.model.DrawerViewMode
import com.example.model.GroupingMode
import com.example.model.HomeScreenLayoutMode
import com.example.model.SearchBarPosition
import com.example.ui.components.AppContextDialog
import com.example.ui.components.AppDrawerSheet
import com.example.ui.components.AppIconGridItem
import com.example.ui.components.AppIconListItem
import com.example.ui.components.CategoryFolderSectionCard
import com.example.ui.components.ClockHeader
import com.example.ui.components.CustomModeTipBanner
import com.example.ui.components.CustomizeHomeSheet
import com.example.ui.components.HomeWidgetSection
import com.example.ui.components.KovaSearchBar
import com.example.ui.components.ManualLayoutEditorBar
import com.example.ui.components.OneUiPagedAppGrid
import com.example.ui.components.UniversalSearchResultsPanel
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.LocalWallpaperAdaptiveTokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel
) {
    val prefs = uiState.preferences
    val adaptiveTokens = LocalWallpaperAdaptiveTokens.current
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var modeMenuExpanded by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onHostResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (uiState.isDrawerOpen) {
        BackHandler {
            viewModel.setDrawerOpen(false)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(uiState.isDrawerOpen, prefs.homeLayoutMode) {
                if (!uiState.isDrawerOpen && prefs.homeLayoutMode == HomeScreenLayoutMode.HOME_AND_DRAWER) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccumulator = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragAccumulator += dragAmount
                            if (dragAccumulator < -90f) {
                                viewModel.setDrawerOpen(true)
                                dragAccumulator = 0f
                            }
                        }
                    )
                }
            }
    ) {
        // Wallpaper & atmospheric scrim
        WallpaperBackdrop(
            preset = prefs.wallpaperPreset,
            customWallpaperUri = prefs.customWallpaperUri,
            dimAmount = prefs.wallpaperDim
        )

        // Main Home Screen Canvas
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 680.dp)
                .align(Alignment.Center)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { },
                    onLongClick = { viewModel.setCustomizeSheetOpen(true) }
                )
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val activeWidgets = remember(prefs.widgetOrder, prefs.enabledWidgets) {
                prefs.widgetOrder.filter { it in prefs.enabledWidgets }
            }

            if (prefs.searchBarPosition == SearchBarPosition.TOP) {
                Spacer(modifier = Modifier.height(14.dp))
                ClockHeader(
                    currentTimeMillis = uiState.currentTimeMillis,
                    clockStyle = prefs.clockStyle,
                    alignment = prefs.clockAlignment,
                    use24Hour = prefs.use24HourClock,
                    showSeconds = prefs.showClockSeconds,
                    surfaceOpacity = prefs.surfaceOpacity
                )
                Spacer(modifier = Modifier.height(16.dp))
                KovaSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    onClear = viewModel::clearSearch,
                    onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) },
                    onSubmitFirst = {
                        uiState.searchResults.firstOrNull()?.let(viewModel::launchApp)
                    },
                    cornerRadiusDp = prefs.cardCornerRadiusDp,
                    surfaceOpacity = prefs.surfaceOpacity
                )
                Spacer(modifier = Modifier.height(10.dp))
                UniversalSearchResultsPanel(
                    query = uiState.searchQuery,
                    instantResult = uiState.instantResult,
                    matchedApps = uiState.searchResults,
                    iconShape = prefs.iconShape,
                    iconSize = prefs.iconSize,
                    showLabels = prefs.showAppLabels,
                    cornerRadiusDp = prefs.cardCornerRadiusDp,
                    surfaceOpacity = prefs.surfaceOpacity,
                    onLaunchApp = viewModel::launchApp,
                    onLongPressApp = viewModel::openAppContextMenu,
                    onSearchWeb = viewModel::searchWeb
                )
            } else if (prefs.searchBarPosition == SearchBarPosition.MIDDLE) {
                Spacer(modifier = Modifier.height(14.dp))
                ClockHeader(
                    currentTimeMillis = uiState.currentTimeMillis,
                    clockStyle = prefs.clockStyle,
                    alignment = prefs.clockAlignment,
                    use24Hour = prefs.use24HourClock,
                    showSeconds = prefs.showClockSeconds,
                    surfaceOpacity = prefs.surfaceOpacity
                )
                Spacer(modifier = Modifier.height(14.dp))
            } else {
                // BOTTOM search bar
                Spacer(modifier = Modifier.height(16.dp))
                ClockHeader(
                    currentTimeMillis = uiState.currentTimeMillis,
                    clockStyle = prefs.clockStyle,
                    alignment = prefs.clockAlignment,
                    use24Hour = prefs.use24HourClock,
                    showSeconds = prefs.showClockSeconds,
                    surfaceOpacity = prefs.surfaceOpacity
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Scrollable Modular Widgets Canvas
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 6.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (prefs.searchBarPosition == SearchBarPosition.MIDDLE) {
                    val topWidget = activeWidgets.firstOrNull()
                    val restWidgets = if (activeWidgets.size > 1) activeWidgets.drop(1) else emptyList()

                    if (topWidget != null) {
                        item(key = "widget_${topWidget.name}") {
                            HomeWidgetSection(
                                widgetId = topWidget,
                                preferences = prefs,
                                pinnedApps = uiState.pinnedApps,
                                mostUsedApps = uiState.mostUsedApps,
                                hasUsageAccess = uiState.hasUsageAccess,
                                availableTags = uiState.availableTags,
                                activeTagFilter = uiState.activeTagFilter,
                                telemetry = uiState.telemetry,
                                quickNotes = uiState.quickNotes,
                                onLaunchApp = viewModel::launchApp,
                                onLongPressApp = viewModel::openAppContextMenu,
                                onOpenDrawerWithTag = { tag ->
                                    viewModel.selectTagFilter(tag)
                                    viewModel.setDrawerOpen(true)
                                },
                                onOpenDrawer = { viewModel.setDrawerOpen(true) },
                                onOpenMostUsedDrawer = {
                                    viewModel.setSortOption(AppSortOption.MOST_USED)
                                    viewModel.setDrawerOpen(true)
                                },
                                onRequestUsageAccess = viewModel::openUsageAccessSettings,
                                onAddQuickNote = viewModel::addQuickNote,
                                onToggleQuickNote = viewModel::toggleQuickNote,
                                onDeleteQuickNote = viewModel::deleteQuickNote,
                                onOpenSystemSettings = viewModel::openSystemSettings,
                                onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) }
                            )
                        }
                    }

                    item(key = "middle_search") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            KovaSearchBar(
                                query = uiState.searchQuery,
                                onQueryChange = viewModel::onSearchQueryChange,
                                onClear = viewModel::clearSearch,
                                onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) },
                                onSubmitFirst = {
                                    uiState.searchResults.firstOrNull()?.let(viewModel::launchApp)
                                },
                                cornerRadiusDp = prefs.cardCornerRadiusDp,
                                surfaceOpacity = prefs.surfaceOpacity
                            )
                            UniversalSearchResultsPanel(
                                query = uiState.searchQuery,
                                instantResult = uiState.instantResult,
                                matchedApps = uiState.searchResults,
                                iconShape = prefs.iconShape,
                                iconSize = prefs.iconSize,
                                showLabels = prefs.showAppLabels,
                                cornerRadiusDp = prefs.cardCornerRadiusDp,
                                surfaceOpacity = prefs.surfaceOpacity,
                                onLaunchApp = viewModel::launchApp,
                                onLongPressApp = viewModel::openAppContextMenu,
                                onSearchWeb = viewModel::searchWeb
                            )
                        }
                    }

                    items(restWidgets, key = { "widget_${it.name}" }) { widgetId ->
                        HomeWidgetSection(
                            widgetId = widgetId,
                            preferences = prefs,
                            pinnedApps = uiState.pinnedApps,
                            mostUsedApps = uiState.mostUsedApps,
                            hasUsageAccess = uiState.hasUsageAccess,
                            availableTags = uiState.availableTags,
                            activeTagFilter = uiState.activeTagFilter,
                            telemetry = uiState.telemetry,
                            quickNotes = uiState.quickNotes,
                            onLaunchApp = viewModel::launchApp,
                            onLongPressApp = viewModel::openAppContextMenu,
                            onOpenDrawerWithTag = { tag ->
                                viewModel.selectTagFilter(tag)
                                viewModel.setDrawerOpen(true)
                            },
                            onOpenDrawer = { viewModel.setDrawerOpen(true) },
                            onOpenMostUsedDrawer = {
                                viewModel.setSortOption(AppSortOption.MOST_USED)
                                viewModel.setDrawerOpen(true)
                            },
                            onRequestUsageAccess = viewModel::openUsageAccessSettings,
                            onAddQuickNote = viewModel::addQuickNote,
                            onToggleQuickNote = viewModel::toggleQuickNote,
                            onDeleteQuickNote = viewModel::deleteQuickNote,
                            onOpenSystemSettings = viewModel::openSystemSettings,
                            onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) }
                        )
                    }
                } else {
                    items(activeWidgets, key = { "widget_${it.name}" }) { widgetId ->
                        HomeWidgetSection(
                            widgetId = widgetId,
                            preferences = prefs,
                            pinnedApps = uiState.pinnedApps,
                            mostUsedApps = uiState.mostUsedApps,
                            hasUsageAccess = uiState.hasUsageAccess,
                            availableTags = uiState.availableTags,
                            activeTagFilter = uiState.activeTagFilter,
                            telemetry = uiState.telemetry,
                            quickNotes = uiState.quickNotes,
                            onLaunchApp = viewModel::launchApp,
                            onLongPressApp = viewModel::openAppContextMenu,
                            onOpenDrawerWithTag = { tag ->
                                viewModel.selectTagFilter(tag)
                                if (prefs.homeLayoutMode == HomeScreenLayoutMode.HOME_AND_DRAWER) {
                                    viewModel.setDrawerOpen(true)
                                }
                            },
                            onOpenDrawer = { viewModel.setDrawerOpen(true) },
                            onOpenMostUsedDrawer = {
                                viewModel.setSortOption(AppSortOption.MOST_USED)
                                if (prefs.homeLayoutMode == HomeScreenLayoutMode.HOME_AND_DRAWER) {
                                    viewModel.setDrawerOpen(true)
                                }
                            },
                            onRequestUsageAccess = viewModel::openUsageAccessSettings,
                            onAddQuickNote = viewModel::addQuickNote,
                            onToggleQuickNote = viewModel::toggleQuickNote,
                            onDeleteQuickNote = viewModel::deleteQuickNote,
                            onOpenSystemSettings = viewModel::openSystemSettings,
                            onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) }
                        )
                    }
                }

                // One UI "Home Screen Only" mode: inline All Apps section right on Home!
                if (prefs.homeLayoutMode == HomeScreenLayoutMode.HOME_ONLY) {
                    item(key = "home_only_all_apps") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(prefs.cardCornerRadiusDp.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = prefs.surfaceOpacity),
                            border = BorderStroke(1.dp, adaptiveTokens.cardBorderTint),
                            tonalElevation = 4.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ALL APPS (${uiState.drawerApps.size}) • ${prefs.sortOption.shortLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (prefs.drawerViewMode == DrawerViewMode.GRID || prefs.drawerViewMode == DrawerViewMode.PAGED_ONE_UI) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (uiState.isEditingLayout) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                },
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable { viewModel.toggleEditLayoutMode() }
                                                    .testTag("home_only_reorder_pill")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.OpenWith,
                                                        contentDescription = "Reorder icons",
                                                        tint = if (uiState.isEditingLayout) {
                                                            MaterialTheme.colorScheme.onPrimary
                                                        } else {
                                                            MaterialTheme.colorScheme.primary
                                                        },
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = if (uiState.isEditingLayout) "Done" else "Edit Layout",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (uiState.isEditingLayout) {
                                                            MaterialTheme.colorScheme.onPrimary
                                                        } else {
                                                            MaterialTheme.colorScheme.primary
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = prefs.drawerViewMode.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (uiState.isEditingLayout &&
                                    (prefs.drawerViewMode == DrawerViewMode.GRID ||
                                        prefs.drawerViewMode == DrawerViewMode.PAGED_ONE_UI)
                                ) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val movingApp = uiState.movingAppPackage?.let { pkg ->
                                        uiState.drawerApps.firstOrNull { it.packageName == pkg }
                                    }
                                    ManualLayoutEditorBar(
                                        movingApp = movingApp,
                                        pageSize = prefs.gridColumns * prefs.drawerPageRows.coerceIn(3, 5),
                                        showPageControls = prefs.drawerViewMode == DrawerViewMode.PAGED_ONE_UI,
                                        onNudge = viewModel::nudgeMovingApp,
                                        onClearSelection = viewModel::clearMovingSelection,
                                        onDone = { viewModel.setEditingLayout(false) }
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                when (prefs.drawerViewMode) {
                                    DrawerViewMode.PAGED_ONE_UI -> {
                                        OneUiPagedAppGrid(
                                            apps = uiState.drawerApps,
                                            columns = prefs.gridColumns.coerceIn(3, 6),
                                            rowsPerPage = prefs.drawerPageRows.coerceIn(3, 5),
                                            preferences = prefs,
                                            isEditingLayout = uiState.isEditingLayout,
                                            movingAppPackage = uiState.movingAppPackage,
                                            onToggleEditLayout = viewModel::toggleEditLayoutMode,
                                            onSetHorizontalSpacing = viewModel::setCustomHorizontalSpacing,
                                            onSetVerticalSpacing = viewModel::setCustomVerticalSpacing,
                                            onAddOrMoveWidget = viewModel::addOrMoveCustomPageWidget,
                                            onRemoveWidget = viewModel::removeCustomPageWidget,
                                            customWidgetContent = { widgetId ->
                                                HomeWidgetSection(
                                                    widgetId = widgetId,
                                                    preferences = prefs,
                                                    pinnedApps = uiState.pinnedApps,
                                                    mostUsedApps = uiState.mostUsedApps,
                                                    hasUsageAccess = uiState.hasUsageAccess,
                                                    availableTags = uiState.availableTags,
                                                    activeTagFilter = uiState.activeTagFilter,
                                                    telemetry = uiState.telemetry,
                                                    quickNotes = uiState.quickNotes,
                                                    onLaunchApp = viewModel::launchApp,
                                                    onLongPressApp = viewModel::openAppContextMenu,
                                                    onOpenDrawerWithTag = viewModel::selectTagFilter,
                                                    onOpenDrawer = { viewModel.setDrawerOpen(true) },
                                                    onOpenMostUsedDrawer = { viewModel.setSortOption(AppSortOption.MOST_USED) },
                                                    onRequestUsageAccess = viewModel::openUsageAccessSettings,
                                                    onAddQuickNote = viewModel::addQuickNote,
                                                    onToggleQuickNote = viewModel::toggleQuickNote,
                                                    onDeleteQuickNote = viewModel::deleteQuickNote,
                                                    onOpenSystemSettings = viewModel::openSystemSettings,
                                                    onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) }
                                                )
                                            },
                                            onLaunchApp = { app ->
                                                if (uiState.isEditingLayout) {
                                                    viewModel.onAppTapInEditMode(app.packageName)
                                                } else {
                                                    viewModel.launchApp(app)
                                                }
                                            },
                                            onLongPressApp = viewModel::openAppContextMenu,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 340.dp, max = 560.dp)
                                        )
                                    }
                                    DrawerViewMode.CATEGORIES -> {
                                        val cols = prefs.gridColumns.coerceIn(3, 6)
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            uiState.groupedDrawerApps.forEach { section ->
                                                CategoryFolderSectionCard(
                                                    section = section,
                                                    columns = cols,
                                                    preferences = prefs,
                                                    onLaunchApp = viewModel::launchApp,
                                                    onLongPressApp = viewModel::openAppContextMenu
                                                )
                                            }
                                        }
                                    }
                                    DrawerViewMode.LIST -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            uiState.drawerApps.forEach { app ->
                                                AppIconListItem(
                                                    app = app,
                                                    iconShape = prefs.iconShape,
                                                    onClick = { viewModel.launchApp(app) },
                                                    onLongClick = { viewModel.openAppContextMenu(app) }
                                                )
                                            }
                                        }
                                    }
                                    DrawerViewMode.GRID -> {
                                        val cols = prefs.gridColumns.coerceIn(3, 6)
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            uiState.drawerApps.chunked(cols).forEach { rowApps ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    rowApps.forEach { app ->
                                                        AppIconGridItem(
                                                            app = app,
                                                            iconShape = prefs.iconShape,
                                                            iconSize = prefs.iconSize,
                                                            showLabel = prefs.showAppLabels,
                                                            isEditMode = uiState.isEditingLayout,
                                                            isSelectedForMove = app.packageName == uiState.movingAppPackage,
                                                            onClick = {
                                                                if (uiState.isEditingLayout) {
                                                                    viewModel.onAppTapInEditMode(app.packageName)
                                                                } else {
                                                                    viewModel.launchApp(app)
                                                                }
                                                            },
                                                            onLongClick = { viewModel.openAppContextMenu(app) },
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
                    }
                }
            }

            if (prefs.searchBarPosition == SearchBarPosition.BOTTOM) {
                UniversalSearchResultsPanel(
                    query = uiState.searchQuery,
                    instantResult = uiState.instantResult,
                    matchedApps = uiState.searchResults,
                    iconShape = prefs.iconShape,
                    iconSize = prefs.iconSize,
                    showLabels = prefs.showAppLabels,
                    cornerRadiusDp = prefs.cardCornerRadiusDp,
                    surfaceOpacity = prefs.surfaceOpacity,
                    onLaunchApp = viewModel::launchApp,
                    onLongPressApp = viewModel::openAppContextMenu,
                    onSearchWeb = viewModel::searchWeb
                )
                Spacer(modifier = Modifier.height(8.dp))
                KovaSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    onClear = viewModel::clearSearch,
                    onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) },
                    onSubmitFirst = {
                        uiState.searchResults.firstOrNull()?.let(viewModel::launchApp)
                    },
                    cornerRadiusDp = prefs.cardCornerRadiusDp,
                    surfaceOpacity = prefs.surfaceOpacity
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Bottom Floating Home Dock: Quick Sort selector, Swipe/Tap All Apps pill, Customize button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quick Sort Menu Pill right on Home Screen
                Box {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = prefs.surfaceOpacity),
                        border = BorderStroke(1.dp, adaptiveTokens.cardBorderTint),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { sortMenuExpanded = true }
                            .testTag("home_sort_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = "Change app sort",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = prefs.sortOption.shortLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        AppSortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        color = if (prefs.sortOption == option) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                },
                                onClick = {
                                    viewModel.setSortOption(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Center Action: Drawer Mode Menu (One UI style) or Open App Drawer Pill
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (prefs.homeLayoutMode == HomeScreenLayoutMode.HOME_AND_DRAWER) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                            tonalElevation = 6.dp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.setDrawerOpen(true) }
                                .testTag("home_drawer_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = stringResource(R.string.all_apps),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${uiState.drawerApps.size} Apps",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }

                    // Quick Drawer / One UI Mode Switcher Pill
                    Box {
                        val modeIcon = when (prefs.drawerViewMode) {
                            DrawerViewMode.GRID -> Icons.Rounded.GridView
                            DrawerViewMode.PAGED_ONE_UI -> Icons.Rounded.ViewCarousel
                            DrawerViewMode.CATEGORIES -> Icons.Rounded.Category
                            DrawerViewMode.LIST -> Icons.AutoMirrored.Rounded.ViewList
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = prefs.surfaceOpacity),
                            border = BorderStroke(1.dp, adaptiveTokens.cardBorderTint),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { modeMenuExpanded = true }
                                .testTag("home_drawer_mode_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = "Change drawer mode",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (prefs.homeLayoutMode == HomeScreenLayoutMode.HOME_ONLY) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = prefs.drawerViewMode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = modeMenuExpanded,
                            onDismissRequest = { modeMenuExpanded = false }
                        ) {
                            DrawerViewMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Drawer: ${mode.label}",
                                            color = if (prefs.drawerViewMode == mode) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    onClick = {
                                        viewModel.setDrawerViewMode(mode)
                                        modeMenuExpanded = false
                                    }
                                )
                            }
                            HorizontalDivider()
                            HomeScreenLayoutMode.entries.forEach { layoutMode ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Layout: ${layoutMode.label}",
                                            color = if (prefs.homeLayoutMode == layoutMode) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    onClick = {
                                        viewModel.setHomeLayoutMode(layoutMode)
                                        modeMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Customize Studio Pill
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = prefs.surfaceOpacity),
                    border = BorderStroke(1.dp, adaptiveTokens.cardBorderTint),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { viewModel.setCustomizeSheetOpen(true) }
                        .testTag("home_customize_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.customize_home),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            // Floating Custom Mode Tip Banner on Home Screen
            AnimatedVisibility(visible = uiState.showCustomModeTip && !uiState.isEditingLayout) {
                Column(modifier = Modifier.padding(bottom = 10.dp)) {
                    CustomModeTipBanner(
                        onStartReorder = {
                            viewModel.dismissCustomModeTip()
                            if (prefs.homeLayoutMode == HomeScreenLayoutMode.HOME_ONLY) {
                                viewModel.setEditingLayout(true)
                            } else {
                                viewModel.setDrawerOpen(true)
                                viewModel.setEditingLayout(true)
                            }
                        },
                        onDismiss = viewModel::dismissCustomModeTip
                    )
                }
            }
        }

        // Slide-up App Drawer Overlay
        AnimatedVisibility(
            visible = uiState.isDrawerOpen,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 460f)
            ) + fadeOut()
        ) {
            AppDrawerSheet(
                sections = uiState.groupedDrawerApps,
                preferences = prefs,
                availableTags = uiState.availableTags,
                activeTagFilter = uiState.activeTagFilter,
                searchQuery = uiState.searchQuery,
                isEditingLayout = uiState.isEditingLayout,
                movingAppPackage = uiState.movingAppPackage,
                showCustomModeTip = uiState.showCustomModeTip,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onClearSearch = viewModel::clearSearch,
                onSelectSortOption = viewModel::setSortOption,
                onSelectViewMode = viewModel::setDrawerViewMode,
                onCycleGroupingMode = {
                    val entries = GroupingMode.entries
                    val next = entries[(prefs.groupingMode.ordinal + 1) % entries.size]
                    viewModel.setGroupingMode(next)
                },
                onSelectTagFilter = viewModel::selectTagFilter,
                onToggleEditLayout = viewModel::toggleEditLayoutMode,
                onDismissCustomModeTip = viewModel::dismissCustomModeTip,
                onEditTapApp = { app -> viewModel.onAppTapInEditMode(app.packageName) },
                onNudgeMovingApp = viewModel::nudgeMovingApp,
                onClearMovingSelection = viewModel::clearMovingSelection,
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppContextMenu,
                onSetCustomHorizontalSpacing = viewModel::setCustomHorizontalSpacing,
                onSetCustomVerticalSpacing = viewModel::setCustomVerticalSpacing,
                onAddOrMoveCustomWidget = viewModel::addOrMoveCustomPageWidget,
                onRemoveCustomWidget = viewModel::removeCustomPageWidget,
                customWidgetContent = { widgetId ->
                    HomeWidgetSection(
                        widgetId = widgetId,
                        preferences = prefs,
                        pinnedApps = uiState.pinnedApps,
                        mostUsedApps = uiState.mostUsedApps,
                        hasUsageAccess = uiState.hasUsageAccess,
                        availableTags = uiState.availableTags,
                        activeTagFilter = uiState.activeTagFilter,
                        telemetry = uiState.telemetry,
                        quickNotes = uiState.quickNotes,
                        onLaunchApp = viewModel::launchApp,
                        onLongPressApp = viewModel::openAppContextMenu,
                        onOpenDrawerWithTag = viewModel::selectTagFilter,
                        onOpenDrawer = { viewModel.setDrawerOpen(true) },
                        onOpenMostUsedDrawer = { viewModel.setSortOption(AppSortOption.MOST_USED) },
                        onRequestUsageAccess = viewModel::openUsageAccessSettings,
                        onAddQuickNote = viewModel::addQuickNote,
                        onToggleQuickNote = viewModel::toggleQuickNote,
                        onDeleteQuickNote = viewModel::deleteQuickNote,
                        onOpenSystemSettings = viewModel::openSystemSettings,
                        onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) }
                    )
                },
                onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) },
                onCloseDrawer = { viewModel.setDrawerOpen(false) }
            )
        }

        // Long-press App Context Menu
        uiState.selectedAppForMenu?.let { app ->
            AppContextDialog(
                app = app,
                onDismiss = viewModel::dismissAppContextMenu,
                onTogglePin = { viewModel.togglePinApp(app.packageName) },
                onToggleHide = { viewModel.toggleHideApp(app.packageName) },
                onSaveAlias = { alias -> viewModel.setAppAlias(app.packageName, alias) },
                onSaveTags = { tags -> viewModel.setAppTags(app.packageName, tags) },
                onMoveIcon = { viewModel.startMovingApp(app.packageName) },
                onOpenAppInfo = { viewModel.openAppInfo(app.packageName) },
                onUninstall = { viewModel.uninstallApp(app.packageName) }
            )
        }

        // Live Customize Home Studio Sheet
        if (uiState.isCustomizeSheetOpen) {
            CustomizeHomeSheet(
                preferences = prefs,
                hiddenAppsCount = uiState.hiddenCount,
                onDismiss = { viewModel.setCustomizeSheetOpen(false) },
                onSetSortOption = viewModel::setSortOption,
                onSetViewMode = viewModel::setDrawerViewMode,
                onSetHomeLayoutMode = viewModel::setHomeLayoutMode,
                onSetGroupingMode = viewModel::setGroupingMode,
                onSetGridColumns = viewModel::setGridColumns,
                onSetDrawerPageRows = viewModel::setDrawerPageRows,
                onSetCustomHorizontalSpacing = viewModel::setCustomHorizontalSpacing,
                onSetCustomVerticalSpacing = viewModel::setCustomVerticalSpacing,
                onToggleCustomPageWidget = { widgetId -> viewModel.toggleCustomPageWidget(widgetId, 0) },
                onSetFavoritesColumns = viewModel::setFavoritesColumns,
                onSetIconShape = viewModel::setIconShape,
                onSetIconSize = viewModel::setIconSize,
                onSetShowAppLabels = viewModel::setShowAppLabels,
                onSetShowPinnedLabels = viewModel::setShowPinnedLabels,
                onSetShowHiddenApps = viewModel::setShowHiddenApps,
                onSetSearchBarPosition = viewModel::setSearchBarPosition,
                onSetClockStyle = viewModel::setClockStyle,
                onSetClockAlignment = viewModel::setClockAlignment,
                onSetShowSeconds = viewModel::setShowClockSeconds,
                onSetUse24Hour = viewModel::setUse24HourClock,
                onSetCornerRadius = viewModel::setCardCornerRadius,
                onSetSurfaceOpacity = viewModel::setSurfaceOpacity,
                onToggleWidget = viewModel::toggleWidget,
                onMoveWidget = viewModel::moveWidget,
                onSetWallpaperPreset = viewModel::setWallpaperPreset,
                onSetCustomWallpaperUri = viewModel::setCustomWallpaperUri,
                onSetWallpaperDim = viewModel::setWallpaperDim,
                onSetAccentPalette = viewModel::setAccentPalette,
                onSetThemeMode = viewModel::setThemeMode,
                onSetDynamicColor = viewModel::setUseDynamicColor,
                onSetAdaptWallpaperColors = viewModel::setAdaptColorsToWallpaper,
                onSetThemedAppIcons = viewModel::setThemedAppIcons,
                onOpenDefaultHomeSettings = viewModel::openDefaultHomeSettings,
                onResetDefaults = viewModel::resetDefaults
            )
        }
    }
}
