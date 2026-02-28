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
 * Groups songs by album for the Albums tab.
 */
data class AlbumGroup(
    val albumName: String,
    val albumId: Long,
    val artist: String,
    val songs: List<Song>,
)

class AlbumsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application.applicationContext)

    private val _albums = MutableStateFlow<List<AlbumGroup>>(emptyList())
    val albums: StateFlow<List<AlbumGroup>> = _albums.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadAlbums() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getSongs()
                .catch { _isLoading.value = false }
                .collect { songs ->
                    _albums.value = songs
                        .groupBy { it.album }
                        .map { (album, songList) ->
                            AlbumGroup(
                                albumName = album,
                                albumId = songList.first().albumId,
                                artist = songList.first().displayArtist,
                                songs = songList,
                            )
                        }
                        .sortedBy { it.albumName.lowercase() }
                    _isLoading.value = false
                }
        }
    }
}
