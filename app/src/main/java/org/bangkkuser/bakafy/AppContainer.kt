package org.bangkkuser.bakafy

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.bangkkuser.bakafy.data.local.BakafyDatabase
import org.bangkkuser.bakafy.data.preferences.AppPreferences
import org.bangkkuser.bakafy.data.repository.MusicRepository
import org.bangkkuser.bakafy.playback.PlaybackConnection

class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val database: BakafyDatabase = BakafyDatabase.getInstance(appContext)
    val preferences: AppPreferences = AppPreferences(appContext)
    val musicRepository: MusicRepository = MusicRepository(appContext, database)
    val playbackConnection: PlaybackConnection = PlaybackConnection(appContext, applicationScope)

    init {
        playbackConnection.connect()
    }
}
