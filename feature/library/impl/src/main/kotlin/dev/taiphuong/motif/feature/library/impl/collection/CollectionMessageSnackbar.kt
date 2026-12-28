package dev.taiphuong.motif.feature.library.impl.collection

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import dev.taiphuong.motif.feature.library.impl.R
import kotlinx.coroutines.launch

@Composable
internal fun CollectionMessageSnackbar(
    message: CollectionMessage?,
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
private val CollectionMessage.text: Int
    get() = when (this) {
        CollectionMessage.COULD_NOT_DELETE -> R.string.library_could_not_delete
        CollectionMessage.COULD_NOT_REMOVE -> R.string.library_could_not_remove
    }
