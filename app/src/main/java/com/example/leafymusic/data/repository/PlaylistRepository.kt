package com.example.leafymusic.data.repository

import android.content.Context
import com.example.leafymusic.domain.model.Playlist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Local JSON-based playlist storage.
 *
 * Stores playlists as a JSON file in app internal storage.
 * No Room dependency needed — lightweight and sufficient for playlist management.
 */
class PlaylistRepository(private val context: Context) {

    private val file: File get() = File(context.filesDir, "playlists.json")

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    suspend fun loadPlaylists() = withContext(Dispatchers.IO) {
        if (!file.exists()) {
            _playlists.value = emptyList()
            return@withContext
        }
        try {
            val json = file.readText()
            val arr = JSONArray(json)
            val list = mutableListOf<Playlist>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val songIdsArr = obj.getJSONArray("songIds")
                val songIds = (0 until songIdsArr.length()).map { songIdsArr.getLong(it) }
                list.add(
                    Playlist(
                        id = obj.getLong("id"),
                        name = obj.getString("name"),
                        songIds = songIds,
                        createdAt = obj.optLong("createdAt", 0L),
                    )
                )
            }
            _playlists.value = list
        } catch (_: Exception) {
            _playlists.value = emptyList()
        }
    }

    suspend fun createPlaylist(name: String): Playlist = withContext(Dispatchers.IO) {
        val playlist = Playlist(
            id = System.currentTimeMillis(),
            name = name,
        )
        val current = _playlists.value.toMutableList()
        current.add(playlist)
        _playlists.value = current
        save(current)
        playlist
    }

    suspend fun deletePlaylist(id: Long) = withContext(Dispatchers.IO) {
        val current = _playlists.value.filter { it.id != id }
        _playlists.value = current
        save(current)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) = withContext(Dispatchers.IO) {
        val current = _playlists.value.map { playlist ->
            if (playlist.id == playlistId && songId !in playlist.songIds) {
                playlist.copy(songIds = playlist.songIds + songId)
            } else playlist
        }
        _playlists.value = current
        save(current)
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) = withContext(Dispatchers.IO) {
        val current = _playlists.value.map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(songIds = playlist.songIds - songId)
            } else playlist
        }
        _playlists.value = current
        save(current)
    }

    private fun save(playlists: List<Playlist>) {
        val arr = JSONArray()
        playlists.forEach { playlist ->
            val obj = JSONObject()
            obj.put("id", playlist.id)
            obj.put("name", playlist.name)
            obj.put("createdAt", playlist.createdAt)
            val songIds = JSONArray()
            playlist.songIds.forEach { songIds.put(it) }
            obj.put("songIds", songIds)
            arr.put(obj)
        }
        file.writeText(arr.toString())
    }
}
