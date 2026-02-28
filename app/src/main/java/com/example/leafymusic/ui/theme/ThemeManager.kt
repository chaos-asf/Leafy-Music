package com.example.leafymusic.ui.theme

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Central theme manager exposed as an AndroidViewModel.
 *
 * Responsibilities:
 * - Reads persisted theme preferences (DataStore) on startup
 * - Exposes [themeMode] and [accentColor] as [StateFlow] for reactive UI
 * - Provides mutation methods that persist + update in one call
 *
 * Consumed at the top of the composition tree (MainActivity) to drive
 * [LeafyMusicTheme]. All UI automatically recomposes on changes.
 */
class ThemeManager(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext

    /** Current theme mode (System / Light / Dark / AMOLED). */
    val themeMode: StateFlow<ThemeMode> =
        ThemePreferences.themeModeFlow(context)
            .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.System)

    /** Current accent color. */
    val accentColor: StateFlow<AccentColor> =
        ThemePreferences.accentColorFlow(context)
            .stateIn(viewModelScope, SharingStarted.Eagerly, AccentColor.Green)

    /** Update theme mode (persists immediately). */
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            ThemePreferences.saveThemeMode(context, mode)
        }
    }

    /** Update accent color (persists immediately). */
    fun setAccentColor(accent: AccentColor) {
        viewModelScope.launch {
            ThemePreferences.saveAccentColor(context, accent)
        }
    }
}
