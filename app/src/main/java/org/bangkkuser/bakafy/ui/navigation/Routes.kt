package org.bangkkuser.bakafy.ui.navigation

import android.net.Uri

object Routes {
    const val SONGS = "songs"
    const val ALBUMS = "albums"
    const val ARTISTS = "artists"
    const val PLAYLISTS = "playlists"
    const val ABOUT = "about"
    const val HELP = "help"
    const val SETTINGS = "settings"
    const val NOW_PLAYING = "now-playing"

    const val ALBUM_DETAIL = "album/{albumId}"
    const val ARTIST_DETAIL = "artist/{artist}"
    const val PLAYLIST_DETAIL = "playlist/{playlistId}"

    const val ARG_ALBUM_ID = "albumId"
    const val ARG_ARTIST = "artist"
    const val ARG_PLAYLIST_ID = "playlistId"

    val topLevelRoutes = setOf(SONGS, ALBUMS, ARTISTS, PLAYLISTS)

    fun albumDetail(albumId: Long): String = "album/$albumId"

    fun artistDetail(artist: String): String = "artist/${Uri.encode(artist)}"

    fun playlistDetail(playlistId: Long): String = "playlist/$playlistId"
}
