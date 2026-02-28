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
 * Groups songs by artist for the Artists tab.
 */
data class ArtistGroup(
    val artistName: String,
    val songs: List<Song>,
    val albumCount: Int,
)

class ArtistsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application.applicationContext)

    private val _artists = MutableStateFlow<List<ArtistGroup>>(emptyList())
    val artists: StateFlow<List<ArtistGroup>> = _artists.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadArtists() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getSongs()
                .catch { _isLoading.value = false }
                .collect { songs ->
                    _artists.value = songs
                        .groupBy { it.displayArtist }
                        .map { (artist, songList) ->
                            ArtistGroup(
                                artistName = artist,
                                songs = songList,
                                albumCount = songList.map { it.album }.distinct().size,
                            )
                        }
                        .sortedBy { it.artistName.lowercase() }
                    _isLoading.value = false
                }
        }
    }
}
