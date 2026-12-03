package org.bangkkuser.bakafy.data.local

data class AlbumSummary(
    val albumId: Long,
    val name: String,
    val artist: String?,
    val trackCount: Int,
    val albumArtUri: String?,
)

data class ArtistSummary(
    val name: String,
    val trackCount: Int,
    val albumCount: Int,
)

data class PlaylistSummary(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val trackCount: Int,
)
