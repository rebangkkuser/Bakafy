package org.bangkkuser.bakafy.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WidgetStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            MusicWidgetProvider.clear(context)
        }
    }
}
