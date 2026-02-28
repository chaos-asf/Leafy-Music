package com.example.leafymusic.data.player

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Core playback engine wrapping Media3 ExoPlayer.
 *
 * Responsibilities:
 * - Manages ExoPlayer lifecycle (initialize / release)
 * - Emits reactive [PlaybackState] via [StateFlow]
 * - Handles audio focus automatically via ExoPlayer's built-in support
 * - Pauses on ACTION_AUDIO_BECOMING_NOISY (headphones unplugged)
 * - Configured for gapless playback
 *
 * Extensibility:
 * - [exoPlayer] is accessible for attaching Equalizer / Visualizer later
 */
class PlayerManager(private val context: Context) {

    // ── Reactive state ─────────────────────────────────────────────────

    private val _playbackState = MutableStateFlow<PlaybackState>(PlaybackState.Idle)

    /** Observable playback state for ViewModels / UI layers. */
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    // ── Player ─────────────────────────────────────────────────────────

    /**
     * The underlying ExoPlayer instance.
     * Publicly accessible so future modules (Equalizer, Visualizer) can bind
     * to its audio session ID.
     */
    var exoPlayer: ExoPlayer? = null
        private set

    // ── Becoming-noisy receiver ────────────────────────────────────────

    private var noisyReceiverRegistered = false

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                pause()
            }
        }
    }

    // ── Lifecycle ──────────────────────────────────────────────────────

    /**
     * Creates and configures the ExoPlayer instance.
     * Call once (e.g. in Service.onCreate).
     */
    @OptIn(UnstableApi::class)
    fun initialize() {
        if (exoPlayer != null) return // already initialized

        val player = ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                // Gapless-ready: keep default pause-between-items disabled
                pauseAtEndOfMediaItems = false
                // Skip-silence off by default (user preference later)
                skipSilenceEnabled = false
            }

        player.addListener(playerListener)
        exoPlayer = player

        registerNoisyReceiver()
    }

    /**
     * Tears down the player and releases all resources.
     * Call in Service.onDestroy.
     */
    fun release() {
        unregisterNoisyReceiver()
        exoPlayer?.run {
            removeListener(playerListener)
            release()
        }
        exoPlayer = null
        _playbackState.value = PlaybackState.Idle
    }

    // ── Playback controls ──────────────────────────────────────────────

    /**
     * Replaces the current playlist and prepares (but does not auto-play).
     *
     * @param mediaItems ordered list of tracks to play
     * @param startIndex index to begin playback from (default 0)
     * @param startPositionMs seek position within the start item (default 0)
     */
    fun setPlaylist(
        mediaItems: List<MediaItem>,
        startIndex: Int = 0,
        startPositionMs: Long = C.TIME_UNSET,
    ) {
        exoPlayer?.run {
            setMediaItems(mediaItems, startIndex, startPositionMs)
            prepare()
        }
    }

    /** Start or resume playback. */
    fun play() {
        exoPlayer?.play()
    }

    /** Pause playback. */
    fun pause() {
        exoPlayer?.pause()
    }

    /**
     * Seek to a position within the current media item.
     *
     * @param positionMs target position in milliseconds
     */
    fun seekTo(positionMs: Long) {
        exoPlayer?.seekTo(positionMs)
    }

    /** Skip to the next item in the playlist. */
    fun next() {
        exoPlayer?.run {
            if (hasNextMediaItem()) seekToNextMediaItem()
        }
    }

    /** Skip to the previous item in the playlist. */
    fun previous() {
        exoPlayer?.run {
            if (hasPreviousMediaItem()) seekToPreviousMediaItem()
        }
    }

    /** Toggle shuffle mode. */
    fun toggleShuffle() {
        exoPlayer?.run {
            shuffleModeEnabled = !shuffleModeEnabled
        }
    }

    /** Cycle through repeat modes: OFF → ALL → ONE → OFF. */
    fun cycleRepeatMode() {
        exoPlayer?.run {
            repeatMode = when (repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    // ── Player.Listener ────────────────────────────────────────────────

    private val playerListener = object : Player.Listener {

        override fun onPlaybackStateChanged(playbackState: Int) {
            updateState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updateState()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            updateState()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            updateState()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            updateState()
        }

        override fun onPlayerError(error: PlaybackException) {
            _playbackState.value = PlaybackState.Error(
                message = error.localizedMessage ?: "Unknown playback error",
                cause = error,
            )
        }
    }

    /**
     * Maps current ExoPlayer state to our [PlaybackState] sealed interface.
     */
    private fun updateState() {
        val player = exoPlayer ?: return

        _playbackState.value = when (player.playbackState) {
            Player.STATE_IDLE -> PlaybackState.Idle
            Player.STATE_BUFFERING -> PlaybackState.Buffering(
                currentMediaItemIndex = player.currentMediaItemIndex,
            )
            Player.STATE_READY -> PlaybackState.Ready(
                isPlaying = player.isPlaying,
                currentPosition = player.currentPosition,
                duration = player.duration,
                currentMediaItemIndex = player.currentMediaItemIndex,
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = player.repeatMode.toRepeatMode(),
            )
            Player.STATE_ENDED -> PlaybackState.Ended
            else -> PlaybackState.Idle
        }
    }

    // ── Noisy receiver management ──────────────────────────────────────

    private fun registerNoisyReceiver() {
        if (noisyReceiverRegistered) return
        val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(becomingNoisyReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(becomingNoisyReceiver, filter)
        }
        noisyReceiverRegistered = true
    }

    private fun unregisterNoisyReceiver() {
        if (!noisyReceiverRegistered) return
        try {
            context.unregisterReceiver(becomingNoisyReceiver)
        } catch (_: IllegalArgumentException) {
            // Receiver was not registered — safe to ignore
        }
        noisyReceiverRegistered = false
    }
}

// ── Extension helpers ──────────────────────────────────────────────────

/**
 * Converts ExoPlayer's int-based repeat mode to our [RepeatMode] enum.
 */
private fun Int.toRepeatMode(): RepeatMode = when (this) {
    Player.REPEAT_MODE_ONE -> RepeatMode.ONE
    Player.REPEAT_MODE_ALL -> RepeatMode.ALL
    else -> RepeatMode.OFF
}
