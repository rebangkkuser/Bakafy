package org.bangkkuser.bakafy.playback

import androidx.media3.common.Player

data class PlaybackState(
    val isConnected: Boolean = false,
    val isPlaying: Boolean = false,
    val currentTrackId: Long? = null,
    val title: String? = null,
    val artist: String? = null,
    val albumArtUri: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val codecLabel: String? = null,
    val sampleRateHz: Int = 0,
    val channelCount: Int = 0,
    val isLossless: Boolean = false,
)
