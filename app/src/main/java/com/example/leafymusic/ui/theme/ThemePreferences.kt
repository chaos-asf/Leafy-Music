package com.example.leafymusic.ui.theme

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore-backed persistence for theme preferences.
 *
 * Stores:
 * - [ThemeMode] (System / Light / Dark / AMOLED)
 * - [AccentColor] (Blue, Red, Violet, etc.)
 */

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "leafy_theme_prefs")

object ThemePreferences {

    private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
    private val ACCENT_COLOR_KEY = stringPreferencesKey("accent_color")

    /** Observe the saved theme mode. Defaults to [ThemeMode.System]. */
    fun themeModeFlow(context: Context): Flow<ThemeMode> =
        context.dataStore.data.map { prefs ->
            val name = prefs[THEME_MODE_KEY] ?: ThemeMode.System.name
            try {
                ThemeMode.valueOf(name)
            } catch (_: Exception) {
                ThemeMode.System
            }
        }

    /** Observe the saved accent color. Defaults to [AccentColor.Green]. */
    fun accentColorFlow(context: Context): Flow<AccentColor> =
        context.dataStore.data.map { prefs ->
            val name = prefs[ACCENT_COLOR_KEY] ?: AccentColor.Green.name
            try {
                AccentColor.valueOf(name)
            } catch (_: Exception) {
                AccentColor.Green
            }
        }

    /** Persist theme mode selection. */
    suspend fun saveThemeMode(context: Context, mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = mode.name
        }
    }

    /** Persist accent color selection. */
    suspend fun saveAccentColor(context: Context, accent: AccentColor) {
        context.dataStore.edit { prefs ->
            prefs[ACCENT_COLOR_KEY] = accent.name
        }
    }
}
