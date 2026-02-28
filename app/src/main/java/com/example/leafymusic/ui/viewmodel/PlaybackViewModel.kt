package com.example.leafymusic.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.leafymusic.LeafyApplication
import com.example.leafymusic.data.player.PlaybackState
import com.example.leafymusic.data.player.PlayerManager
import com.example.leafymusic.data.player.RepeatMode
import com.example.leafymusic.domain.model.Song
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Shared playback ViewModel — the single source of truth for playback UI state.
 *
 * Used by MiniPlayer, FullScreenPlayer, and SongItem indicators.
 * Observes [PlayerManager.playbackState] and provides position ticking for seekbar.
 */
class PlaybackViewModel(application: Application) : AndroidViewModel(application) {

    val playerManager: PlayerManager =
        (application as LeafyApplication).playerManager

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _currentSongIndex = MutableStateFlow(-1)
    val currentSongIndex: StateFlow<Int> = _currentSongIndex.asStateFlow()

    /** Shuffle mode state — observed by UI, toggled via [toggleShuffle]. */
    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    /** Repeat mode state — observed by UI, cycled via [cycleRepeatMode]. */
    private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    /** Shared expand/collapse state for MiniPlayer ↔ FullScreenPlayer transition. */
    private val _isFullPlayerVisible = MutableStateFlow(false)
    val isFullPlayerVisible: StateFlow<Boolean> = _isFullPlayerVisible.asStateFlow()

    /** The full song list currently being played. */
    private val _playlist = MutableStateFlow<List<Song>>(emptyList())

    private var positionTickerJob: Job? = null

    init {
        observePlaybackState()
    }

    private fun observePlaybackState() {
        viewModelScope.launch {
            playerManager.playbackState.collect { state ->
                when (state) {
                    is PlaybackState.Ready -> {
                        _isPlaying.value = state.isPlaying
                        _duration.value = state.duration.coerceAtLeast(0L)
                        _currentSongIndex.value = state.currentMediaItemIndex
                        _shuffleEnabled.value = state.shuffleEnabled
                        _repeatMode.value = state.repeatMode
                        updateCurrentSong(state.currentMediaItemIndex)
                        if (state.isPlaying) startPositionTicker() else stopPositionTicker()
                    }
                    is PlaybackState.Buffering -> {
                        _currentSongIndex.value = state.currentMediaItemIndex
                        updateCurrentSong(state.currentMediaItemIndex)
                    }
                    is PlaybackState.Ended -> {
                        _isPlaying.value = false
                        stopPositionTicker()
                    }
                    is PlaybackState.Idle -> {
                        _isPlaying.value = false
                        _currentSong.value = null
                        _currentSongIndex.value = -1
                        stopPositionTicker()
                    }
                    is PlaybackState.Error -> {
                        _isPlaying.value = false
                        stopPositionTicker()
                    }
                }
            }
        }
    }

    private fun updateCurrentSong(index: Int) {
        val list = _playlist.value
        if (index in list.indices) {
            _currentSong.value = list[index]
        }
    }

    /** Start position ticker (polls ExoPlayer every 250ms). */
    private fun startPositionTicker() {
        if (positionTickerJob?.isActive == true) return
        positionTickerJob = viewModelScope.launch {
            while (true) {
                val player = playerManager.exoPlayer
                if (player != null) {
                    _currentPosition.value = player.currentPosition.coerceAtLeast(0L)
                    _duration.value = player.duration.coerceAtLeast(0L)
                }
                delay(250)
            }
        }
    }

    private fun stopPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    /**
     * Play a song from a list at a given index.
     * Sets MediaItems with proper metadata for MediaSession notifications.
     */
    fun playSongFromList(songs: List<Song>, index: Int) {
        if (index !in songs.indices) return
        _playlist.value = songs

        val mediaItems = songs.map { song ->
            androidx.media3.common.MediaItem.Builder()
                .setUri(song.uri)
                .setMediaId(song.id.toString())
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.displayArtist)
                        .setAlbumTitle(song.album)
                        .setArtworkUri(song.albumArtUri)
                        .build()
                )
                .build()
        }

        playerManager.setPlaylist(mediaItems, startIndex = index)
        playerManager.play()
    }

    fun togglePlayPause() {
        if (_isPlaying.value) playerManager.pause() else playerManager.play()
    }

    fun next() = playerManager.next()
    fun previous() = playerManager.previous()

    fun seekTo(positionMs: Long) {
        playerManager.seekTo(positionMs)
        _currentPosition.value = positionMs
    }

    /** Toggle shuffle mode — delegates to PlayerManager. */
    fun toggleShuffle() = playerManager.toggleShuffle()

    /** Cycle repeat mode OFF → ALL → ONE → OFF — delegates to PlayerManager. */
    fun cycleRepeatMode() = playerManager.cycleRepeatMode()

    /** Show the full-screen player overlay. */
    fun showFullPlayer() { _isFullPlayerVisible.value = true }

    /** Hide the full-screen player overlay (collapse back to mini). */
    fun hideFullPlayer() { _isFullPlayerVisible.value = false }

    /** Current playing song ID for highlight comparison. */
    val currentPlayingSongId: Long?
        get() = _currentSong.value?.id
}

