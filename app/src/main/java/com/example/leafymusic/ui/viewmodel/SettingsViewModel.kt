package com.example.leafymusic.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.leafymusic.data.repository.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for Settings screen — provides DataStore-backed state + setters.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val store = SettingsDataStore(application.applicationContext)

    val gapless = store.gaplessPlayback.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val pauseOnUnplug = store.pauseOnUnplug.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val resumeOnBt = store.resumeOnBluetooth.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val skipSilence = store.skipSilence.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val showAlbumArt = store.showAlbumArt.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val minDurationSec = store.minDurationSec.stateIn(viewModelScope, SharingStarted.Eagerly, 30)

    fun setGapless(v: Boolean) = viewModelScope.launch { store.setGapless(v) }
    fun setPauseOnUnplug(v: Boolean) = viewModelScope.launch { store.setPauseOnUnplug(v) }
    fun setResumeOnBt(v: Boolean) = viewModelScope.launch { store.setResumeOnBt(v) }
    fun setSkipSilence(v: Boolean) = viewModelScope.launch { store.setSkipSilence(v) }
    fun setShowAlbumArt(v: Boolean) = viewModelScope.launch { store.setShowAlbumArt(v) }
    fun setMinDurationSec(v: Int) = viewModelScope.launch { store.setMinDurationSec(v) }
}
