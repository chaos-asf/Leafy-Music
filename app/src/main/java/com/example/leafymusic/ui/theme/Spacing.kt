package com.example.leafymusic.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Centralized spacing constants for consistent layout across Leafy.
 *
 * Use these instead of ad-hoc dp values to ensure uniform
 * rhythm and breathing room throughout the app.
 */
object Spacing {
    /** Extra-small: 4dp — icon–text gaps, tight internal padding */
    val xs = 4.dp
    /** Small: 8dp — compact list items, inline spacing */
    val sm = 8.dp
    /** Medium: 12dp — between related elements */
    val md = 12.dp
    /** Default: 16dp — standard section padding */
    val default = 16.dp
    /** Large: 20dp — horizontal screen padding */
    val lg = 20.dp
    /** Extra-large: 24dp — section gaps */
    val xl = 24.dp
    /** 2x large: 32dp — major section separators */
    val xxl = 32.dp
    /** 3x large: 48dp — empty-state vertical spacing */
    val xxxl = 48.dp

    /** Standard horizontal screen padding */
    val screenHorizontal = 20.dp
    /** Standard vertical content padding */
    val screenVertical = 16.dp
    /** Card internal padding */
    val cardPadding = 16.dp
    /** Card corner radius */
    val cardRadius = 16.dp
    /** Small card corner radius */
    val cardRadiusSm = 12.dp
}
