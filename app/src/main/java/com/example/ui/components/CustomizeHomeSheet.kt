package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppSortOption
import com.example.model.ClockAlignment
import com.example.model.ClockStyle
import com.example.model.DrawerViewMode
import com.example.model.GroupingMode
import com.example.model.HomeScreenLayoutMode
import com.example.model.HomeWidgetId
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.LauncherPreferences
import com.example.model.SearchBarPosition
import com.example.model.WallpaperPreset
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.LocalWallpaperAdaptiveTokens
import com.example.ui.theme.ThemeMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizeHomeSheet(
    preferences: LauncherPreferences,
    hiddenAppsCount: Int,
    onDismiss: () -> Unit,
    onSetSortOption: (AppSortOption) -> Unit,
    onSetViewMode: (DrawerViewMode) -> Unit,
    onSetHomeLayoutMode: (HomeScreenLayoutMode) -> Unit,
    onSetGroupingMode: (GroupingMode) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetDrawerPageRows: (Int) -> Unit,
    onSetCustomHorizontalSpacing: (Float) -> Unit,
    onSetCustomVerticalSpacing: (Float) -> Unit,
    onToggleCustomPageWidget: (HomeWidgetId) -> Unit,
    onSetFavoritesColumns: (Int) -> Unit,
    onSetIconShape: (IconShapeStyle) -> Unit,
    onSetIconSize: (IconSizeOption) -> Unit,
    onSetShowAppLabels: (Boolean) -> Unit,
    onSetShowPinnedLabels: (Boolean) -> Unit,
    onSetShowHiddenApps: (Boolean) -> Unit,
    onSetSearchBarPosition: (SearchBarPosition) -> Unit,
    onSetClockStyle: (ClockStyle) -> Unit,
    onSetClockAlignment: (ClockAlignment) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onSetUse24Hour: (Boolean) -> Unit,
    onSetCornerRadius: (Float) -> Unit,
    onSetSurfaceOpacity: (Float) -> Unit,
    onToggleWidget: (HomeWidgetId) -> Unit,
    onMoveWidget: (HomeWidgetId, Int) -> Unit,
    onSetWallpaperPreset: (WallpaperPreset) -> Unit,
    onSetCustomWallpaperUri: (String?) -> Unit,
    onSetWallpaperDim: (Float) -> Unit,
    onSetAccentPalette: (AccentPalette) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetAdaptWallpaperColors: (Boolean) -> Unit,
    onSetThemedAppIcons: (Boolean) -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onResetDefaults: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val adaptiveTokens = LocalWallpaperAdaptiveTokens.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                onSetCustomWallpaperUri(uri.toString())
            }
        }
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        modifier = Modifier.testTag("customize_home_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.customize_home),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Changes preview live on your home screen",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Sort & Icons") },
                    modifier = Modifier.testTag("customize_tab_sort")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Layout & Cards") },
                    modifier = Modifier.testTag("customize_tab_layout")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Theme & Wall") },
                    modifier = Modifier.testTag("customize_tab_theme")
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            SectionTitle("App Sort Order")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppSortOption.entries.forEach { option ->
                                    FilterChip(
                                        selected = preferences.sortOption == option,
                                        onClick = { onSetSortOption(option) },
                                        label = { Text(option.label) },
                                        modifier = Modifier.testTag("sheet_sort_${option.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        item {
                            SectionTitle("Home Screen Mode (One UI Style)")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HomeScreenLayoutMode.entries.forEach { layoutMode ->
                                    FilterChip(
                                        selected = preferences.homeLayoutMode == layoutMode,
                                        onClick = { onSetHomeLayoutMode(layoutMode) },
                                        label = { Text(layoutMode.label) },
                                        modifier = Modifier.testTag("sheet_home_layout_${layoutMode.name.lowercase()}")
                                    )
                                }
                            }
                            Text(
                                text = preferences.homeLayoutMode.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        item {
                            SectionTitle("Drawer Change Mode & Grouping")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DrawerViewMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = preferences.drawerViewMode == mode,
                                        onClick = { onSetViewMode(mode) },
                                        label = { Text(mode.label) },
                                        modifier = Modifier.testTag("sheet_drawer_mode_${mode.name.lowercase()}")
                                    )
                                }
                                if (preferences.drawerViewMode == DrawerViewMode.GRID ||
                                    preferences.drawerViewMode == DrawerViewMode.LIST
                                ) {
                                    GroupingMode.entries.forEach { grouping ->
                                        FilterChip(
                                            selected = preferences.groupingMode == grouping,
                                            onClick = { onSetGroupingMode(grouping) },
                                            label = { Text("Group: ${grouping.label}") }
                                        )
                                    }
                                }
                            }
                            if (preferences.drawerViewMode == DrawerViewMode.PAGED_ONE_UI) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Tip: You can change icon position manually",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            } else if (preferences.drawerViewMode == DrawerViewMode.CATEGORIES) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Auto-categorizes and sorts apps by install category (Social, Games, Productivity…) instead of manual placement.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        item {
                            SliderSettingRow(
                                title = "App Grid Columns",
                                valueLabel = "${preferences.gridColumns} cols",
                                value = preferences.gridColumns.toFloat(),
                                valueRange = 3f..6f,
                                steps = 2,
                                onValueChange = { onSetGridColumns(it.roundToInt()) }
                            )
                            if (preferences.drawerViewMode == DrawerViewMode.PAGED_ONE_UI) {
                                Spacer(modifier = Modifier.height(8.dp))
                                SliderSettingRow(
                                    title = "Custom Page Rows",
                                    valueLabel = "${preferences.drawerPageRows} rows",
                                    value = preferences.drawerPageRows.toFloat(),
                                    valueRange = 3f..7f,
                                    steps = 3,
                                    onValueChange = { onSetDrawerPageRows(it.roundToInt()) }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SliderSettingRow(
                                    title = "App Horizontal Spacing",
                                    valueLabel = "${preferences.customHorizontalSpacingDp.roundToInt()} dp",
                                    value = preferences.customHorizontalSpacingDp,
                                    valueRange = 0f..24f,
                                    onValueChange = onSetCustomHorizontalSpacing
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SliderSettingRow(
                                    title = "App Vertical Spacing",
                                    valueLabel = "${preferences.customVerticalSpacingDp.roundToInt()} dp",
                                    value = preferences.customVerticalSpacingDp,
                                    valueRange = 2f..28f,
                                    onValueChange = onSetCustomVerticalSpacing
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                SectionTitle("Custom Mode Page Widgets")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HomeWidgetId.entries.forEach { widgetId ->
                                        val placed = preferences.customPageWidgets.firstOrNull { it.widgetId == widgetId }
                                        FilterChip(
                                            selected = placed != null,
                                            onClick = { onToggleCustomPageWidget(widgetId) },
                                            label = {
                                                Text(
                                                    if (placed != null) {
                                                        "${widgetId.label} (Pg ${placed.pageIndex + 1})"
                                                    } else {
                                                        "+ ${widgetId.label}"
                                                    }
                                                )
                                            },
                                            modifier = Modifier.testTag("sheet_custom_widget_${widgetId.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            SliderSettingRow(
                                title = "Pinned Home Columns",
                                valueLabel = "${preferences.favoritesColumns} cols",
                                value = preferences.favoritesColumns.toFloat(),
                                valueRange = 3f..6f,
                                steps = 2,
                                onValueChange = { onSetFavoritesColumns(it.roundToInt()) }
                            )
                        }

                        item {
                            SectionTitle("Icon Shape & Size")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconShapeStyle.entries.forEach { shape ->
                                    FilterChip(
                                        selected = preferences.iconShape == shape,
                                        onClick = { onSetIconShape(shape) },
                                        label = { Text(shape.label) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconSizeOption.entries.forEach { sizeOpt ->
                                    FilterChip(
                                        selected = preferences.iconSize == sizeOpt,
                                        onClick = { onSetIconSize(sizeOpt) },
                                        label = { Text(sizeOpt.label) }
                                    )
                                }
                            }
                        }

                        item {
                            SwitchSettingRow(
                                title = "Show App Labels in Drawer",
                                checked = preferences.showAppLabels,
                                onCheckedChange = onSetShowAppLabels
                            )
                            SwitchSettingRow(
                                title = "Show Pinned App Labels",
                                checked = preferences.showPinnedLabels,
                                onCheckedChange = onSetShowPinnedLabels
                            )
                            SwitchSettingRow(
                                title = "Show Hidden Apps ($hiddenAppsCount hidden)",
                                checked = preferences.showHiddenApps,
                                onCheckedChange = onSetShowHiddenApps
                            )
                        }
                    }

                    1 -> {
                        item {
                            SectionTitle("Search Bar Placement")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchBarPosition.entries.forEach { pos ->
                                    FilterChip(
                                        selected = preferences.searchBarPosition == pos,
                                        onClick = { onSetSearchBarPosition(pos) },
                                        label = { Text(pos.label) }
                                    )
                                }
                            }
                        }

                        item {
                            SectionTitle("Home Clock")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ClockStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = preferences.clockStyle == style,
                                        onClick = { onSetClockStyle(style) },
                                        label = { Text(style.label) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClockAlignment.entries.forEach { align ->
                                    FilterChip(
                                        selected = preferences.clockAlignment == align,
                                        onClick = { onSetClockAlignment(align) },
                                        label = { Text("Align: ${align.label}") }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            SwitchSettingRow(
                                title = "24-Hour Clock",
                                checked = preferences.use24HourClock,
                                onCheckedChange = onSetUse24Hour
                            )
                            SwitchSettingRow(
                                title = "Show Seconds",
                                checked = preferences.showClockSeconds,
                                onCheckedChange = onSetShowSeconds
                            )
                        }

                        item {
                            SliderSettingRow(
                                title = "Card Corner Radius",
                                valueLabel = "${preferences.cardCornerRadiusDp.roundToInt()} dp",
                                value = preferences.cardCornerRadiusDp,
                                valueRange = 6f..32f,
                                onValueChange = onSetCornerRadius
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SliderSettingRow(
                                title = "Frosted Card Opacity",
                                valueLabel = "${(preferences.surfaceOpacity * 100).roundToInt()}%",
                                value = preferences.surfaceOpacity,
                                valueRange = 0.25f..0.95f,
                                onValueChange = onSetSurfaceOpacity
                            )
                        }

                        item {
                            SectionTitle("Home Screen Widgets & Order")
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                preferences.widgetOrder.forEachIndexed { idx, widgetId ->
                                    val enabled = widgetId in preferences.enabledWidgets
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = widgetId.label,
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = widgetId.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = { onMoveWidget(widgetId, -1) },
                                                enabled = idx > 0
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowUpward,
                                                    contentDescription = "Move up",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onMoveWidget(widgetId, 1) },
                                                enabled = idx < preferences.widgetOrder.lastIndex
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDownward,
                                                    contentDescription = "Move down",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Switch(
                                                checked = enabled,
                                                onCheckedChange = { onToggleWidget(widgetId) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenDefaultHomeSettings,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Set Default")
                                }
                                Button(
                                    onClick = onResetDefaults,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset Layout")
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            SectionTitle("Wallpaper Backdrop")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WallpaperPreset.entries
                                    .filter { it != WallpaperPreset.CUSTOM_PHOTO }
                                    .forEach { preset ->
                                        FilterChip(
                                            selected = preferences.wallpaperPreset == preset,
                                            onClick = { onSetWallpaperPreset(preset) },
                                            label = { Text(preset.label) }
                                        )
                                    }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (preferences.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) {
                                        "Change Custom Wallpaper Photo"
                                    } else {
                                        "Choose Photo From Device"
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SliderSettingRow(
                                title = "Wallpaper Dim Scrim",
                                valueLabel = "${(preferences.wallpaperDim * 100).roundToInt()}%",
                                value = preferences.wallpaperDim,
                                valueRange = 0f..0.75f,
                                onValueChange = onSetWallpaperDim
                            )
                        }

                        item {
                            SectionTitle("Material You Wallpaper Palette")
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = androidx.compose.foundation.BorderStroke(
                                    0.75.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Extracted wallpaper colors adapt clock & UI fonts, accent pills, and app icons automatically.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val swatchLabels = listOf("Seed", "Accent", "Icon Base", "Font")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        adaptiveTokens.previewSwatches.take(4).forEachIndexed { idx, color ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(color)
                                                        .border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                                                            CircleShape
                                                        )
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = swatchLabels.getOrElse(idx) { "" },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    SwitchSettingRow(
                                        title = "Adapt Colors to Wallpaper (MUI)",
                                        checked = preferences.adaptColorsToWallpaper,
                                        onCheckedChange = onSetAdaptWallpaperColors
                                    )
                                    SwitchSettingRow(
                                        title = "Themed App Icons (MUI Palette)",
                                        checked = preferences.themedAppIcons,
                                        onCheckedChange = onSetThemedAppIcons
                                    )
                                }
                            }
                        }

                        item {
                            SectionTitle("Accent Palette")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AccentPalette.entries.forEach { palette ->
                                    val selected = preferences.accentPalette == palette &&
                                        !preferences.useDynamicColor &&
                                        !preferences.adaptColorsToWallpaper
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSetAccentPalette(palette) }
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(Color(palette.previewHex))
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.25f),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.Black,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = palette.displayName.split(" ").first(),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            SectionTitle("Appearance Mode")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = preferences.themeMode == mode,
                                        onClick = { onSetThemeMode(mode) },
                                        label = { Text(mode.displayName) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            SwitchSettingRow(
                                title = "System Wallpaper Dynamic Color (Android 12+)",
                                checked = preferences.useDynamicColor,
                                onCheckedChange = onSetDynamicColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun SliderSettingRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    steps: Int = 0
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps
        )
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
