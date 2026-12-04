package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.example.R
import com.example.model.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Immutable
data class WallpaperExtractedPalette(
    val seedHue: Float,
    val seedSaturation: Float,
    val secondaryHue: Float,
    val tertiaryHue: Float,
    val averageLuminance: Float,
    val seedColor: Color,
    val accentColor: Color,
    val containerColor: Color,
    val fontTintColor: Color
) {
    val swatches: List<Color>
        get() = listOf(seedColor, accentColor, containerColor, fontTintColor)
}

@Immutable
data class WallpaperAdaptiveTokens(
    val clockPrimaryText: Color = Color.White,
    val clockSecondaryText: Color = Color.White.copy(alpha = 0.78f),
    val iconHighlightTint: Color = Color(0xFF7AE5E5),
    val iconShadowTint: Color = Color(0xFF102A2C),
    val cardBorderTint: Color = Color.White.copy(alpha = 0.16f),
    val themedAppIcons: Boolean = false,
    val adaptColorsToWallpaper: Boolean = false,
    val isDarkSurface: Boolean = true,
    val previewSwatches: List<Color> = emptyList()
)

val LocalWallpaperAdaptiveTokens = staticCompositionLocalOf { WallpaperAdaptiveTokens() }

object WallpaperPaletteExtractor {

    private val cache = ConcurrentHashMap<String, WallpaperExtractedPalette>()

    suspend fun extract(
        context: Context,
        preset: WallpaperPreset,
        customWallpaperUri: String?,
        fallbackPalette: AccentPalette
    ): WallpaperExtractedPalette = withContext(Dispatchers.Default) {
        val cacheKey = when (preset) {
            WallpaperPreset.AURORA_MESH -> "AURORA_${fallbackPalette.name}"
            WallpaperPreset.CUSTOM_PHOTO -> "URI_${customWallpaperUri.orEmpty()}"
            else -> preset.name
        }
        cache[cacheKey]?.let { return@withContext it }

        val extracted = when (preset) {
            WallpaperPreset.NORDIC_DUSK -> extractFromDrawable(context, R.drawable.img_wallpaper_nordic_dusk, fallbackPalette)
            WallpaperPreset.TOPO_DARK -> extractFromDrawable(context, R.drawable.img_wallpaper_topo_dark, fallbackPalette)
            WallpaperPreset.BOTANICAL_SAGE -> extractFromDrawable(context, R.drawable.img_wallpaper_botanical_sage, fallbackPalette)
            WallpaperPreset.CUSTOM_PHOTO -> {
                if (!customWallpaperUri.isNullOrBlank()) {
                    extractFromUri(context, customWallpaperUri, fallbackPalette)
                } else {
                    extractFromDrawable(context, R.drawable.img_wallpaper_nordic_dusk, fallbackPalette)
                }
            }
            WallpaperPreset.AURORA_MESH -> fromSeedColor(Color(fallbackPalette.previewHex), avgLuminance = 0.16f)
        }

        cache[cacheKey] = extracted
        extracted
    }

