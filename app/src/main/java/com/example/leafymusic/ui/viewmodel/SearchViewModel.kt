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
 * Search ViewModel — filters songs by title or artist.
 */
class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application.applicationContext)

    private val _allSongs = MutableStateFlow<List<Song>>(emptyList())
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow<List<Song>>(emptyList())
    val results: StateFlow<List<Song>> = _results.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getSongs()
                .catch { _isLoading.value = false }
                .collect { songs ->
                    _allSongs.value = songs
                    _isLoading.value = false
                    updateResults()
                }
        }
    }

    fun setQuery(newQuery: String) {
        _query.value = newQuery
        updateResults()
    }

    private fun updateResults() {
        val q = _query.value.trim().lowercase()
        _results.value = if (q.isEmpty()) {
            emptyList()
        } else {
            _allSongs.value.filter { song ->
                song.title.lowercase().contains(q) ||
                song.displayArtist.lowercase().contains(q)
            }
        }
    }
}
