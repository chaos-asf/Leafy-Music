package com.example.leafymusic.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.leafymusic.data.repository.MusicRepository
import com.example.leafymusic.domain.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel for the Songs screen — handles loading only.
 * Playback is delegated to [PlaybackViewModel].
 */
class SongsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application.applicationContext)

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repository.getSongs()
                .catch { e ->
                    _error.value = e.localizedMessage ?: "Failed to load songs"
                    _isLoading.value = false
                }
                .collect { songList ->
                    _songs.value = songList
                    _isLoading.value = false
                }
        }
    }
}
