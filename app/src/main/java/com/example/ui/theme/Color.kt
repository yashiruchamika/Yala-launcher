package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AccentPalette(val displayName: String, val previewHex: Long) {
    NORDIC_FROST("Nordic Frost", 0xFF64DFDF),
    WARM_AMBER("Warm Amber", 0xFFF4A261),
    SAGE_EMERALD("Sage Mist", 0xFF74C69D),
    AMETHYST_DUSK("Amethyst", 0xFFB8A1FF),
    MONOCHROME("Monochrome", 0xFFE2E8F0)
}

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

// Nordic Frost
val FrostPrimaryDark = Color(0xFF7AE5E5)
val FrostOnPrimaryDark = Color(0xFF003738)
val FrostSecondaryDark = Color(0xFF9EB5C7)
val FrostTertiaryDark = Color(0xFFFFB77C)

val FrostPrimaryLight = Color(0xFF00696B)
val FrostOnPrimaryLight = Color(0xFFFFFFFF)
val FrostSecondaryLight = Color(0xFF4A626D)
val FrostTertiaryLight = Color(0xFF8C4F19)

// Warm Amber
val AmberPrimaryDark = Color(0xFFFFB77C)
val AmberOnPrimaryDark = Color(0xFF4A2800)
val AmberSecondaryDark = Color(0xFFE0C1A3)
val AmberTertiaryDark = Color(0xFF8AD4C2)

val AmberPrimaryLight = Color(0xFF914D00)
val AmberOnPrimaryLight = Color(0xFFFFFFFF)
val AmberSecondaryLight = Color(0xFF735943)
val AmberTertiaryLight = Color(0xFF28685A)

// Sage Mist
val SagePrimaryDark = Color(0xFF8AD8A8)
val SageOnPrimaryDark = Color(0xFF00391D)
val SageSecondaryDark = Color(0xFFB5CCB9)
val SageTertiaryDark = Color(0xFFA8C8FF)

val SagePrimaryLight = Color(0xFF1E6B43)
val SageOnPrimaryLight = Color(0xFFFFFFFF)
val SageSecondaryLight = Color(0xFF4E6354)
val SageTertiaryLight = Color(0xFF33608E)

// Amethyst
val AmethystPrimaryDark = Color(0xFFCBBFFF)
val AmethystOnPrimaryDark = Color(0xFF2E1E6B)
val AmethystSecondaryDark = Color(0xFFC8C2DC)
val AmethystTertiaryDark = Color(0xFFF3B7CE)

val AmethystPrimaryLight = Color(0xFF5D46A8)
val AmethystOnPrimaryLight = Color(0xFFFFFFFF)
val AmethystSecondaryLight = Color(0xFF605B71)
val AmethystTertiaryLight = Color(0xFF7D5264)

// Monochrome
val MonoPrimaryDark = Color(0xFFE6EBF0)
val MonoOnPrimaryDark = Color(0xFF14181D)
val MonoSecondaryDark = Color(0xFFB4BDC7)
val MonoTertiaryDark = Color(0xFF8C97A4)

val MonoPrimaryLight = Color(0xFF1E242B)
val MonoOnPrimaryLight = Color(0xFFFFFFFF)
val MonoSecondaryLight = Color(0xFF535D68)
val MonoTertiaryLight = Color(0xFF6D7682)

// Surfaces
val DarkBackground = Color(0xFF0C0F14)
val DarkSurface = Color(0xFF141820)
val DarkSurfaceVariant = Color(0xFF222834)
val DarkOnSurface = Color(0xFFF1F4F9)
val DarkOnSurfaceVariant = Color(0xFFAAB4C4)

val LightBackground = Color(0xFFF5F7FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE5EAF2)
val LightOnSurface = Color(0xFF11161F)
val LightOnSurfaceVariant = Color(0xFF4C5667)
