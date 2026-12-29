package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun CoroutineScope.showMessage(snackbarHostState: SnackbarHostState, text: String) {
    launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(text)
    }
}

fun CoroutineScope.showMessage(
    snackbarHostState: SnackbarHostState,
    text: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        val result = snackbarHostState.showSnackbar(text, actionLabel, duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) onAction()
    }
}
