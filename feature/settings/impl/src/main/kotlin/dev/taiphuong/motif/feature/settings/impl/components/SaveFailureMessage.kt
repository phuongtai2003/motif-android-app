package dev.taiphuong.motif.feature.settings.impl.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import dev.taiphuong.motif.feature.settings.impl.R
import kotlinx.coroutines.launch

@Composable
internal fun SaveFailureMessage(
    showsSaveFailure: Boolean,
    snackbarHostState: SnackbarHostState,
    onSaveFailureDismiss: () -> Unit,
) {
    val message = stringResource(R.string.settings_save_failure)
    val messageScope = rememberCoroutineScope()
    LaunchedEffect(showsSaveFailure) {
        if (!showsSaveFailure) return@LaunchedEffect
        messageScope.launch { snackbarHostState.showSnackbar(message) }
        onSaveFailureDismiss()
    }
}
