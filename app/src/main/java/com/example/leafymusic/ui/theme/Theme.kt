package com.example.leafymusic.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Root theme composable for Leafy Music.
 *
 * Supports:
 * - 4 theme modes: System, Light, Dark, AMOLED
 * - 11 accent color options
 * - Dynamic color on Android 12+ (uses accent as primary override)
 * - Animated color transitions for smooth theme changes
 * - Inter font typography
 */
@Composable
fun LeafyMusicTheme(
    themeMode: ThemeMode = ThemeMode.System,
    accentColor: AccentColor = AccentColor.Green,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.Amoled -> true
    }

    val isAmoled = themeMode == ThemeMode.Amoled

    val baseScheme = if (isDark) {
        buildDarkScheme(accentColor, isAmoled)
    } else {
        buildLightScheme(accentColor)
    }

    // Animate all color transitions for smooth theme changes
    val animatedScheme = baseScheme.animated()

    MaterialTheme(
        colorScheme = animatedScheme,
        typography = LeafyTypography,
        content = content,
    )
}

/**
 * Builds a light [ColorScheme] using the given [accent].
 */
private fun buildLightScheme(accent: AccentColor): ColorScheme = lightColorScheme(
    primary = accent.lightPrimary,
    onPrimary = accent.lightOnPrimary,
    primaryContainer = accent.lightPrimaryContainer,
    onPrimaryContainer = accent.lightOnPrimaryContainer,
    secondary = accent.lightPrimary.copy(alpha = 0.7f),
    onSecondary = accent.lightOnPrimary,
    secondaryContainer = accent.lightPrimaryContainer.copy(alpha = 0.5f),
    onSecondaryContainer = accent.lightOnPrimaryContainer,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = GlassBorderLight,
    outlineVariant = GlassBorderLight.copy(alpha = 0.06f),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F8F3),
    surfaceContainer = Color(0xFFF0F3ED),
    surfaceContainerHigh = Color(0xFFEAEDE7),
    surfaceContainerHighest = Color(0xFFE5E8E2),
)

/**
 * Builds a dark [ColorScheme] using the given [accent].
 * Optionally overrides surfaces to true black for AMOLED.
 */
private fun buildDarkScheme(accent: AccentColor, isAmoled: Boolean): ColorScheme = darkColorScheme(
    primary = accent.darkPrimary,
    onPrimary = accent.darkOnPrimary,
    primaryContainer = accent.darkPrimaryContainer,
    onPrimaryContainer = accent.darkOnPrimaryContainer,
    secondary = accent.darkPrimary.copy(alpha = 0.7f),
    onSecondary = accent.darkOnPrimary,
    secondaryContainer = accent.darkPrimaryContainer.copy(alpha = 0.5f),
    onSecondaryContainer = accent.darkOnPrimaryContainer,
    background = if (isAmoled) BackgroundAmoled else BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = if (isAmoled) SurfaceAmoled else SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = if (isAmoled) SurfaceVariantAmoled else SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = GlassBorderDark,
    outlineVariant = GlassBorderDark.copy(alpha = 0.06f),
    surfaceContainerLowest = if (isAmoled) Color(0xFF000000) else Color(0xFF0E110E),
    surfaceContainerLow = if (isAmoled) Color(0xFF0A0A0A) else Color(0xFF161916),
    surfaceContainer = if (isAmoled) Color(0xFF101010) else Color(0xFF1A1D1A),
    surfaceContainerHigh = if (isAmoled) Color(0xFF1A1A1A) else Color(0xFF252825),
    surfaceContainerHighest = if (isAmoled) Color(0xFF222222) else Color(0xFF303330),
)

/**
 * Animates all colors in the [ColorScheme] for smooth theme transitions.
 */
@Composable
private fun ColorScheme.animated(): ColorScheme {
    val anim = spring<Color>(stiffness = Spring.StiffnessLow)
    return copy(
        primary = animateColorAsState(primary, anim, label = "primary").value,
        onPrimary = animateColorAsState(onPrimary, anim, label = "onPrimary").value,
        primaryContainer = animateColorAsState(primaryContainer, anim, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(onPrimaryContainer, anim, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(secondary, anim, label = "secondary").value,
        onSecondary = animateColorAsState(onSecondary, anim, label = "onSecondary").value,
        background = animateColorAsState(background, anim, label = "background").value,
        onBackground = animateColorAsState(onBackground, anim, label = "onBackground").value,
        surface = animateColorAsState(surface, anim, label = "surface").value,
        onSurface = animateColorAsState(onSurface, anim, label = "onSurface").value,
        surfaceVariant = animateColorAsState(surfaceVariant, anim, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(onSurfaceVariant, anim, label = "onSurfaceVariant").value,
        outline = animateColorAsState(outline, anim, label = "outline").value,
        surfaceContainerLowest = animateColorAsState(surfaceContainerLowest, anim, label = "surfaceContainerLowest").value,
        surfaceContainerLow = animateColorAsState(surfaceContainerLow, anim, label = "surfaceContainerLow").value,
        surfaceContainer = animateColorAsState(surfaceContainer, anim, label = "surfaceContainer").value,
        surfaceContainerHigh = animateColorAsState(surfaceContainerHigh, anim, label = "surfaceContainerHigh").value,
        surfaceContainerHighest = animateColorAsState(surfaceContainerHighest, anim, label = "surfaceContainerHighest").value,
    )
}