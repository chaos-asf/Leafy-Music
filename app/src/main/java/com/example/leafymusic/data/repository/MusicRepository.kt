package com.example.leafymusic.data.repository

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.example.leafymusic.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Repository for scanning and providing audio files from the device.
 *
 * Queries [MediaStore.Audio.Media] for all music files and converts
 * them into [Song] domain models. Runs entirely on [Dispatchers.IO].
 *
 * Supported formats (handled by MediaStore — not filtered by extension):
 * mp3, m4a, flac, alac, wav, ogg, aac, wma, opus, and any other
 * format recognized by the device's media scanner.
 *
 * @param context Application context
 */
class MusicRepository(private val context: Context) {

    /**
     * Scans all audio from MediaStore and emits as a list.
     *
     * Filters:
     * - IS_MUSIC != 0 (exclude ringtones, notifications, etc.)
     * - SIZE > 0 (exclude empty files)
     * - DURATION > 1000 (exclude very short audio, likely notification sounds)
     */
    fun getSongs(): Flow<List<Song>> = flow {
        val songs = mutableListOf<Song>()

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.SIZE,
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND " +
                "${MediaStore.Audio.Media.SIZE} > 0 AND " +
                "${MediaStore.Audio.Media.DURATION} > 1000"

        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder,
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id,
                )

                songs.add(
                    Song(
                        id = id,
                        title = cursor.getString(titleColumn) ?: "Unknown",
                        artist = cursor.getString(artistColumn) ?: "<unknown>",
                        album = cursor.getString(albumColumn) ?: "Unknown Album",
                        duration = cursor.getLong(durationColumn),
                        uri = contentUri,
                        albumId = cursor.getLong(albumIdColumn),
                    )
                )
            }
        }

        emit(songs)
    }.flowOn(Dispatchers.IO)
}
