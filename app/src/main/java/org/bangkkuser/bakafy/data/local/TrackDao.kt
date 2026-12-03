package org.bangkkuser.bakafy.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

    @Query("SELECT * FROM tracks ORDER BY title COLLATE NOCASE ASC")
    fun observeTracks(): Flow<List<TrackEntity>>

    @Query(
        "SELECT * FROM tracks WHERE albumId = :albumId " +
            "ORDER BY trackNumber ASC, title COLLATE NOCASE ASC",
    )
    fun observeAlbumTracks(albumId: Long): Flow<List<TrackEntity>>

    @Query(
        "SELECT * FROM tracks WHERE artist = :artist " +
            "ORDER BY album COLLATE NOCASE ASC, trackNumber ASC, title COLLATE NOCASE ASC",
    )
    fun observeArtistTracks(artist: String): Flow<List<TrackEntity>>

    @Query(
        "SELECT albumId AS albumId, album AS name, MIN(artist) AS artist, " +
            "COUNT(*) AS trackCount, MIN(albumArtUri) AS albumArtUri " +
            "FROM tracks WHERE album IS NOT NULL AND album != '' " +
            "GROUP BY albumId, album ORDER BY album COLLATE NOCASE ASC",
    )
    fun observeAlbums(): Flow<List<AlbumSummary>>

    @Query(
        "SELECT artist AS name, COUNT(*) AS trackCount, COUNT(DISTINCT albumId) AS albumCount " +
            "FROM tracks WHERE artist IS NOT NULL AND artist != '' AND artist != '<unknown>' " +
            "GROUP BY artist ORDER BY artist COLLATE NOCASE ASC",
    )
    fun observeArtists(): Flow<List<ArtistSummary>>

    @Query("SELECT COUNT(*) FROM tracks")
    fun observeTrackCount(): Flow<Int>

    @Query("SELECT id FROM tracks")
    suspend fun getAllIds(): List<Long>

    @Upsert
    suspend fun insertAll(tracks: List<TrackEntity>)

    @Query("DELETE FROM tracks")
    suspend fun deleteAll()

    @Query("DELETE FROM tracks WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}
