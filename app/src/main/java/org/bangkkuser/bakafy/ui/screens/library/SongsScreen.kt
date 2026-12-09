package org.bangkkuser.bakafy.ui.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.bangkkuser.bakafy.R
import org.bangkkuser.bakafy.data.repository.ScanState
import org.bangkkuser.bakafy.domain.isLossless
import org.bangkkuser.bakafy.ui.MusicViewModel
import org.bangkkuser.bakafy.ui.components.EmptyState
import org.bangkkuser.bakafy.ui.components.PlaylistPickerDialog
import org.bangkkuser.bakafy.ui.components.TrackRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongsScreen(
    viewModel: MusicViewModel,
    onOpenNowPlaying: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var pickerTrackId by remember { mutableStateOf<Long?>(null) }
    var losslessOnly by remember { mutableStateOf(false) }
    val losslessCount = remember(tracks) { tracks.count { it.isLossless } }
    val visibleTracks = remember(tracks, losslessOnly) {
        if (losslessOnly) tracks.filter { it.isLossless } else tracks
    }

    Column(modifier = modifier.fillMaxSize()) {
        MediumFlexibleTopAppBar(
            title = { Text(stringResource(R.string.songs_title)) },
            subtitle = { Text(stringResource(R.string.song_count, tracks.size)) },
            actions = {
                var menuExpanded by remember { mutableStateOf(false) }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.settings),
                    )
                }
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.more_options),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.help)) },
                        onClick = {
                            menuExpanded = false
                            onOpenHelp()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.about)) },
                        onClick = {
                            menuExpanded = false
                            onOpenAbout()
                        },
                    )
                }
                IconButton(onClick = viewModel::refreshLibrary) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.refresh_library),
                    )
                }
            },
        )
        val currentScanState = scanState
        if (currentScanState is ScanState.Scanning) {
            LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
        } else if (currentScanState is ScanState.Error) {
            Text(
                text = currentScanState.message ?: stringResource(R.string.scan_failed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        if (tracks.isNotEmpty() && losslessCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = !losslessOnly,
                    onClick = { losslessOnly = false },
                    label = { Text(stringResource(R.string.all_songs)) },
                )
                FilterChip(
                    selected = losslessOnly,
                    onClick = { losslessOnly = true },
                    label = { Text(stringResource(R.string.lossless)) },
                )
            }
        }
        when {
            tracks.isEmpty() -> {
                EmptyState(
                    title = stringResource(R.string.empty_library),
                    message = stringResource(R.string.empty_library_message),
                    loading = currentScanState is ScanState.Scanning,
                )
            }
            visibleTracks.isEmpty() -> {
                EmptyState(
                    title = stringResource(R.string.empty_lossless),
                    message = stringResource(R.string.empty_lossless_message),
                )
            }
            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    viewModel.playAll(visibleTracks)
                                    onOpenNowPlaying()
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.play_all))
                            }
                            FilledTonalButton(
                                onClick = {
                                    viewModel.shuffleAll(visibleTracks)
                                    onOpenNowPlaying()
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.shuffle_all))
                            }
                        }
                    }
                    itemsIndexed(visibleTracks, key = { _, track -> track.id }) { index, track ->
                        TrackRow(
                            track = track,
                            showLosslessBadge = settings.showLosslessBadges,
                            onClick = {
                                viewModel.playTrack(visibleTracks, index)
                                onOpenNowPlaying()
                            },
                            onAddToPlaylist = { pickerTrackId = track.id },
                        )
                    }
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
