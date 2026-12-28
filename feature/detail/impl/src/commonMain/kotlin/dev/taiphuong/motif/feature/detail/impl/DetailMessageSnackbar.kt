package dev.taiphuong.motif.feature.detail.impl

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch

@Composable
internal fun DetailMessageSnackbar(
    message: DetailMessage?,
    snackbarHostState: SnackbarHostState,
    onMessageDismiss: () -> Unit,
) {
    val text = message?.let { stringResource(it.text) }
    val snackbarScope = rememberCoroutineScope()
    LaunchedEffect(message) {
        if (text == null) return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarScope.launch { snackbarHostState.showSnackbar(text) }
        onMessageDismiss()
    }
}

@get:StringRes
private val DetailMessage.text: Int
    get() = when (this) {
        DetailMessage.SAVED -> R.string.detail_saved
        DetailMessage.SAVED_AS_NEW -> R.string.detail_saved_as_new
        DetailMessage.REMOVED_FROM_SAVED -> R.string.detail_removed_from_saved
        DetailMessage.COULD_NOT_SAVE -> R.string.detail_could_not_save
        DetailMessage.EVERYTHING_LOCKED -> R.string.detail_everything_locked
    }
