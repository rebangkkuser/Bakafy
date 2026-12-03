package org.bangkkuser.bakafy.data.repository

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.bangkkuser.bakafy.data.local.AlbumSummary
import org.bangkkuser.bakafy.data.local.ArtistSummary
import org.bangkkuser.bakafy.data.local.BakafyDatabase
import org.bangkkuser.bakafy.data.local.PlaylistEntity
import org.bangkkuser.bakafy.data.local.PlaylistSummary
import org.bangkkuser.bakafy.data.local.PlaylistTrackEntity
import org.bangkkuser.bakafy.data.local.TrackEntity
import org.bangkkuser.bakafy.data.media.MediaStoreScanner

class MusicRepository(
    private val context: Context,
    private val database: BakafyDatabase,
) {
    private val trackDao = database.trackDao()
    private val playlistDao = database.playlistDao()
    private val scanMutex = Mutex()

    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    val tracks: Flow<List<TrackEntity>> = trackDao.observeTracks()
    val albums: Flow<List<AlbumSummary>> = trackDao.observeAlbums()
    val artists: Flow<List<ArtistSummary>> = trackDao.observeArtists()
    val trackCount: Flow<Int> = trackDao.observeTrackCount()
    val playlists: Flow<List<PlaylistSummary>> = playlistDao.observePlaylists()

    fun albumTracks(albumId: Long): Flow<List<TrackEntity>> =
        trackDao.observeAlbumTracks(albumId)

    fun artistTracks(artist: String): Flow<List<TrackEntity>> =
        trackDao.observeArtistTracks(artist)

    fun playlistTracks(playlistId: Long): Flow<List<TrackEntity>> =
        playlistDao.observePlaylistTracks(playlistId)

    suspend fun refreshLibrary() {
        scanMutex.withLock {
            if (_scanState.value is ScanState.Scanning) return
            _scanState.value = ScanState.Scanning
            _scanState.value = runCatching {
                val scanned = MediaStoreScanner(context).scan()
                database.withTransaction {
                    if (scanned.isEmpty()) {
                        trackDao.deleteAll()
                    } else {
                        val existingIds = trackDao.getAllIds()
                        trackDao.insertAll(scanned)
                        val scannedIds = scanned.map { it.id }.toHashSet()
                        existingIds
                            .filterNot(scannedIds::contains)
                            .chunked(DELETE_CHUNK_SIZE)
                            .forEach { trackDao.deleteByIds(it) }
                    }
                }
                ScanState.Success(scanned.size)
            }.getOrElse { error ->
                ScanState.Error(error.message)
            }
        }
    }

    suspend fun createPlaylist(name: String): Long {
        val sanitized = name.trim()
        require(sanitized.isNotEmpty()) { "Playlist name cannot be empty" }
        return playlistDao.insertPlaylist(
            PlaylistEntity(name = sanitized, createdAt = System.currentTimeMillis()),
        )
    }

    suspend fun deletePlaylist(playlistId: Long) {
        playlistDao.deletePlaylist(playlistId)
    }

    suspend fun addToPlaylist(playlistId: Long, trackId: Long) {
        val position = playlistDao.nextPosition(playlistId)
        playlistDao.insertPlaylistTrack(
            PlaylistTrackEntity(
                playlistId = playlistId,
                trackId = trackId,
                position = position,
            ),
        )
    }

    suspend fun removeFromPlaylist(playlistId: Long, trackId: Long) {
        playlistDao.removePlaylistTrack(playlistId, trackId)
    }

    private companion object {
        const val DELETE_CHUNK_SIZE = 500
    }
}
