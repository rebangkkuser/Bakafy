package org.bangkkuser.bakafy.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.bangkkuser.bakafy.R
import org.bangkkuser.bakafy.ui.components.MiniPlayer
import org.bangkkuser.bakafy.ui.navigation.Routes
import org.bangkkuser.bakafy.ui.screens.about.AboutScreen
import org.bangkkuser.bakafy.ui.screens.albums.AlbumDetailScreen
import org.bangkkuser.bakafy.ui.screens.albums.AlbumsScreen
import org.bangkkuser.bakafy.ui.screens.artists.ArtistDetailScreen
import org.bangkkuser.bakafy.ui.screens.artists.ArtistsScreen
import org.bangkkuser.bakafy.ui.screens.help.HelpScreen
import org.bangkkuser.bakafy.ui.screens.library.SongsScreen
import org.bangkkuser.bakafy.ui.screens.permission.PermissionScreen
import org.bangkkuser.bakafy.ui.screens.player.NowPlayingScreen
import org.bangkkuser.bakafy.ui.screens.playlists.PlaylistDetailScreen
import org.bangkkuser.bakafy.ui.screens.playlists.PlaylistsScreen
import org.bangkkuser.bakafy.ui.screens.settings.SettingsScreen
import org.bangkkuser.bakafy.ui.util.bakafyViewModel
import org.bangkkuser.bakafy.ui.util.rememberAudioPermissionController

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(Routes.SONGS, R.string.nav_songs, Icons.Rounded.LibraryMusic),
    TopLevelDestination(Routes.ALBUMS, R.string.nav_albums, Icons.Rounded.Album),
    TopLevelDestination(Routes.ARTISTS, R.string.nav_artists, Icons.Rounded.Person),
    TopLevelDestination(Routes.PLAYLISTS, R.string.nav_playlists, Icons.Rounded.PlaylistPlay),
)

@Composable
fun BakafyApp() {
    val permission = rememberAudioPermissionController()
    if (permission.granted.value) {
        BakafyContent()
    } else {
        PermissionScreen(
            canRequest = permission.canRequest.value,
            onRequest = permission.request,
            onOpenSettings = permission.openSettings,
        )
    }
}

@Composable
private fun BakafyContent() {
    val navController = rememberNavController()
    val viewModel = bakafyViewModel { container ->
        MusicViewModel(
            container.musicRepository,
            container.playbackConnection,
            container.preferences,
        )
    }
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != Routes.NOW_PLAYING &&
        currentRoute != Routes.ABOUT &&
        currentRoute != Routes.HELP &&
        currentRoute != Routes.SETTINGS

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                Column {
                    MiniPlayer(
                        state = playback,
                        onExpand = {
                            navController.navigate(Routes.NOW_PLAYING) {
                                launchSingleTop = true
                            }
                        },
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onNext = viewModel::next,
                    )
                    ShortNavigationBar {
                        topLevelDestinations.forEach { destination ->
                            ShortNavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(
                                            navController.graph
                                                .findStartDestination()
                                                .id,
                                        ) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(destination.labelRes)) },
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SONGS,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.SONGS) {
                SongsScreen(
                    viewModel = viewModel,
                    onOpenNowPlaying = { navController.navigate(Routes.NOW_PLAYING) },
                    onOpenHelp = { navController.navigate(Routes.HELP) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                )
            }
            composable(Routes.HELP) {
                HelpScreen(
                    onBack = { navController.popBackStack() },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenHelp = { navController.navigate(Routes.HELP) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                )
            }
            composable(Routes.ABOUT) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ALBUMS) {
                AlbumsScreen(
                    viewModel = viewModel,
                    onAlbumClick = { albumId ->
                        navController.navigate(Routes.albumDetail(albumId))
                    },
                )
            }
            composable(Routes.ARTISTS) {
                ArtistsScreen(
                    viewModel = viewModel,
                    onArtistClick = { artist ->
                        navController.navigate(Routes.artistDetail(artist))
                    },
                )
            }
            composable(Routes.PLAYLISTS) {
                PlaylistsScreen(
                    viewModel = viewModel,
                    onPlaylistClick = { playlistId ->
                        navController.navigate(Routes.playlistDetail(playlistId))
                    },
                )
            }
            composable(
                route = Routes.ALBUM_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_ALBUM_ID) { type = NavType.LongType },
                ),
            ) { entry ->
                val albumId = entry.arguments?.getLong(Routes.ARG_ALBUM_ID) ?: return@composable
                AlbumDetailScreen(
                    viewModel = viewModel,
                    albumId = albumId,
                    onBack = { navController.popBackStack() },
                    onOpenNowPlaying = { navController.navigate(Routes.NOW_PLAYING) },
                )
            }
            composable(
                route = Routes.ARTIST_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_ARTIST) { type = NavType.StringType },
                ),
            ) { entry ->
                val artist = entry.arguments?.getString(Routes.ARG_ARTIST).orEmpty()
                ArtistDetailScreen(
                    viewModel = viewModel,
                    artistName = artist,
                    onBack = { navController.popBackStack() },
                    onOpenNowPlaying = { navController.navigate(Routes.NOW_PLAYING) },
                )
            }
            composable(
                route = Routes.PLAYLIST_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_PLAYLIST_ID) { type = NavType.LongType },
                ),
            ) { entry ->
                val playlistId = entry.arguments?.getLong(Routes.ARG_PLAYLIST_ID)
                    ?: return@composable
                PlaylistDetailScreen(
                    viewModel = viewModel,
                    playlistId = playlistId,
                    onBack = { navController.popBackStack() },
                    onOpenNowPlaying = { navController.navigate(Routes.NOW_PLAYING) },
                )
            }
            composable(Routes.NOW_PLAYING) {
                NowPlayingScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
