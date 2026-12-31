package dev.taiphuong.motif.feature.settings.impl.component

import android.Manifest.permission.POST_NOTIFICATIONS
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@SuppressLint("InlinedApi")
private const val NOTIFICATION_PERMISSION = POST_NOTIFICATIONS

@Composable
internal actual fun rememberNotificationQuestion(onAnswered: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val permissionDialog = rememberLauncherForActivityResult(RequestPermission()) { onAnswered() }
    return {
        if (context.needsNotificationQuestion()) permissionDialog.launch(NOTIFICATION_PERMISSION) else onAnswered()
    }
}

private fun Context.needsNotificationQuestion(): Boolean = needsNotificationQuestion(
    androidVersion = Build.VERSION.SDK_INT,
    isGranted = checkSelfPermission(NOTIFICATION_PERMISSION) == PERMISSION_GRANTED,
)

internal fun needsNotificationQuestion(androidVersion: Int, isGranted: Boolean): Boolean =
    androidVersion >= Build.VERSION_CODES.TIRAMISU && !isGranted
