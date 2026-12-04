package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.WallpaperPreset

@Composable
fun KovaLauncherTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPalette: AccentPalette = AccentPalette.NORDIC_FROST,
    dynamicColor: Boolean = false,
    adaptColorsToWallpaper: Boolean = true,
    themedAppIcons: Boolean = true,
    wallpaperPreset: WallpaperPreset = WallpaperPreset.NORDIC_DUSK,
    customWallpaperUri: String? = null,
    wallpaperDim: Float = 0.25f,
    cardCornerRadiusDp: Float = 22f,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    var extractedPalette by remember { mutableStateOf<WallpaperExtractedPalette?>(null) }

    LaunchedEffect(wallpaperPreset, customWallpaperUri, accentPalette, adaptColorsToWallpaper) {
        extractedPalette = WallpaperPaletteExtractor.extract(
            context = context,
            preset = wallpaperPreset,
            customWallpaperUri = customWallpaperUri,
            fallbackPalette = accentPalette
        )
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        adaptColorsToWallpaper && extractedPalette != null -> {
            WallpaperPaletteExtractor.buildWallpaperColorScheme(
                extracted = extractedPalette!!,
                isDark = isDark
            )
        }
        isDark -> when (accentPalette) {
            AccentPalette.NORDIC_FROST -> darkColorScheme(
                primary = FrostPrimaryDark,
                onPrimary = FrostOnPrimaryDark,
                primaryContainer = Color(0xFF0A494B),
                onPrimaryContainer = Color(0xFFA6F4F4),
                secondary = FrostSecondaryDark,
                secondaryContainer = Color(0xFF283A47),
                onSecondaryContainer = Color(0xFFD6E6F2),
                tertiary = FrostTertiaryDark,
                background = DarkBackground,
                surface = DarkSurface,
                surfaceVariant = DarkSurfaceVariant,
                onBackground = DarkOnSurface,
                onSurface = DarkOnSurface,
                onSurfaceVariant = DarkOnSurfaceVariant
            )
            AccentPalette.WARM_AMBER -> darkColorScheme(
                primary = AmberPrimaryDark,
                onPrimary = AmberOnPrimaryDark,
                primaryContainer = Color(0xFF633708),
                onPrimaryContainer = Color(0xFFFFDCC2),
                secondary = AmberSecondaryDark,
                secondaryContainer = Color(0xFF473728),
                onSecondaryContainer = Color(0xFFF7E2CE),
                tertiary = AmberTertiaryDark,
                background = DarkBackground,
                surface = DarkSurface,
                surfaceVariant = DarkSurfaceVariant,
                onBackground = DarkOnSurface,
                onSurface = DarkOnSurface,
                onSurfaceVariant = DarkOnSurfaceVariant
            )
            AccentPalette.SAGE_EMERALD -> darkColorScheme(
                primary = SagePrimaryDark,
                onPrimary = SageOnPrimaryDark,
                primaryContainer = Color(0xFF104F2E),
                onPrimaryContainer = Color(0xFFB7F3CD),
                secondary = SageSecondaryDark,
                secondaryContainer = Color(0xFF293B2E),
                onSecondaryContainer = Color(0xFFD5EBD9),
                tertiary = SageTertiaryDark,
                background = DarkBackground,
                surface = DarkSurface,
                surfaceVariant = DarkSurfaceVariant,
                onBackground = DarkOnSurface,
                onSurface = DarkOnSurface,
                onSurfaceVariant = DarkOnSurfaceVariant
            )
            AccentPalette.AMETHYST_DUSK -> darkColorScheme(
                primary = AmethystPrimaryDark,
                onPrimary = AmethystOnPrimaryDark,
                primaryContainer = Color(0xFF433086),
                onPrimaryContainer = Color(0xFFE7DEFF),
                secondary = AmethystSecondaryDark,
                secondaryContainer = Color(0xFF39344B),
                onSecondaryContainer = Color(0xFFE4DFFA),
                tertiary = AmethystTertiaryDark,
                background = DarkBackground,
                surface = DarkSurface,
                surfaceVariant = DarkSurfaceVariant,
                onBackground = DarkOnSurface,
                onSurface = DarkOnSurface,
                onSurfaceVariant = DarkOnSurfaceVariant
            )
            AccentPalette.MONOCHROME -> darkColorScheme(
                primary = MonoPrimaryDark,
                onPrimary = MonoOnPrimaryDark,
                primaryContainer = Color(0xFF2D333B),
                onPrimaryContainer = Color(0xFFF0F4F8),
                secondary = MonoSecondaryDark,
                secondaryContainer = Color(0xFF2A3038),
                onSecondaryContainer = Color(0xFFDDE3EA),
                tertiary = MonoTertiaryDark,
                background = DarkBackground,
                surface = DarkSurface,
                surfaceVariant = DarkSurfaceVariant,
                onBackground = DarkOnSurface,
                onSurface = DarkOnSurface,
                onSurfaceVariant = DarkOnSurfaceVariant
            )
        }
        else -> when (accentPalette) {
            AccentPalette.NORDIC_FROST -> lightColorScheme(
                primary = FrostPrimaryLight,
                onPrimary = FrostOnPrimaryLight,
                primaryContainer = Color(0xFFBAF0F2),
                onPrimaryContainer = Color(0xFF002021),
                secondary = FrostSecondaryLight,
                secondaryContainer = Color(0xFFD2E5EE),
                onSecondaryContainer = Color(0xFF162B35),
                tertiary = FrostTertiaryLight,
                background = LightBackground,
                surface = LightSurface,
                surfaceVariant = LightSurfaceVariant,
                onBackground = LightOnSurface,
                onSurface = LightOnSurface,
                onSurfaceVariant = LightOnSurfaceVariant
            )
            AccentPalette.WARM_AMBER -> lightColorScheme(
                primary = AmberPrimaryLight,
                onPrimary = AmberOnPrimaryLight,
                primaryContainer = Color(0xFFFFDCBE),
                onPrimaryContainer = Color(0xFF2E1500),
                secondary = AmberSecondaryLight,
                secondaryContainer = Color(0xFFF5DFCC),
                onSecondaryContainer = Color(0xFF2B1A0B),
                tertiary = AmberTertiaryLight,
                background = LightBackground,
                surface = LightSurface,
                surfaceVariant = LightSurfaceVariant,
                onBackground = LightOnSurface,
                onSurface = LightOnSurface,
                onSurfaceVariant = LightOnSurfaceVariant
            )
            AccentPalette.SAGE_EMERALD -> lightColorScheme(
                primary = SagePrimaryLight,
                onPrimary = SageOnPrimaryLight,
                primaryContainer = Color(0xFFBDF2D0),
                onPrimaryContainer = Color(0xFF002110),
                secondary = SageSecondaryLight,
                secondaryContainer = Color(0xFFD7E8DA),
                onSecondaryContainer = Color(0xFF142419),
                tertiary = SageTertiaryLight,
                background = LightBackground,
                surface = LightSurface,
                surfaceVariant = LightSurfaceVariant,
                onBackground = LightOnSurface,
                onSurface = LightOnSurface,
                onSurfaceVariant = LightOnSurfaceVariant
            )
            AccentPalette.AMETHYST_DUSK -> lightColorScheme(
                primary = AmethystPrimaryLight,
                onPrimary = AmethystOnPrimaryLight,
                primaryContainer = Color(0xFFE7DEFF),
                onPrimaryContainer = Color(0xFF1F0D5A),
                secondary = AmethystSecondaryLight,
                secondaryContainer = Color(0xFFE4DFFA),
                onSecondaryContainer = Color(0xFF1D192B),
                tertiary = AmethystTertiaryLight,
                background = LightBackground,
                surface = LightSurface,
                surfaceVariant = LightSurfaceVariant,
                onBackground = LightOnSurface,
                onSurface = LightOnSurface,
                onSurfaceVariant = LightOnSurfaceVariant
            )
            AccentPalette.MONOCHROME -> lightColorScheme(
                primary = MonoPrimaryLight,
                onPrimary = MonoOnPrimaryLight,
                primaryContainer = Color(0xFFDCE2E9),
                onPrimaryContainer = Color(0xFF101419),
                secondary = MonoSecondaryLight,
                secondaryContainer = Color(0xFFE1E6EC),
                onSecondaryContainer = Color(0xFF1C2229),
                tertiary = MonoTertiaryLight,
                background = LightBackground,
                surface = LightSurface,
                surfaceVariant = LightSurfaceVariant,
                onBackground = LightOnSurface,
                onSurface = LightOnSurface,
                onSurfaceVariant = LightOnSurfaceVariant
            )
        }
    }

    val adaptiveTokens = remember(
        extractedPalette,
        colorScheme,
        wallpaperDim,
        isDark,
        adaptColorsToWallpaper,
        dynamicColor,
        themedAppIcons
    ) {
        WallpaperPaletteExtractor.buildAdaptiveTokens(
            extracted = extractedPalette,
            colorScheme = colorScheme,
            dimAmount = wallpaperDim,
            isDark = isDark,
            adaptColorsToWallpaper = adaptColorsToWallpaper || dynamicColor,
            themedAppIcons = themedAppIcons
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape((cardCornerRadiusDp * 0.55f).dp),
        medium = RoundedCornerShape(cardCornerRadiusDp.dp),
        large = RoundedCornerShape((cardCornerRadiusDp * 1.25f).dp),
        extraLarge = RoundedCornerShape((cardCornerRadiusDp * 1.45f).dp)
    )

    CompositionLocalProvider(LocalWallpaperAdaptiveTokens provides adaptiveTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KovaTypography,
            shapes = shapes,
            content = content
        )
    }
}
