package dev.taiphuong.motif.feature.settings.impl.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.settings_save_failure
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SaveFailureMessage(
    showsSaveFailure: Boolean,
    snackbarHostState: SnackbarHostState,
    onSaveFailureDismiss: () -> Unit,
) {
    val message = stringResource(Res.string.settings_save_failure)
    val messageScope = rememberCoroutineScope()
    LaunchedEffect(showsSaveFailure) {
        if (!showsSaveFailure) return@LaunchedEffect
        messageScope.launch { snackbarHostState.showSnackbar(message) }
        onSaveFailureDismiss()
    }
}
