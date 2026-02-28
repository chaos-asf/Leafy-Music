package com.example.leafymusic.domain.model

/**
 * Playlist domain model.
 *
 * @param id Unique ID (timestamp-based)
 * @param name User-given name
 * @param songIds Ordered list of MediaStore song IDs in this playlist
 * @param createdAt Epoch millis
 */
data class Playlist(
    val id: Long,
    val name: String,
    val songIds: List<Long> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
)
