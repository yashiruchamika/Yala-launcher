package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.model.WallpaperPreset

@Composable
fun WallpaperBackdrop(
    preset: WallpaperPreset,
    customWallpaperUri: String?,
    dimAmount: Float,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val background = MaterialTheme.colorScheme.background

    Box(modifier = modifier.fillMaxSize()) {
        when (preset) {
            WallpaperPreset.NORDIC_DUSK -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_nordic_dusk),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.TOPO_DARK -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_topo_dark),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.BOTANICAL_SAGE -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_botanical_sage),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.AURORA_MESH -> {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(background)
                ) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                background,
                                primary.copy(alpha = 0.28f),
                                background
                            )
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.22f),
                            radius = size.width * 0.78f
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.22f),
                        radius = size.width * 0.78f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tertiary.copy(alpha = 0.35f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.68f),
                            radius = size.width * 0.82f
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.68f),
                        radius = size.width * 0.82f
                    )
                }
            }
            WallpaperPreset.CUSTOM_PHOTO -> {
                if (!customWallpaperUri.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(customWallpaperUri),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_nordic_dusk),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Subtle atmospheric dim scrim for guaranteed text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.8f)))
        )
    }
}
