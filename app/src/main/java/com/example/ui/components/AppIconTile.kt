package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppItem
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.ui.theme.LocalWallpaperAdaptiveTokens

@Composable
private fun rememberThemedIconFilter(): ColorFilter? {
    val adaptiveTokens = LocalWallpaperAdaptiveTokens.current
    if (!adaptiveTokens.themedAppIcons) return null
    val c0 = adaptiveTokens.iconShadowTint
    val c1 = adaptiveTokens.iconHighlightTint
    return remember(c0, c1) {
        val dr = c1.red - c0.red
        val dg = c1.green - c0.green
        val db = c1.blue - c0.blue
        val matrix = ColorMatrix(
            floatArrayOf(
                0.2126f * dr, 0.7152f * dr, 0.0722f * dr, 0f, c0.red * 255f,
                0.2126f * dg, 0.7152f * dg, 0.0722f * dg, 0f, c0.green * 255f,
                0.2126f * db, 0.7152f * db, 0.0722f * db, 0f, c0.blue * 255f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        ColorFilter.colorMatrix(matrix)
    }
}

fun iconShapeFor(style: IconShapeStyle): Shape = when (style) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(30)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.ROUNDED_SQUARE -> RoundedCornerShape(14.dp)
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 50,
        bottomStartPercent = 14
    )
    IconShapeStyle.PEBBLE -> RoundedCornerShape(
        topStartPercent = 44,
        topEndPercent = 20,
        bottomEndPercent = 44,
        bottomStartPercent = 20
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconGridItem(
    app: AppItem,
    iconShape: IconShapeStyle,
    iconSize: IconSizeOption,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEditMode: Boolean = false,
    isSelectedForMove: Boolean = false,
    labelColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val shape = iconShapeFor(iconShape)
    val sizeDp: Dp = iconSize.dpValue.dp
    val adaptiveTokens = LocalWallpaperAdaptiveTokens.current
    val themedFilter = rememberThemedIconFilter()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    isSelectedForMove -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    isEditMode -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f)
                    else -> Color.Transparent
                }
            )
            .border(
                width = if (isSelectedForMove) 1.5.dp else if (isEditMode) 0.75.dp else 0.dp,
                color = when {
                    isSelectedForMove -> MaterialTheme.colorScheme.primary
                    isEditMode -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(16.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .alpha(if (app.isHidden) 0.52f else 1f)
            .testTag("app_grid_item_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(sizeDp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        if (adaptiveTokens.themedAppIcons) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                    )
                    .border(
                        width = 0.75.dp,
                        color = if (adaptiveTokens.themedAppIcons) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.36f)
                        } else {
                            adaptiveTokens.cardBorderTint
                        },
                        shape = shape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.displayLabel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .clip(shape),
                        contentScale = ContentScale.Crop,
                        colorFilter = themedFilter
                    )
                }
            }

            if (isSelectedForMove) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenWith,
                        contentDescription = "Selected to move",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(3.dp)
                    )
                }
            }

            if (app.isHidden) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = "Hidden app",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(3.dp)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.displayLabel,
                style = MaterialTheme.typography.bodySmall,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconListItem(
    app: AppItem,
    iconShape: IconShapeStyle,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = iconShapeFor(iconShape)
    val adaptiveTokens = LocalWallpaperAdaptiveTokens.current
    val themedFilter = rememberThemedIconFilter()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .alpha(if (app.isHidden) 0.52f else 1f)
            .testTag("app_list_item_${app.packageName}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(
                    if (adaptiveTokens.themedAppIcons) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                )
                .border(
                    width = 0.75.dp,
                    color = if (adaptiveTokens.themedAppIcons) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.36f)
                    } else {
                        adaptiveTokens.cardBorderTint
                    },
                    shape = shape
                )
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.displayLabel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .clip(shape),
                    contentScale = ContentScale.Crop,
                    colorFilter = themedFilter
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (app.isPinned) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = app.category.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (app.launchCount > 0) {
                    Text(
                        text = "• ${app.launchCount}×",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (app.tags.isNotEmpty()) {
                    Text(
                        text = app.tags.joinToString(" ") { "#$it" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
