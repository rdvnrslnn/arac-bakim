package com.rdvnrslnn.aracbakim.ui.common

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.rdvnrslnn.aracbakim.notify.Notifications

/** Bildirim izninin durumu ve izin isteme işlevi. */
class NotificationPermissionState(granted: Boolean, private val requestFn: () -> Unit) {
    var granted by mutableStateOf(granted)
        internal set

    fun request() = requestFn()
}

/**
 * Android 13 ve üstünde bildirim için kullanıcıdan izin istenir.
 * Kullanıcı daha önce "izin verme" dediyse sistem penceresi açılmaz; o zaman uygulamanın bildirim ayarları açılır.
 */
@Composable
fun rememberNotificationPermission(): NotificationPermissionState {
    val context = LocalContext.current
    var deniedOnce by remember { mutableStateOf(false) }
    lateinit var state: NotificationPermissionState
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        state.granted = ok
        if (!ok) deniedOnce = true
    }
    state = remember {
        NotificationPermissionState(Notifications.canNotify(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !deniedOnce) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }
    // Kullanıcı ayarlardan dönünce durumu yeniden kontrol et.
    LifecycleResumeEffect(Unit) {
        state.granted = Notifications.canNotify(context)
        onPauseOrDispose { }
    }
    return state
}
