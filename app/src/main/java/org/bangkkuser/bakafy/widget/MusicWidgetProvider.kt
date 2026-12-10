package org.bangkkuser.bakafy.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.bangkkuser.bakafy.MainActivity
import org.bangkkuser.bakafy.R
import org.bangkkuser.bakafy.playback.MusicService

class MusicWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        render(
            context = context,
            snapshot = loadSnapshot(context),
            manager = appWidgetManager,
            ids = appWidgetIds,
        )
    }

    override fun onEnabled(context: Context) {
        render(context, loadSnapshot(context))
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        render(context, loadSnapshot(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TOGGLE_PLAY_PAUSE,
            ACTION_NEXT,
            ACTION_PREVIOUS -> {
                val pendingResult = goAsync()
                sendCommand(context, intent.action, pendingResult::finish)
            }

            else -> super.onReceive(context, intent)
        }
    }

    private fun sendCommand(
        context: Context,
        action: String?,
        onFinished: () -> Unit,
    ) {
        if (action == null) {
            onFinished()
            return
        }
        val token = SessionToken(context, ComponentName(context, MusicService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                try {
                    val controller = runCatching { future.get() }.getOrNull()
                    if (controller != null) {
                        try {
                            applyCommand(controller, action)
                        } finally {
                            controller.release()
                        }
                    }
                } finally {
                    onFinished()
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    private fun applyCommand(controller: MediaController, action: String) {
        when (action) {
            ACTION_TOGGLE_PLAY_PAUSE -> when {
                controller.isPlaying -> controller.pause()
                controller.playbackState == Player.STATE_ENDED -> {
                    controller.seekTo(0L)
                    controller.play()
                }

                else -> controller.play()
            }

            ACTION_NEXT -> if (controller.hasNextMediaItem()) {
                controller.seekToNextMediaItem()
            }

            ACTION_PREVIOUS -> if (controller.currentPosition > PREVIOUS_RESTART_THRESHOLD_MS) {
                controller.seekTo(0L)
            } else if (controller.hasPreviousMediaItem()) {
                controller.seekToPreviousMediaItem()
            }
        }
    }

    companion object {
        private const val ACTION_TOGGLE_PLAY_PAUSE =
            "org.bangkkuser.bakafy.widget.TOGGLE_PLAY_PAUSE"
        private const val ACTION_NEXT = "org.bangkkuser.bakafy.widget.NEXT"
        private const val ACTION_PREVIOUS = "org.bangkkuser.bakafy.widget.PREVIOUS"

        private const val PREFS_NAME = "bakafy_widget"
        private const val KEY_TITLE = "title"
        private const val KEY_ARTIST = "artist"
        private const val KEY_ART_URI = "art_uri"
        private const val KEY_IS_PLAYING = "is_playing"
        private const val KEY_BOOT_COUNT = "boot_count"

        private const val TARGET_ART_SIZE = 256
        private const val PREVIOUS_RESTART_THRESHOLD_MS = 3_000L
        private const val ASPECT_RATIO_THRESHOLD = 1.3f

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        private var renderJob: Job? = null
        private var cachedArtUri: String? = null
        private var cachedArt: Bitmap? = null
        private var cachedBootCount: Int? = null

        private data class Snapshot(
            val title: String? = null,
            val artist: String? = null,
            val albumArtUri: String? = null,
            val isPlaying: Boolean = false,
        )

        fun update(context: Context, player: Player) {
            val metadata = player.currentMediaItem?.mediaMetadata
            val snapshot = Snapshot(
                title = metadata?.title?.toString(),
                artist = metadata?.artist?.toString(),
                albumArtUri = metadata?.artworkUri?.toString(),
                isPlaying = player.isPlaying,
            )
            saveSnapshot(context, snapshot)
            render(context, snapshot)
        }

        fun clear(context: Context) {
            val snapshot = Snapshot()
            saveSnapshot(context, snapshot)
            render(context, snapshot)
        }

        private fun render(
            context: Context,
            snapshot: Snapshot,
            manager: AppWidgetManager = AppWidgetManager.getInstance(context),
            ids: IntArray = manager.getAppWidgetIds(
                ComponentName(context, MusicWidgetProvider::class.java),
            ),
        ) {
            if (ids.isEmpty()) return
            renderJob?.cancel()
            renderJob = scope.launch {
                val art = snapshot.albumArtUri?.let { loadArt(context, it) }
                ids.forEach { id ->
                    val views = buildViews(
                        context = context,
                        snapshot = snapshot,
                        art = art,
                        layoutRes = layoutFor(manager, id),
                    )
                    manager.updateAppWidget(id, views)
                }
            }
        }

        private fun layoutFor(manager: AppWidgetManager, appWidgetId: Int): Int {
            val options = manager.getAppWidgetOptions(appWidgetId)
            val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
            val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
            if (width <= 0 || height <= 0) return R.layout.widget_music_square
            val ratio = width.toFloat() / height.toFloat()
            return when {
                ratio >= ASPECT_RATIO_THRESHOLD -> R.layout.widget_music_wide
                ratio <= 1f / ASPECT_RATIO_THRESHOLD -> R.layout.widget_music_tall
                else -> R.layout.widget_music_square
            }
        }

        private fun buildViews(
            context: Context,
            snapshot: Snapshot,
            art: Bitmap?,
            layoutRes: Int,
        ): RemoteViews {
            val views = RemoteViews(context.packageName, layoutRes)
            val hasTrack = !snapshot.title.isNullOrBlank()
            val title = snapshot.title?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.nothing_playing)
            val artist = snapshot.artist?.takeIf { it.isNotBlank() }
                ?: context.getString(
                    if (hasTrack) R.string.unknown_artist else R.string.app_name,
                )
            views.setTextViewText(R.id.widget_title, title)
            views.setTextViewText(R.id.widget_artist, artist)
            views.setViewVisibility(
                R.id.widget_artist,
                if (layoutRes == R.layout.widget_music_square) View.GONE else View.VISIBLE,
            )
            if (art != null) {
                views.setImageViewBitmap(R.id.widget_art, art)
            } else {
                views.setImageViewResource(R.id.widget_art, R.drawable.ic_widget_music_note)
            }
            views.setImageViewResource(
                R.id.widget_toggle,
                if (snapshot.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
            )
            views.setContentDescription(
                R.id.widget_toggle,
                context.getString(if (snapshot.isPlaying) R.string.pause else R.string.play),
            )
            views.setContentDescription(
                R.id.widget_previous,
                context.getString(R.string.previous),
            )
            views.setContentDescription(R.id.widget_next, context.getString(R.string.next))
            views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
            views.setOnClickPendingIntent(
                R.id.widget_previous,
                commandIntent(context, ACTION_PREVIOUS, 1),
            )
            views.setOnClickPendingIntent(
                R.id.widget_toggle,
                commandIntent(context, ACTION_TOGGLE_PLAY_PAUSE, 2),
            )
            views.setOnClickPendingIntent(
                R.id.widget_next,
                commandIntent(context, ACTION_NEXT, 3),
            )
            return views
        }

        private fun openAppIntent(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }

        private fun commandIntent(
            context: Context,
            action: String,
            requestCode: Int,
        ): PendingIntent {
            val intent = Intent(context, MusicWidgetProvider::class.java).setAction(action)
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }

        private suspend fun loadArt(context: Context, uriString: String): Bitmap? {
            if (uriString == cachedArtUri) return cachedArt
            val bitmap = withContext(Dispatchers.IO) { decodeArt(context, uriString) }
            cachedArtUri = uriString
            cachedArt = bitmap
            return bitmap
        }

        private fun decodeArt(context: Context, uriString: String): Bitmap? = runCatching {
            val uri = Uri.parse(uriString)
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return@runCatching null
            }
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > TARGET_ART_SIZE ||
                bounds.outHeight / sampleSize > TARGET_ART_SIZE
            ) {
                sampleSize *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            }
        }.getOrNull()

        private fun saveSnapshot(context: Context, snapshot: Snapshot) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TITLE, snapshot.title)
                .putString(KEY_ARTIST, snapshot.artist)
                .putString(KEY_ART_URI, snapshot.albumArtUri)
                .putBoolean(KEY_IS_PLAYING, snapshot.isPlaying)
                .putInt(KEY_BOOT_COUNT, bootCount(context))
                .apply()
        }

        private fun loadSnapshot(context: Context): Snapshot {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedBootCount = prefs.getInt(KEY_BOOT_COUNT, -1)
            val currentBootCount = bootCount(context)
            if (savedBootCount != -1 &&
                currentBootCount != -1 &&
                savedBootCount != currentBootCount
            ) {
                return Snapshot()
            }
            return Snapshot(
                title = prefs.getString(KEY_TITLE, null),
                artist = prefs.getString(KEY_ARTIST, null),
                albumArtUri = prefs.getString(KEY_ART_URI, null),
                isPlaying = prefs.getBoolean(KEY_IS_PLAYING, false),
            )
        }

        private fun bootCount(context: Context): Int {
            cachedBootCount?.let { return it }
            val count = runCatching {
                Settings.Global.getInt(
                    context.contentResolver,
                    Settings.Global.BOOT_COUNT,
                )
            }.getOrDefault(-1)
            if (count != -1) {
                cachedBootCount = count
            }
            return count
        }
    }
}
