package com.example.leafymusic.domain.model

import android.net.Uri

/**
 * Domain model for a single audio track.
 *
 * Represents a song scanned from the device via MediaStore.
 * This is the single source of truth used across all layers
 * (repository → ViewModel → UI).
 *
 * @param id MediaStore row ID
 * @param title Track title
 * @param artist Artist name (may be "<unknown>" from MediaStore)
 * @param album Album name
 * @param duration Duration in milliseconds
 * @param uri Content URI for playback
 * @param albumId Album ID for artwork retrieval
 */
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val uri: Uri,
    val albumId: Long = 0L,
) {
    /** Human-readable duration as "m:ss" or "h:mm:ss". */
    val formattedDuration: String
        get() {
            val totalSeconds = duration / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            return if (hours > 0) {
                "%d:%02d:%02d".format(hours, minutes, seconds)
            } else {
                "%d:%02d".format(minutes, seconds)
            }
        }

    /** Cleaned artist name — replaces "<unknown>" with a friendlier string. */
    val displayArtist: String
        get() = if (artist == "<unknown>" || artist.isBlank()) "Unknown Artist" else artist

    /** Content URI for the album artwork. */
    val albumArtUri: Uri
        get() = Uri.parse("content://media/external/audio/albumart/$albumId")
}
