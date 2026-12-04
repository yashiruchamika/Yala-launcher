package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.AppSortOption
import com.example.model.DrawerViewMode
import com.example.model.GroupingMode
import com.example.model.HomeWidgetId
import com.example.model.LauncherPreferences
import com.example.ui.AppSection
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AppDrawerSheet(
    sections: List<AppSection>,
    preferences: LauncherPreferences,
    availableTags: List<String>,
    activeTagFilter: String?,
    searchQuery: String,
    isEditingLayout: Boolean,
    movingAppPackage: String?,
    showCustomModeTip: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSelectSortOption: (AppSortOption) -> Unit,
    onSelectViewMode: (DrawerViewMode) -> Unit,
    onCycleGroupingMode: () -> Unit,
    onSelectTagFilter: (String?) -> Unit,
    onToggleEditLayout: () -> Unit,
    onDismissCustomModeTip: () -> Unit,
    onEditTapApp: (AppItem) -> Unit,
    onNudgeMovingApp: (Int) -> Unit,
    onClearMovingSelection: () -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onSetCustomHorizontalSpacing: (Float) -> Unit,
    onSetCustomVerticalSpacing: (Float) -> Unit,
    onAddOrMoveCustomWidget: (HomeWidgetId, Int) -> Unit,
    onRemoveCustomWidget: (HomeWidgetId) -> Unit,
    customWidgetContent: @Composable (HomeWidgetId) -> Unit,
    onOpenCustomize: () -> Unit,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalAppsCount = remember(sections) { sections.sumOf { it.apps.size } }
    val flatApps = remember(sections) { sections.flatMap { it.apps } }
    val movingApp = remember(flatApps, movingAppPackage) {
        movingAppPackage?.let { pkg -> flatApps.firstOrNull { it.packageName == pkg } }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // Top bar: Title + Edit Layout + Grouping + Customize + Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.all_apps),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "$totalAppsCount apps • ${preferences.drawerViewMode.label} • ${preferences.sortOption.shortLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (preferences.drawerViewMode == DrawerViewMode.GRID || preferences.drawerViewMode == DrawerViewMode.PAGED_ONE_UI) {
                    IconButton(
                        onClick = onToggleEditLayout,
                        modifier = Modifier.testTag("drawer_edit_layout_toggle")
                    ) {
                        Icon(
                            imageVector = if (isEditingLayout) Icons.Rounded.Check else Icons.Rounded.OpenWith,
                            contentDescription = if (isEditingLayout) "Done editing layout" else "Edit icon layout manually",
                            tint = if (isEditingLayout) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            }
                        )
                    }
                }

                if (preferences.drawerViewMode == DrawerViewMode.GRID || preferences.drawerViewMode == DrawerViewMode.LIST) {
                    IconButton(
                        onClick = onCycleGroupingMode,
                        modifier = Modifier.testTag("drawer_grouping_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewAgenda,
                            contentDescription = "Cycle section grouping",
                            tint = if (preferences.groupingMode != GroupingMode.NONE) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            }
                        )
                    }
                }

                IconButton(
                    onClick = onOpenCustomize,
                    modifier = Modifier.testTag("drawer_customize_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Customize drawer",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.testTag("close_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close app drawer",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Search input inside drawer
            KovaSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onClear = onClearSearch,
                onOpenCustomize = onOpenCustomize,
                onSubmitFirst = {
                    flatApps.firstOrNull()?.let(onLaunchApp)
                },
                cornerRadiusDp = preferences.cardCornerRadiusDp,
                surfaceOpacity = preferences.surfaceOpacity
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Drawer Mode Switcher (Vertical Grid | Custom | Categories | List)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    DrawerViewMode.entries.forEach { mode ->
                        val selected = preferences.drawerViewMode == mode
                        val icon = when (mode) {
                            DrawerViewMode.GRID -> Icons.Rounded.GridView
                            DrawerViewMode.PAGED_ONE_UI -> Icons.Rounded.ViewCarousel
                            DrawerViewMode.CATEGORIES -> Icons.Rounded.Category
                            DrawerViewMode.LIST -> Icons.AutoMirrored.Rounded.ViewList
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { onSelectViewMode(mode) }
                                .testTag("drawer_mode_${mode.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.label,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tip Banner when switching to Custom mode
            AnimatedVisibility(visible = showCustomModeTip && !isEditingLayout) {
                Column {
                    CustomModeTipBanner(
                        onStartReorder = {
                            onDismissCustomModeTip()
                            onToggleEditLayout()
                        },
                        onDismiss = onDismissCustomModeTip
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Manual Icon Layout Editor Bar
            AnimatedVisibility(
                visible = isEditingLayout &&
                    (preferences.drawerViewMode == DrawerViewMode.GRID ||
                        preferences.drawerViewMode == DrawerViewMode.PAGED_ONE_UI)
            ) {
                Column {
                    ManualLayoutEditorBar(
                        movingApp = movingApp,
                        pageSize = preferences.gridColumns * preferences.drawerPageRows,
                        showPageControls = preferences.drawerViewMode == DrawerViewMode.PAGED_ONE_UI,
                        onNudge = onNudgeMovingApp,
                        onClearSelection = onClearMovingSelection,
                        onDone = onToggleEditLayout
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Instant Sort Selector Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(AppSortOption.entries, key = { it.name }) { option ->
                    val selected = preferences.sortOption == option
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSortOption(option) },
                        label = {
                            Text(
                                text = option.shortLabel,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        } else null,
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("sort_chip_${option.name.lowercase()}")
                    )
                }
            }

            // Tag filters
            val tagItems = (availableTags.map { "#$it" to it } +
                AppCategory.entries.filter { it != AppCategory.OTHER }.map { it.displayName to it.displayName })
                .distinctBy { it.second }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (activeTagFilter != null) {
                    item {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSelectTagFilter(null) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Filter: $activeTagFilter ✕",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }

                items(tagItems, key = { it.second }) { (label, value) ->
                    val isSelected = activeTagFilter.equals(value, ignoreCase = true)
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        border = BorderStroke(
                            0.75.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onSelectTagFilter(value) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (flatApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_apps_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val adaptiveColumns = if (maxWidth > 620.dp) {
                        (preferences.gridColumns + 2).coerceAtMost(8)
                    } else {
                        preferences.gridColumns.coerceIn(3, 6)
                    }

                    if (preferences.drawerViewMode == DrawerViewMode.PAGED_ONE_UI) {
                        OneUiPagedAppGrid(
                            apps = flatApps,
                            columns = adaptiveColumns,
                            rowsPerPage = preferences.drawerPageRows.coerceIn(3, 7),
                            preferences = preferences,
                            isEditingLayout = isEditingLayout,
                            movingAppPackage = movingAppPackage,
                            onToggleEditLayout = onToggleEditLayout,
                            onSetHorizontalSpacing = onSetCustomHorizontalSpacing,
                            onSetVerticalSpacing = onSetCustomVerticalSpacing,
                            onAddOrMoveWidget = onAddOrMoveCustomWidget,
                            onRemoveWidget = onRemoveCustomWidget,
                            customWidgetContent = customWidgetContent,
                            onLaunchApp = { app ->
                                if (isEditingLayout) onEditTapApp(app) else onLaunchApp(app)
                            },
                            onLongPressApp = onLongPressApp,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (preferences.drawerViewMode == DrawerViewMode.CATEGORIES) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(sections, key = { "category_card_${it.title}" }) { section ->
                                CategoryFolderSectionCard(
                                    section = section,
                                    columns = adaptiveColumns,
                                    preferences = preferences,
                                    onLaunchApp = onLaunchApp,
                                    onLongPressApp = onLongPressApp
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sections.forEach { section ->
                                if (section.title.isNotEmpty()) {
                                    item(key = "header_${section.title}") {
                                        Text(
                                            text = section.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp)
                                        )
                                    }
                                }

                                if (preferences.drawerViewMode == DrawerViewMode.LIST) {
                                    items(section.apps, key = { "${section.title}_${it.componentKey}" }) { app ->
                                        AppIconListItem(
                                            app = app,
                                            iconShape = preferences.iconShape,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onLongPressApp(app) }
                                        )
                                    }
                                } else {
                                    val chunked = section.apps.chunked(adaptiveColumns)
                                    items(
                                        items = chunked,
                                        key = { row -> "${section.title}_${row.first().componentKey}" }
                                    ) { rowApps ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowApps.forEach { app ->
                                                AppIconGridItem(
                                                    app = app,
                                                    iconShape = preferences.iconShape,
                                                    iconSize = preferences.iconSize,
                                                    showLabel = preferences.showAppLabels,
                                                    isEditMode = isEditingLayout,
                                                    isSelectedForMove = app.packageName == movingAppPackage,
                                                    onClick = {
                                                        if (isEditingLayout) onEditTapApp(app) else onLaunchApp(app)
                                                    },
                                                    onLongClick = { onLongPressApp(app) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            repeat(adaptiveColumns - rowApps.size) {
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
}

@Composable
fun ManualLayoutEditorBar(
    movingApp: AppItem?,
    pageSize: Int,
    showPageControls: Boolean,
    onNudge: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("manual_layout_editor_bar"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        imageVector = Icons.Rounded.OpenWith,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (movingApp != null) {
                            "Moving ${movingApp.displayLabel} • Tap target icon"
                        } else {
                            "Edit Layout: Tap an icon to select & move"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDone)
                        .testTag("manual_layout_done_button")
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (movingApp != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NudgePillButton(
                        label = "←",
                        onClick = { onNudge(-1) },
                        modifier = Modifier.testTag("nudge_left_button")
                    )
                    NudgePillButton(
                        label = "→",
                        onClick = { onNudge(1) },
                        modifier = Modifier.testTag("nudge_right_button")
                    )
                    if (showPageControls && pageSize > 0) {
                        NudgePillButton(
                            label = "Pg -",
                            onClick = { onNudge(-pageSize) },
                            modifier = Modifier.testTag("nudge_prev_page_button")
                        )
                        NudgePillButton(
                            label = "Pg +",
                            onClick = { onNudge(pageSize) },
                            modifier = Modifier.testTag("nudge_next_page_button")
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    NudgePillButton(
                        label = "Deselect",
                        onClick = onClearSelection
                    )
                }
            }
        }
    }
}

@Composable
private fun NudgePillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f)),
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun CustomModeTipBanner(
    onStartReorder: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("custom_mode_tip_banner"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "You can change icon position manually",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onStartReorder)
                    .testTag("custom_tip_reorder_button")
            ) {
                Text(
                    text = "Reorder",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss tip",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun OneUiPagedAppGrid(
    apps: List<AppItem>,
    columns: Int,
    rowsPerPage: Int,
    preferences: LauncherPreferences,
    isEditingLayout: Boolean = false,
    movingAppPackage: String? = null,
    onToggleEditLayout: (() -> Unit)? = null,
    onSetHorizontalSpacing: ((Float) -> Unit)? = null,
    onSetVerticalSpacing: ((Float) -> Unit)? = null,
    onAddOrMoveWidget: ((HomeWidgetId, Int) -> Unit)? = null,
    onRemoveWidget: ((HomeWidgetId) -> Unit)? = null,
    customWidgetContent: (@Composable (HomeWidgetId) -> Unit)? = null,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val pageSize = (columns * rowsPerPage).coerceAtLeast(1)
    val pages = remember(apps, pageSize) {
        if (apps.isEmpty()) emptyList() else apps.chunked(pageSize)
    }
    val maxWidgetPage = remember(preferences.customPageWidgets) {
        preferences.customPageWidgets.maxOfOrNull { it.pageIndex } ?: 0
    }
    val pageCount = maxOf(pages.size, maxWidgetPage + 1, 1)
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val scope = rememberCoroutineScope()

    var showSpacingPanel by remember { mutableStateOf(false) }
    var showWidgetPicker by remember { mutableStateOf(false) }

    LaunchedEffect(pageCount) {
        if (pagerState.currentPage >= pageCount) {
            pagerState.scrollToPage((pageCount - 1).coerceAtLeast(0))
        }
    }

    val hSpacing = preferences.customHorizontalSpacingDp.coerceIn(0f, 24f).dp
    val vSpacing = preferences.customVerticalSpacingDp.coerceIn(2f, 28f).dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("one_ui_horizontal_pager")
        ) { pageIndex ->
            val pageApps = pages.getOrElse(pageIndex) { emptyList() }
            val rows = pageApps.chunked(columns)
            val pageWidgets = preferences.customPageWidgets.filter { it.pageIndex == pageIndex }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(vSpacing)
            ) {
                if (customWidgetContent != null && pageWidgets.isNotEmpty()) {
                    pageWidgets.forEach { placement ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isEditingLayout && onAddOrMoveWidget != null && onRemoveWidget != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${placement.widgetId.label} • Pg ${pageIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (pageIndex > 0) {
                                            NudgePillButton(
                                                label = "← Pg",
                                                onClick = { onAddOrMoveWidget(placement.widgetId, pageIndex - 1) }
                                            )
                                        }
                                        NudgePillButton(
                                            label = "Pg →",
                                            onClick = { onAddOrMoveWidget(placement.widgetId, pageIndex + 1) }
                                        )
                                        NudgePillButton(
                                            label = "Remove",
                                            onClick = { onRemoveWidget(placement.widgetId) }
                                        )
                                    }
                                }
                            }
                            customWidgetContent(placement.widgetId)
                        }
                    }
                }

                rows.forEach { rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(hSpacing)
                    ) {
                        rowApps.forEach { app ->
                            AppIconGridItem(
                                app = app,
                                iconShape = preferences.iconShape,
                                iconSize = preferences.iconSize,
                                showLabel = preferences.showAppLabels,
                                isEditMode = isEditingLayout,
                                isSelectedForMove = app.packageName == movingAppPackage,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongPressApp(app) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowApps.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = showSpacingPanel && onSetHorizontalSpacing != null && onSetVerticalSpacing != null) {
            CustomSpacingControlsCard(
                horizontalSpacingDp = preferences.customHorizontalSpacingDp,
                verticalSpacingDp = preferences.customVerticalSpacingDp,
                onHorizontalChange = { onSetHorizontalSpacing?.invoke(it) },
                onVerticalChange = { onSetVerticalSpacing?.invoke(it) },
                onReset = {
                    onSetHorizontalSpacing?.invoke(6f)
                    onSetVerticalSpacing?.invoke(10f)
                },
                onDismiss = { showSpacingPanel = false },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Page Indicator Dots + Reorder + Spacing + Add Widget Pills
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pageCount > 1) {
                item(key = "page_dots") {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .animateContentSize(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(pageCount) { idx ->
                                val active = idx == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .height(8.dp)
                                        .width(if (active) 20.dp else 8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                            }
                                        )
                                        .clickable {
                                            scope.launch { pagerState.animateScrollToPage(idx) }
                                        }
                                        .testTag("one_ui_page_dot_$idx")
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${pagerState.currentPage + 1}/$pageCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (onToggleEditLayout != null) {
                item(key = "reorder_pill") {
                    Surface(
                        shape = CircleShape,
                        color = if (isEditingLayout) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onToggleEditLayout)
                            .testTag("one_ui_edit_layout_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isEditingLayout) Icons.Rounded.Check else Icons.Rounded.OpenWith,
                                contentDescription = "Edit icon layout",
                                tint = if (isEditingLayout) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isEditingLayout) "Done" else "Reorder",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isEditingLayout) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (onSetHorizontalSpacing != null && onSetVerticalSpacing != null) {
                item(key = "spacing_pill") {
                    Surface(
                        shape = CircleShape,
                        color = if (showSpacingPanel) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showSpacingPanel = !showSpacingPanel }
                            .testTag("custom_spacing_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SpaceDashboard,
                                contentDescription = "Adjust app spacing",
                                tint = if (showSpacingPanel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Spacing",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (showSpacingPanel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (onAddOrMoveWidget != null && onRemoveWidget != null && customWidgetContent != null) {
                item(key = "add_widget_pill") {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showWidgetPicker = true }
                            .testTag("custom_add_widget_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = "Add widgets to custom page",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "+ Widget",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showWidgetPicker && onAddOrMoveWidget != null && onRemoveWidget != null) {
        CustomWidgetPickerDialog(
            currentPage = pagerState.currentPage,
            placements = preferences.customPageWidgets,
            onAddOrMoveToPage = { widgetId, targetPage ->
                onAddOrMoveWidget(widgetId, targetPage)
                scope.launch { pagerState.animateScrollToPage(targetPage) }
            },
            onRemove = onRemoveWidget,
            onDismiss = { showWidgetPicker = false }
        )
    }
}

@Composable
private fun CustomSpacingControlsCard(
    horizontalSpacingDp: Float,
    verticalSpacingDp: Float,
    onHorizontalChange: (Float) -> Unit,
    onVerticalChange: (Float) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("custom_spacing_controls_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "App Spacing (Custom Mode)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NudgePillButton(label = "Reset", onClick = onReset)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close spacing controls",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Horizontal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(68.dp)
                )
                Slider(
                    value = horizontalSpacingDp,
                    onValueChange = onHorizontalChange,
                    valueRange = 0f..24f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_h_spacing_slider")
                )
                Text(
                    text = "${horizontalSpacingDp.roundToInt()} dp",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(42.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vertical",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(68.dp)
                )
                Slider(
                    value = verticalSpacingDp,
                    onValueChange = onVerticalChange,
                    valueRange = 2f..28f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_v_spacing_slider")
                )
                Text(
                    text = "${verticalSpacingDp.roundToInt()} dp",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(42.dp)
                )
            }
        }
    }
}

@Composable
private fun CustomWidgetPickerDialog(
    currentPage: Int,
    placements: List<com.example.model.CustomWidgetPlacement>,
    onAddOrMoveToPage: (HomeWidgetId, Int) -> Unit,
    onRemove: (HomeWidgetId) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Custom Page ${currentPage + 1} Widgets",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Add or move modular widgets directly onto your Custom mode pages.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HomeWidgetId.entries.forEach { widgetId ->
                    val existing = placements.firstOrNull { it.widgetId == widgetId }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            0.75.dp,
                            if (existing != null) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            } else {
                                Color.White.copy(alpha = 0.12f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = widgetId.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (existing != null) {
                                        "Currently on Page ${existing.pageIndex + 1}"
                                    } else {
                                        widgetId.description
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (existing == null || existing.pageIndex != currentPage) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onAddOrMoveToPage(widgetId, currentPage) }
                                        .testTag("add_custom_widget_${widgetId.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add widget",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (existing == null) "Add" else "Move",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            } else {
                                IconButton(
                                    onClick = { onRemove(widgetId) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove widget",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
fun CategoryFolderSectionCard(
    section: AppSection,
    columns: Int,
    preferences: LauncherPreferences,
    onLaunchApp: (AppItem) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryTitle = section.title.ifBlank { AppCategory.OTHER.displayName }
    val safeColumns = columns.coerceIn(3, 8)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_folder_${categoryTitle.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(preferences.cardCornerRadiusDp.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = (preferences.surfaceOpacity * 0.72f).coerceIn(0.32f, 0.9f)),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    ) {
                        Icon(
                            imageVector = categoryIconFor(categoryTitle),
                            contentDescription = categoryTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(16.dp)
                        )
                    }
                    Text(
                        text = categoryTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${section.apps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            section.apps.chunked(safeColumns).forEach { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowApps.forEach { app ->
                        AppIconGridItem(
                            app = app,
                            iconShape = preferences.iconShape,
                            iconSize = preferences.iconSize,
                            showLabel = preferences.showAppLabels,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(safeColumns - rowApps.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun categoryIconFor(title: String): ImageVector {
    return when (title) {
        AppCategory.SOCIAL.displayName -> Icons.Rounded.Forum
        AppCategory.GAMES.displayName -> Icons.Rounded.SportsEsports
        AppCategory.PRODUCTIVITY.displayName -> Icons.Rounded.WorkOutline
        AppCategory.MEDIA.displayName -> Icons.Rounded.MusicNote
        AppCategory.TOOLS.displayName -> Icons.Rounded.Build
        AppCategory.NEWS_INFO.displayName -> Icons.Rounded.Newspaper
        else -> Icons.Rounded.Apps
    }
}
