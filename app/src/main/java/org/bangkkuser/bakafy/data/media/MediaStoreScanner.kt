package org.bangkkuser.bakafy.data.media

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bangkkuser.bakafy.R
import org.bangkkuser.bakafy.data.local.TrackEntity

class MediaStoreScanner(private val context: Context) {

    suspend fun scan(): List<TrackEntity> = withContext(Dispatchers.IO) {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATE_ADDED,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val unknownTitle = context.getString(R.string.unknown_title)
        val tracks = mutableListOf<TrackEntity>()

        val cursor = context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder,
        ) ?: error("MediaStore query returned null")

        cursor.use {
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val yearColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val rawTitle = cursor.getString(titleColumn)?.trim()
                val title = rawTitle?.takeIf { it.isNotEmpty() } ?: unknownTitle
                val artist = cursor.getString(artistColumn)?.normalized()
                val album = cursor.getString(albumColumn)?.normalized()

                tracks += TrackEntity(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    albumId = albumId,
                    durationMs = cursor.getLong(durationColumn),
                    trackNumber = cursor.getInt(trackColumn),
                    year = cursor.getInt(yearColumn),
                    contentUri = ContentUris.withAppendedId(collection, id).toString(),
                    albumArtUri = albumArtUri(albumId),
                    mimeType = cursor.getString(mimeColumn),
                    dateAdded = cursor.getLong(dateAddedColumn),
                )
            }
        }

        tracks.distinctBy { it.id }
    }

    private fun String.normalized(): String? =
        trim().takeUnless { it.isEmpty() || it == "<unknown>" }

    private fun albumArtUri(albumId: Long): String? =
        if (albumId <= 0L) {
            null
        } else {
            ContentUris.withAppendedId(ALBUM_ART_URI, albumId).toString()
        }

    private companion object {
        val ALBUM_ART_URI: Uri = Uri.parse("content://media/external/audio/albumart")
    }
}
