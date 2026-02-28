package com.example.leafymusic.data.player

/**
 * Represents the complete playback state of the music player.
 * Exposed as StateFlow from [PlayerManager] for reactive consumers.
 */
sealed interface PlaybackState {

    /**
     * Player is idle — not initialized or playlist cleared.
     */
    data object Idle : PlaybackState

    /**
     * Player is buffering the current media item.
     */
    data class Buffering(
        val currentMediaItemIndex: Int = 0,
    ) : PlaybackState

    /**
     * Player is ready (may or may not be playing).
     */
    data class Ready(
        val isPlaying: Boolean,
        val currentPosition: Long,
        val duration: Long,
        val currentMediaItemIndex: Int,
        val shuffleEnabled: Boolean = false,
        val repeatMode: RepeatMode = RepeatMode.OFF,
    ) : PlaybackState

    /**
     * Playlist has ended (reached final item with repeat off).
     */
    data object Ended : PlaybackState

    /**
     * An error occurred during playback.
     */
    data class Error(
        val message: String,
        val cause: Throwable? = null,
    ) : PlaybackState
}

/**
 * Repeat modes for the player.
 * Maps directly to ExoPlayer's repeat modes for easy conversion.
 */
enum class RepeatMode {
    /** No repeat — stop at the end of the playlist. */
    OFF,

    /** Repeat the current track indefinitely. */
    ONE,

    /** Repeat the entire playlist. */
    ALL,
}
