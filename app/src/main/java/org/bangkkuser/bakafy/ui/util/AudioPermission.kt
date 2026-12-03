package org.bangkkuser.bakafy.ui.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

class AudioPermissionController(
    val granted: State<Boolean>,
    val canRequest: State<Boolean>,
    val request: () -> Unit,
    val openSettings: () -> Unit,
)

@Composable
fun rememberAudioPermissionController(): AudioPermissionController {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val audioPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }
    val requestedPermissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS,
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    val granted = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val requestedOnce = rememberSaveable { mutableStateOf(false) }
    val canRequest = remember {
        mutableStateOf(
            granted.value || !requestedOnce.value ||
                (activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, audioPermission)),
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        requestedOnce.value = true
        granted.value = result[audioPermission]
            ?: (ContextCompat.checkSelfPermission(context, audioPermission) ==
                PackageManager.PERMISSION_GRANTED)
        canRequest.value = granted.value ||
            (activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, audioPermission))
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        granted.value = ContextCompat.checkSelfPermission(context, audioPermission) ==
            PackageManager.PERMISSION_GRANTED
        if (granted.value) {
            canRequest.value = true
        }
    }

    LaunchedEffect(Unit) {
        if (!granted.value && canRequest.value) {
            requestedOnce.value = true
            launcher.launch(requestedPermissions)
        }
    }

    return remember {
        AudioPermissionController(
            granted = granted,
            canRequest = canRequest,
            request = { launcher.launch(requestedPermissions) },
            openSettings = {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            },
        )
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
