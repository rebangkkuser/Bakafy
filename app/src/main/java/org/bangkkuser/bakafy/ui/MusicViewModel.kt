package org.bangkkuser.bakafy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.bangkkuser.bakafy.data.local.AlbumSummary
import org.bangkkuser.bakafy.data.local.ArtistSummary
import org.bangkkuser.bakafy.data.local.PlaylistSummary
import org.bangkkuser.bakafy.data.local.TrackEntity
import org.bangkkuser.bakafy.data.preferences.AppPreferences
import org.bangkkuser.bakafy.data.preferences.AppSettings
import org.bangkkuser.bakafy.data.preferences.ThemeMode
import org.bangkkuser.bakafy.data.repository.MusicRepository
import org.bangkkuser.bakafy.data.repository.ScanState
import org.bangkkuser.bakafy.playback.PlaybackConnection
import org.bangkkuser.bakafy.playback.PlaybackState

class MusicViewModel(
    private val repository: MusicRepository,
    private val playback: PlaybackConnection,
    private val preferences: AppPreferences,
) : ViewModel() {

    val tracks: StateFlow<List<TrackEntity>> = repository.tracks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val albums: StateFlow<List<AlbumSummary>> = repository.albums.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val artists: StateFlow<List<ArtistSummary>> = repository.artists.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val playlists: StateFlow<List<PlaylistSummary>> = repository.playlists.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val scanState: StateFlow<ScanState> = repository.scanState

    val playbackState: StateFlow<PlaybackState> = playback.state

    val settings: StateFlow<AppSettings> = preferences.settings

    init {
        refreshLibrary()
    }

    fun refreshLibrary() {
        viewModelScope.launch { repository.refreshLibrary() }
    }

    fun albumTracks(albumId: Long) = repository.albumTracks(albumId)

    fun artistTracks(artist: String) = repository.artistTracks(artist)

    fun playlistTracks(playlistId: Long) = repository.playlistTracks(playlistId)

    fun playTrack(tracks: List<TrackEntity>, index: Int) {
        playback.playTracks(tracks, index)
    }

    fun playAll(tracks: List<TrackEntity>) {
        if (tracks.isNotEmpty()) {
            playback.playTracks(tracks, 0)
        }
    }

    fun shuffleAll(tracks: List<TrackEntity>) {
        if (tracks.isNotEmpty()) {
            playback.playTracks(tracks.shuffled(), 0)
        }
    }

    fun togglePlayPause() = playback.togglePlayPause()

    fun next() = playback.next()

    fun previous() = playback.previous()

    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)

    fun toggleShuffle() = playback.toggleShuffle()

    fun cycleRepeatMode() = playback.cycleRepeatMode()

    fun createPlaylist(name: String) {
        viewModelScope.launch { repository.createPlaylist(name) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun addToPlaylist(playlistId: Long, trackId: Long) {
        viewModelScope.launch { repository.addToPlaylist(playlistId, trackId) }
    }

    fun removeFromPlaylist(playlistId: Long, trackId: Long) {
        viewModelScope.launch { repository.removeFromPlaylist(playlistId, trackId) }
    }

    fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)

    fun setDynamicColor(enabled: Boolean) = preferences.setDynamicColor(enabled)

    fun setShowLosslessBadges(enabled: Boolean) = preferences.setShowLosslessBadges(enabled)
}
