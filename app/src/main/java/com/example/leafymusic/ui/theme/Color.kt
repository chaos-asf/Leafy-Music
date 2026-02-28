package com.example.leafymusic.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * All accent color options available in Leafy.
 * Each accent defines primary, primaryContainer, and onPrimaryContainer
 * for both light and dark schemes.
 */
enum class AccentColor(
    val displayName: String,
    val previewColor: Color,
    // Light scheme
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    // Dark scheme
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
) {
    Blue(
        displayName = "Blue",
        previewColor = Color(0xFF4285F4),
        lightPrimary = Color(0xFF4285F4),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFD6E3FF),
        lightOnPrimaryContainer = Color(0xFF001B3E),
        darkPrimary = Color(0xFFAAC7FF),
        darkOnPrimary = Color(0xFF002F65),
        darkPrimaryContainer = Color(0xFF17458F),
        darkOnPrimaryContainer = Color(0xFFD6E3FF),
    ),
    Red(
        displayName = "Red",
        previewColor = Color(0xFFEA4335),
        lightPrimary = Color(0xFFCF3525),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFDAD5),
        lightOnPrimaryContainer = Color(0xFF410002),
        darkPrimary = Color(0xFFFFB4A9),
        darkOnPrimary = Color(0xFF690005),
        darkPrimaryContainer = Color(0xFF930009),
        darkOnPrimaryContainer = Color(0xFFFFDAD5),
    ),
    Violet(
        displayName = "Violet",
        previewColor = Color(0xFF7C4DFF),
        lightPrimary = Color(0xFF6750A4),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFE9DDFF),
        lightOnPrimaryContainer = Color(0xFF22005D),
        darkPrimary = Color(0xFFCFBCFF),
        darkOnPrimary = Color(0xFF381E72),
        darkPrimaryContainer = Color(0xFF4F378A),
        darkOnPrimaryContainer = Color(0xFFE9DDFF),
    ),
    Cyan(
        displayName = "Cyan",
        previewColor = Color(0xFF00BCD4),
        lightPrimary = Color(0xFF006879),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFA8EDFF),
        lightOnPrimaryContainer = Color(0xFF001F27),
        darkPrimary = Color(0xFF54D7F2),
        darkOnPrimary = Color(0xFF003640),
        darkPrimaryContainer = Color(0xFF004E5C),
        darkOnPrimaryContainer = Color(0xFFA8EDFF),
    ),
    Pink(
        displayName = "Pink",
        previewColor = Color(0xFFE91E63),
        lightPrimary = Color(0xFFBC004B),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFD9E0),
        lightOnPrimaryContainer = Color(0xFF3F0015),
        darkPrimary = Color(0xFFFFB1C4),
        darkOnPrimary = Color(0xFF650027),
        darkPrimaryContainer = Color(0xFF8E0038),
        darkOnPrimaryContainer = Color(0xFFFFD9E0),
    ),
    Peach(
        displayName = "Peach",
        previewColor = Color(0xFFFF8A65),
        lightPrimary = Color(0xFF9C4400),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFDBCA),
        lightOnPrimaryContainer = Color(0xFF331200),
        darkPrimary = Color(0xFFFFB68E),
        darkOnPrimary = Color(0xFF542100),
        darkPrimaryContainer = Color(0xFF773200),
        darkOnPrimaryContainer = Color(0xFFFFDBCA),
    ),
    Yellow(
        displayName = "Yellow",
        previewColor = Color(0xFFFFC107),
        lightPrimary = Color(0xFF795900),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFDF9C),
        lightOnPrimaryContainer = Color(0xFF261A00),
        darkPrimary = Color(0xFFF2BF48),
        darkOnPrimary = Color(0xFF402D00),
        darkPrimaryContainer = Color(0xFF5C4300),
        darkOnPrimaryContainer = Color(0xFFFFDF9C),
    ),
    Purple(
        displayName = "Purple",
        previewColor = Color(0xFF9C27B0),
        lightPrimary = Color(0xFF8B3FA0),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF8D8FF),
        lightOnPrimaryContainer = Color(0xFF33004A),
        darkPrimary = Color(0xFFECB0FF),
        darkOnPrimary = Color(0xFF540073),
        darkPrimaryContainer = Color(0xFF712587),
        darkOnPrimaryContainer = Color(0xFFF8D8FF),
    ),
    Green(
        displayName = "Green",
        previewColor = Color(0xFF4CAF50),
        lightPrimary = Color(0xFF4CAF50),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFB8F5B0),
        lightOnPrimaryContainer = Color(0xFF002204),
        darkPrimary = Color(0xFF81C784),
        darkOnPrimary = Color(0xFF00390A),
        darkPrimaryContainer = Color(0xFF005313),
        darkOnPrimaryContainer = Color(0xFFB8F5B0),
    ),
    DarkGreen(
        displayName = "Dark Green",
        previewColor = Color(0xFF2E7D32),
        lightPrimary = Color(0xFF2E7D32),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFACF5A3),
        lightOnPrimaryContainer = Color(0xFF002204),
        darkPrimary = Color(0xFF66BB6A),
        darkOnPrimary = Color(0xFF003909),
        darkPrimaryContainer = Color(0xFF1B5E20),
        darkOnPrimaryContainer = Color(0xFFACF5A3),
    ),
    Orange(
        displayName = "Orange",
        previewColor = Color(0xFFFF9800),
        lightPrimary = Color(0xFFA05600),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFDCC5),
        lightOnPrimaryContainer = Color(0xFF351000),
        darkPrimary = Color(0xFFFFB877),
        darkOnPrimary = Color(0xFF562B00),
        darkPrimaryContainer = Color(0xFF7A4000),
        darkOnPrimaryContainer = Color(0xFFFFDCC5),
    ),
}

/**
 * Theme mode options.
 */
enum class ThemeMode(val displayName: String) {
    System("System Default"),
    Light("Light"),
    Dark("Dark"),
    Amoled("AMOLED Black"),
}

// ── Base surface colors ────────────────────────────────────────────

// Light
val SurfaceLight = Color(0xFFFBFDF8)
val SurfaceVariantLight = Color(0xFFF0F4ED)
val BackgroundLight = Color(0xFFFCFDFC)
val OnSurfaceLight = Color(0xFF1A1C1A)
val OnSurfaceVariantLight = Color(0xFF44483E)

// Dark
val SurfaceDark = Color(0xFF1A1C1A)
val SurfaceVariantDark = Color(0xFF2B2D2B)
val BackgroundDark = Color(0xFF111311)
val OnSurfaceDark = Color(0xFFE2E3DE)
val OnSurfaceVariantDark = Color(0xFFC4C8BB)

// AMOLED
val SurfaceAmoled = Color(0xFF000000)
val SurfaceVariantAmoled = Color(0xFF121212)
val BackgroundAmoled = Color(0xFF000000)

// Glass
val GlassWhiteLight = Color(0x26FFFFFF)
val GlassWhiteDark = Color(0x12FFFFFF)
val GlassBorderLight = Color(0x1A000000)
val GlassBorderDark = Color(0x1AFFFFFF)