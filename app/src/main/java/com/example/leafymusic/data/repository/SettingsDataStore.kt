package com.example.leafymusic.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "leafy_settings")

/**
 * Persistent settings backed by Jetpack DataStore.
 * Inspired by Gramophone's SharedPreferences pattern but using DataStore.
 */
class SettingsDataStore(private val context: Context) {

    companion object {
        // Playback
        val KEY_GAPLESS = booleanPreferencesKey("gapless_playback")
        val KEY_PAUSE_ON_UNPLUG = booleanPreferencesKey("pause_on_unplug")
        val KEY_RESUME_ON_BT = booleanPreferencesKey("resume_on_bluetooth")
        val KEY_SKIP_SILENCE = booleanPreferencesKey("skip_silence")
        // Interface
        val KEY_SHOW_ALBUM_ART = booleanPreferencesKey("show_album_art")
        // Filter
        val KEY_MIN_DURATION_SEC = intPreferencesKey("min_duration_sec")
    }

    val gaplessPlayback: Flow<Boolean> = context.dataStore.data.map { it[KEY_GAPLESS] ?: true }
    val pauseOnUnplug: Flow<Boolean> = context.dataStore.data.map { it[KEY_PAUSE_ON_UNPLUG] ?: true }
    val resumeOnBluetooth: Flow<Boolean> = context.dataStore.data.map { it[KEY_RESUME_ON_BT] ?: false }
    val skipSilence: Flow<Boolean> = context.dataStore.data.map { it[KEY_SKIP_SILENCE] ?: false }
    val showAlbumArt: Flow<Boolean> = context.dataStore.data.map { it[KEY_SHOW_ALBUM_ART] ?: true }
    val minDurationSec: Flow<Int> = context.dataStore.data.map { it[KEY_MIN_DURATION_SEC] ?: 30 }

    suspend fun setGapless(v: Boolean) = context.dataStore.edit { it[KEY_GAPLESS] = v }
    suspend fun setPauseOnUnplug(v: Boolean) = context.dataStore.edit { it[KEY_PAUSE_ON_UNPLUG] = v }
    suspend fun setResumeOnBt(v: Boolean) = context.dataStore.edit { it[KEY_RESUME_ON_BT] = v }
    suspend fun setSkipSilence(v: Boolean) = context.dataStore.edit { it[KEY_SKIP_SILENCE] = v }
    suspend fun setShowAlbumArt(v: Boolean) = context.dataStore.edit { it[KEY_SHOW_ALBUM_ART] = v }
    suspend fun setMinDurationSec(v: Int) = context.dataStore.edit { it[KEY_MIN_DURATION_SEC] = v }
}
