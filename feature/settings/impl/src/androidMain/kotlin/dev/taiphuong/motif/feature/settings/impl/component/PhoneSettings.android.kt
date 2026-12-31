package dev.taiphuong.motif.feature.settings.impl.component

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

internal actual val canOpenPhoneSettings: Boolean = true

@Composable
internal actual fun rememberPhoneSettings(): () -> Unit {
    val context = LocalContext.current
    return {
        val appPage = Uri.fromParts("package", context.packageName, null)
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appPage))
    }
}
