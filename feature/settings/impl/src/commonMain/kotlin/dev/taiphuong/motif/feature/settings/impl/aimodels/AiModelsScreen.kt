package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.ModelList
import dev.taiphuong.motif.feature.settings.impl.component.SaveFailureMessage
import dev.taiphuong.motif.feature.settings.impl.component.SettingsTopBar
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models_intro
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AiModelsScreen(
    state: AiModelsUiState,
    onAction: (AiModelsAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SaveFailureMessage(state.showsPickFailure, snackbarHostState) { onAction(AiModelsAction.DismissPickFailure) }
    Scaffold(
        modifier = modifier,
        topBar = { SettingsTopBar(stringResource(Res.string.settings_ai_models), onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        ModelList(state = state, onAction = onAction, contentPadding = contentPadding, header = { Intro() })
    }
}

@Composable
private fun Intro() {
    Text(
        text = stringResource(Res.string.settings_ai_models_intro),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}
