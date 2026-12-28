package dev.taiphuong.motif.feature.library.impl.collection.component

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.collection.CollectionMessage
import dev.taiphuong.motif.feature.library.impl.library_could_not_delete
import dev.taiphuong.motif.feature.library.impl.library_could_not_remove
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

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

private val CollectionMessage.text: StringResource
    get() = when (this) {
        CollectionMessage.COULD_NOT_DELETE -> Res.string.library_could_not_delete
        CollectionMessage.COULD_NOT_REMOVE -> Res.string.library_could_not_remove
    }
