package org.bangkkuser.bakafy.ui.screens.albums

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.bangkkuser.bakafy.R
import org.bangkkuser.bakafy.ui.MusicViewModel
import org.bangkkuser.bakafy.ui.components.AlbumArt
import org.bangkkuser.bakafy.ui.components.EmptyState
import org.bangkkuser.bakafy.ui.components.PlaylistPickerDialog
import org.bangkkuser.bakafy.ui.components.TrackRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(
    viewModel: MusicViewModel,
    albumId: Long,
    onBack: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tracksFlow = remember(albumId) { viewModel.albumTracks(albumId) }
    val tracks by tracksFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var pickerTrackId by remember { mutableStateOf<Long?>(null) }
    val album = tracks.firstOrNull()

    Column(modifier = modifier.fillMaxSize()) {
        MediumFlexibleTopAppBar(
            title = {
                Text(
                    text = album?.album ?: stringResource(R.string.albums_title),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            subtitle = { Text(stringResource(R.string.song_count, tracks.size)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                    )
                }
            },
        )

        if (tracks.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.empty_library),
                message = stringResource(R.string.empty_album_message),
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AlbumArt(
                            uri = album?.albumArtUri,
                            modifier = Modifier.size(200.dp),
                            cornerRadius = 24.dp,
                            iconSize = 56.dp,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = album?.album.orEmpty(),
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = album?.artist ?: stringResource(R.string.unknown_artist),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        FilledTonalButton(
                            onClick = {
                                viewModel.playAll(tracks)
                                onOpenNowPlaying()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.play_all))
                        }
                    }
                }
                itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                    TrackRow(
                        track = track,
                        showLosslessBadge = settings.showLosslessBadges,
                        onClick = {
                            viewModel.playTrack(tracks, index)
                            onOpenNowPlaying()
                        },
                        onAddToPlaylist = { pickerTrackId = track.id },
                    )
                }
            }
        }
    }

    val trackId = pickerTrackId
    if (trackId != null) {
        PlaylistPickerDialog(
            playlists = playlists,
            onDismiss = { pickerTrackId = null },
            onSelect = { playlistId ->
                viewModel.addToPlaylist(playlistId, trackId)
                pickerTrackId = null
            },
        )
    }
}