    private fun extractFromDrawable(
        context: Context,
        @DrawableRes resId: Int,
        fallback: AccentPalette
    ): WallpaperExtractedPalette {
        val bitmap = runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 72, 72)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        }.getOrNull()

        return if (bitmap != null) {
            try {
                analyzeBitmap(bitmap, fallback)
            } finally {
                bitmap.recycle()
            }
        } else {
            fromSeedColor(Color(fallback.previewHex), avgLuminance = 0.2f)
        }
    }

    private fun extractFromUri(
        context: Context,
        uriString: String,
        fallback: AccentPalette
    ): WallpaperExtractedPalette {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            ?: return fromSeedColor(Color(fallback.previewHex), avgLuminance = 0.25f)

        val bitmap = runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 72, 72)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        }.getOrNull()

        return if (bitmap != null) {
            try {
                analyzeBitmap(bitmap, fallback)
            } finally {
                bitmap.recycle()
            }
        } else {
            fromSeedColor(Color(fallback.previewHex), avgLuminance = 0.25f)
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqW: Int, reqH: Int): Int {
        var inSampleSize = 1
        if (height > reqH || width > reqW) {
            val halfH = height / 2
            val halfW = width / 2
            while ((halfH / inSampleSize) >= reqH && (halfW / inSampleSize) >= reqW) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun analyzeBitmap(bitmap: Bitmap, fallback: AccentPalette): WallpaperExtractedPalette {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val bucketCount = 24
        val bucketWeight = FloatArray(bucketCount)
        val bucketHueSum = FloatArray(bucketCount)
        val bucketSatSum = FloatArray(bucketCount)
        var lumSum = 0.0
        var totalSamples = 0
        val hsl = FloatArray(3)

        val step = max(1, (w * h) / 2500)
        var i = 0
        while (i < pixels.size) {
            val px = pixels[i]
            val alpha = (px ushr 24) and 0xFF
            if (alpha >= 128) {
                totalSamples++
                lumSum += ColorUtils.calculateLuminance(px)
                ColorUtils.colorToHSL(px, hsl)
                val hue = hsl[0]
                val sat = hsl[1]
                val light = hsl[2]

                // Favor vibrant mid-tones for Material You accent extraction
                if (light in 0.14f..0.90f && sat > 0.12f) {
                    val lightnessBoost = 1f - kotlin.math.abs(light - 0.52f)
                    val weight = sat * sat * (0.4f + lightnessBoost)
                    val bucket = ((hue / 360f) * bucketCount).toInt().coerceIn(0, bucketCount - 1)
                    bucketWeight[bucket] += weight
                    bucketHueSum[bucket] += hue * weight
                    bucketSatSum[bucket] += sat * weight
                }
            }
            i += step
        }

        val avgLuminance = if (totalSamples > 0) (lumSum / totalSamples).toFloat().coerceIn(0f, 1f) else 0.25f

        var bestBucket = -1
        var maxWeight = 0f
        for (b in 0 until bucketCount) {
            if (bucketWeight[b] > maxWeight) {
                maxWeight = bucketWeight[b]
                bestBucket = b
            }
        }

        if (bestBucket == -1 || maxWeight <= 0.01f) {
            return fromSeedColor(Color(fallback.previewHex), avgLuminance)
        }

        val dominantHue = (bucketHueSum[bestBucket] / maxWeight).mod(360f)
        val dominantSat = (bucketSatSum[bestBucket] / maxWeight).coerceIn(0.32f, 0.85f)

        // Pick a secondary vibrant hue if a distinct secondary peak exists
        var secondBucket = -1
        var secondWeight = 0f
        for (b in 0 until bucketCount) {
            val dist = min(kotlin.math.abs(b - bestBucket), bucketCount - kotlin.math.abs(b - bestBucket))
            if (dist >= 3 && bucketWeight[b] > secondWeight) {
                secondWeight = bucketWeight[b]
                secondBucket = b
            }
        }
        val tertiaryHue = if (secondBucket != -1 && secondWeight > maxWeight * 0.18f) {
            (bucketHueSum[secondBucket] / secondWeight).mod(360f)
        } else {
            (dominantHue + 52f).mod(360f)
        }

        val seed = hslColor(dominantHue, dominantSat, 0.56f)
        val accent = hslColor(dominantHue, dominantSat.coerceIn(0.45f, 0.85f), 0.74f)
        val container = hslColor(dominantHue, (dominantSat * 0.7f).coerceIn(0.25f, 0.65f), 0.30f)
        val fontTint = hslColor(dominantHue, (dominantSat * 0.35f).coerceIn(0.10f, 0.32f), 0.92f)

        return WallpaperExtractedPalette(
            seedHue = dominantHue,
            seedSaturation = dominantSat,
            secondaryHue = (dominantHue + 18f).mod(360f),
            tertiaryHue = tertiaryHue,
            averageLuminance = avgLuminance,
            seedColor = seed,
            accentColor = accent,
            containerColor = container,
            fontTintColor = fontTint
        )
    }

    private fun fromSeedColor(seed: Color, avgLuminance: Float): WallpaperExtractedPalette {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(seed.toArgb(), hsl)
        val hue = hsl[0]
        val sat = hsl[1].coerceIn(0.20f, 0.85f)
        val tertiaryHue = (hue + 48f).mod(360f)
        return WallpaperExtractedPalette(
            seedHue = hue,
            seedSaturation = sat,
            secondaryHue = (hue + 16f).mod(360f),
            tertiaryHue = tertiaryHue,
            averageLuminance = avgLuminance,
            seedColor = seed,
            accentColor = hslColor(hue, sat.coerceIn(0.42f, 0.85f), 0.76f),
            containerColor = hslColor(hue, (sat * 0.7f).coerceIn(0.22f, 0.65f), 0.28f),
            fontTintColor = hslColor(hue, (sat * 0.35f).coerceIn(0.08f, 0.30f), 0.92f)
        )
    }

    fun buildWallpaperColorScheme(
        extracted: WallpaperExtractedPalette,
        isDark: Boolean
    ): ColorScheme {
        val h = extracted.seedHue
        val s = extracted.seedSaturation.coerceIn(0.32f, 0.85f)
        val h2 = extracted.secondaryHue
        val h3 = extracted.tertiaryHue

        return if (isDark) {
            darkColorScheme(
                primary = hslColor(h, s.coerceIn(0.45f, 0.86f), 0.78f),
                onPrimary = hslColor(h, s.coerceIn(0.45f, 0.86f), 0.16f),
                primaryContainer = hslColor(h, (s * 0.78f).coerceIn(0.30f, 0.72f), 0.27f),
                onPrimaryContainer = hslColor(h, s.coerceIn(0.45f, 0.85f), 0.91f),
                secondary = hslColor(h2, (s * 0.45f).coerceIn(0.16f, 0.40f), 0.77f),
                onSecondary = hslColor(h2, (s * 0.45f).coerceIn(0.16f, 0.40f), 0.18f),
                secondaryContainer = hslColor(h2, (s * 0.38f).coerceIn(0.14f, 0.36f), 0.24f),
                onSecondaryContainer = hslColor(h2, (s * 0.42f).coerceIn(0.16f, 0.38f), 0.90f),
                tertiary = hslColor(h3, (s * 0.72f).coerceIn(0.35f, 0.76f), 0.78f),
                onTertiary = hslColor(h3, (s * 0.72f).coerceIn(0.35f, 0.76f), 0.18f),
                tertiaryContainer = hslColor(h3, (s * 0.60f).coerceIn(0.28f, 0.65f), 0.28f),
                onTertiaryContainer = hslColor(h3, (s * 0.68f).coerceIn(0.32f, 0.75f), 0.91f),
                background = hslColor(h, (s * 0.28f).coerceIn(0.08f, 0.22f), 0.07f),
                surface = hslColor(h, (s * 0.28f).coerceIn(0.08f, 0.24f), 0.11f),
                surfaceVariant = hslColor(h, (s * 0.32f).coerceIn(0.10f, 0.28f), 0.19f),
                onBackground = hslColor(h, (s * 0.25f).coerceIn(0.08f, 0.24f), 0.94f),
                onSurface = hslColor(h, (s * 0.25f).coerceIn(0.08f, 0.24f), 0.94f),
                onSurfaceVariant = hslColor(h, (s * 0.28f).coerceIn(0.10f, 0.28f), 0.76f),
                outline = hslColor(h, (s * 0.30f).coerceIn(0.12f, 0.30f), 0.56f)
            )
        } else {
            lightColorScheme(
                primary = hslColor(h, s.coerceIn(0.48f, 0.86f), 0.36f),
                onPrimary = Color.White,
                primaryContainer = hslColor(h, s.coerceIn(0.45f, 0.85f), 0.88f),
                onPrimaryContainer = hslColor(h, s.coerceIn(0.50f, 0.86f), 0.15f),
                secondary = hslColor(h2, (s * 0.42f).coerceIn(0.16f, 0.38f), 0.38f),
                onSecondary = Color.White,
                secondaryContainer = hslColor(h2, (s * 0.38f).coerceIn(0.15f, 0.34f), 0.87f),
                onSecondaryContainer = hslColor(h2, (s * 0.42f).coerceIn(0.16f, 0.38f), 0.18f),
                tertiary = hslColor(h3, (s * 0.68f).coerceIn(0.35f, 0.75f), 0.38f),
                onTertiary = Color.White,
                tertiaryContainer = hslColor(h3, (s * 0.58f).coerceIn(0.30f, 0.70f), 0.89f),
                onTertiaryContainer = hslColor(h3, (s * 0.65f).coerceIn(0.35f, 0.75f), 0.18f),
                background = hslColor(h, (s * 0.32f).coerceIn(0.10f, 0.26f), 0.96f),
                surface = hslColor(h, (s * 0.26f).coerceIn(0.08f, 0.22f), 0.98f),
                surfaceVariant = hslColor(h, (s * 0.32f).coerceIn(0.12f, 0.28f), 0.90f),
                onBackground = hslColor(h, (s * 0.34f).coerceIn(0.12f, 0.28f), 0.12f),
                onSurface = hslColor(h, (s * 0.34f).coerceIn(0.12f, 0.28f), 0.12f),
                onSurfaceVariant = hslColor(h, (s * 0.30f).coerceIn(0.10f, 0.26f), 0.34f),
                outline = hslColor(h, (s * 0.28f).coerceIn(0.10f, 0.26f), 0.48f)
            )
        }
    }

    fun buildAdaptiveTokens(
        extracted: WallpaperExtractedPalette?,
        colorScheme: ColorScheme,
        dimAmount: Float,
        isDark: Boolean,
        adaptColorsToWallpaper: Boolean,
        themedAppIcons: Boolean
    ): WallpaperAdaptiveTokens {
        val effectiveLuminance = (extracted?.averageLuminance ?: 0.2f) * (1f - dimAmount.coerceIn(0f, 0.85f))
        val lightWallpaperBackdrop = effectiveLuminance > 0.54f

        val clockPrimary = when {
            lightWallpaperBackdrop && adaptColorsToWallpaper ->
                hslColor(extracted?.seedHue ?: 210f, 0.30f, 0.14f)
            lightWallpaperBackdrop -> Color(0xFF141820)
            adaptColorsToWallpaper && extracted != null ->
                hslColor(extracted.seedHue, (extracted.seedSaturation * 0.35f).coerceIn(0.10f, 0.32f), 0.96f)
            else -> Color.White
        }

        val clockSecondary = clockPrimary.copy(alpha = 0.78f)

        val (shadowTint, highlightTint) = if (isDark) {
            colorScheme.primary to colorScheme.primaryContainer
        } else {
            colorScheme.primary to colorScheme.primaryContainer
        }

        val swatches = extracted?.swatches ?: listOf(
            colorScheme.primary,
            colorScheme.primaryContainer,
            colorScheme.tertiary,
            colorScheme.onSurface
        )

        return WallpaperAdaptiveTokens(
            clockPrimaryText = clockPrimary,
            clockSecondaryText = clockSecondary,
            iconHighlightTint = highlightTint,
            iconShadowTint = shadowTint,
            cardBorderTint = if (adaptColorsToWallpaper) {
                colorScheme.primary.copy(alpha = 0.24f)
            } else {
                Color.White.copy(alpha = 0.16f)
            },
            themedAppIcons = themedAppIcons,
            adaptColorsToWallpaper = adaptColorsToWallpaper,
            isDarkSurface = isDark,
            previewSwatches = swatches
        )
    }

    private fun hslColor(hue: Float, sat: Float, light: Float): Color {
        val argb = ColorUtils.HSLToColor(
            floatArrayOf(
                ((hue % 360f) + 360f) % 360f,
                sat.coerceIn(0f, 1f),
                light.coerceIn(0f, 1f)
            )
        )
        return Color(argb)
    }
}
