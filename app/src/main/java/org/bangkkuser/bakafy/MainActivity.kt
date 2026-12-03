package org.bangkkuser.bakafy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.bangkkuser.bakafy.ui.BakafyApp
import org.bangkkuser.bakafy.ui.theme.BakafyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BakafyTheme {
                BakafyApp()
            }
        }
    }
}
