package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import dev.taiphuong.motif.feature.detail.impl.DetailMessage
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_could_not_save
import dev.taiphuong.motif.feature.detail.impl.detail_everything_locked
import dev.taiphuong.motif.feature.detail.impl.detail_removed_from_saved
import dev.taiphuong.motif.feature.detail.impl.detail_saved
import dev.taiphuong.motif.feature.detail.impl.detail_saved_as_new
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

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

private val DetailMessage.text: StringResource
    get() = when (this) {
        DetailMessage.SAVED -> Res.string.detail_saved
        DetailMessage.SAVED_AS_NEW -> Res.string.detail_saved_as_new
        DetailMessage.REMOVED_FROM_SAVED -> Res.string.detail_removed_from_saved
        DetailMessage.COULD_NOT_SAVE -> Res.string.detail_could_not_save
        DetailMessage.EVERYTHING_LOCKED -> Res.string.detail_everything_locked
    }
