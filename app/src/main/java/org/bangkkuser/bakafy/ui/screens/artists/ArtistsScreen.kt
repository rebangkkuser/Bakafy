package org.bangkkuser.bakafy.ui.screens.artists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.bangkkuser.bakafy.R
import org.bangkkuser.bakafy.ui.MusicViewModel
import org.bangkkuser.bakafy.ui.components.EmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistsScreen(
    viewModel: MusicViewModel,
    onArtistClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val artists by viewModel.artists.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        MediumFlexibleTopAppBar(
            title = { Text(stringResource(R.string.artists_title)) },
            subtitle = { Text(stringResource(R.string.artist_count, artists.size)) },
        )
        if (artists.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.empty_artists),
                message = stringResource(R.string.empty_library_message),
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(artists, key = { it.name }) { artist ->
                    ListItem(
                        modifier = Modifier.clickable { onArtistClick(artist.name) },
                        leadingContent = {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        },
                        headlineContent = { Text(artist.name) },
                        supportingContent = {
                            Text(
                                stringResource(R.string.album_count, artist.albumCount) +
                                    " · " +
                                    stringResource(R.string.song_count, artist.trackCount),
                            )
                        },
                    )
                }
            }
        }
    }
}
