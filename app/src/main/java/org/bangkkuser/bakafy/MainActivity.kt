package org.bangkkuser.bakafy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.bangkkuser.bakafy.data.preferences.ThemeMode
import org.bangkkuser.bakafy.ui.BakafyApp
import org.bangkkuser.bakafy.ui.theme.BakafyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as BakafyApplication).container
        setContent {
            val settings by container.preferences.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            BakafyTheme(
                darkTheme = darkTheme,
                dynamicColor = settings.dynamicColor,
            ) {
                BakafyApp()
            }
        }
    }
}
