package org.bangkkuser.bakafy.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.bangkkuser.bakafy.data.local.TrackEntity
import org.bangkkuser.bakafy.domain.AudioFormats

class PlaybackConnection(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var progressJob: Job? = null
    private var released = false

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publish(player)
        }
    }

    fun connect() {
        if (released || controller != null || controllerFuture != null) return
        val token = SessionToken(context, ComponentName(context, MusicService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                val mediaController = runCatching { future.get() }.getOrNull()
                controllerFuture = null
                if (released) {
                    mediaController?.release()
                    return@addListener
                }
                if (mediaController != null) {
                    controller = mediaController
                    mediaController.addListener(listener)
                    publish(mediaController)
                    startProgressUpdates()
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    fun release() {
        released = true
        progressJob?.cancel()
        progressJob = null
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
    }

    fun playTracks(tracks: List<TrackEntity>, startIndex: Int) {
        val mediaController = controller ?: return
        if (tracks.isEmpty()) return
        val items = tracks.map { it.toMediaItem() }
        val index = startIndex.coerceIn(0, items.lastIndex)
        mediaController.setMediaItems(items, index, 0L)
        mediaController.prepare()
        mediaController.play()
    }

    fun togglePlayPause() {
        val mediaController = controller ?: return
        when {
            mediaController.isPlaying -> mediaController.pause()
            mediaController.playbackState == Player.STATE_ENDED -> {
                mediaController.seekTo(0L)
                mediaController.play()
            }
            else -> mediaController.play()
        }
    }

    fun next() {
        controller?.seekToNextMediaItem()
    }

    fun previous() {
        val mediaController = controller ?: return
        if (mediaController.currentPosition > PREVIOUS_RESTART_THRESHOLD_MS) {
            mediaController.seekTo(0L)
        } else {
            mediaController.seekToPreviousMediaItem()
        }
    }

    fun seekTo(positionMs: Long) {
        val mediaController = controller ?: return
        mediaController.seekTo(positionMs.coerceAtLeast(0L))
        publish(mediaController)
    }

    fun toggleShuffle() {
        val mediaController = controller ?: return
        mediaController.shuffleModeEnabled = !mediaController.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val mediaController = controller ?: return
        mediaController.repeatMode = when (mediaController.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                controller?.let(::publish)
                delay(PROGRESS_INTERVAL_MS)
            }
        }
    }

    private fun publish(player: Player) {
        val item = player.currentMediaItem
        val duration = player.duration
        val audioFormat = player.currentTracks.groups
            .firstOrNull { it.type == C.TRACK_TYPE_AUDIO && it.length > 0 }
            ?.getTrackFormat(0)
        val mimeType = audioFormat?.sampleMimeType
        _state.value = PlaybackState(
            isConnected = true,
            isPlaying = player.isPlaying,
            currentTrackId = item?.mediaId?.toLongOrNull(),
            title = item?.mediaMetadata?.title?.toString(),
            artist = item?.mediaMetadata?.artist?.toString(),
            albumArtUri = item?.mediaMetadata?.artworkUri?.toString(),
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = if (duration > 0L) duration else 0L,
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode,
            codecLabel = AudioFormats.codecLabel(mimeType, audioFormat?.codecs),
            sampleRateHz = audioFormat?.sampleRate?.takeIf { it > 0 } ?: 0,
            channelCount = audioFormat?.channelCount?.takeIf { it > 0 } ?: 0,
            isLossless = AudioFormats.isLossless(mimeType, audioFormat?.codecs),
        )
    }

    private fun TrackEntity.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(contentUri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(albumArtUri?.let(Uri::parse))
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .build(),
            )
            .build()

    private companion object {
        const val PROGRESS_INTERVAL_MS = 500L
        const val PREVIOUS_RESTART_THRESHOLD_MS = 3_000L
    }
}
