package org.bangkkuser.bakafy.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tracks",
    indices = [
        Index("albumId"),
        Index("artist"),
    ],
)
data class TrackEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String?,
    val album: String?,
    val albumId: Long,
    val durationMs: Long,
    val trackNumber: Int,
    val year: Int,
    val contentUri: String,
    val albumArtUri: String?,
    val mimeType: String?,
    val dateAdded: Long,
)
