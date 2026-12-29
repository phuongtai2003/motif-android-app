package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import android.Manifest.permission.POST_NOTIFICATIONS
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent

@SuppressLint("InlinedApi")
private const val NOTIFICATION_PERMISSION = POST_NOTIFICATIONS

@Composable
internal actual fun withNotificationQuestion(onIntent: (AiModelsIntent) -> Unit): (AiModelsIntent) -> Unit {
    val context = LocalContext.current
    var waitingModelId by rememberSaveable { mutableStateOf<String?>(null) }
    val permissionDialog = rememberLauncherForActivityResult(RequestPermission()) {
        waitingModelId?.let { onIntent(AiModelsIntent.Download(ModelId(it))) }
        waitingModelId = null
    }
    return { intent ->
        if (intent is AiModelsIntent.Download && context.needsNotificationQuestion()) {
            waitingModelId = intent.id.value
            permissionDialog.launch(NOTIFICATION_PERMISSION)
        } else {
            onIntent(intent)
        }
    }
}

private fun Context.needsNotificationQuestion(): Boolean = needsNotificationQuestion(
    androidVersion = Build.VERSION.SDK_INT,
    isGranted = checkSelfPermission(NOTIFICATION_PERMISSION) == PERMISSION_GRANTED,
)

internal fun needsNotificationQuestion(androidVersion: Int, isGranted: Boolean): Boolean =
    androidVersion >= Build.VERSION_CODES.TIRAMISU && !isGranted
