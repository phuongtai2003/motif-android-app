package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.settings.SettingsTopBar
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.ModelList
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.withNotificationQuestion
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models_intro
import dev.taiphuong.motif.feature.settings.impl.settings_save_failure
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AiModelsScreen(viewModel: AiModelsViewModel, onGoBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    AiModelsEffects(viewModel.effects, snackbarHostState, onGoBack)
    AiModelsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = withNotificationQuestion(viewModel::onIntent),
    )
}

@Composable
internal fun AiModelsEffects(
    effects: Flow<AiModelsEffect>,
    snackbarHostState: SnackbarHostState,
    onGoBack: () -> Unit,
) {
    val pickFailure = stringResource(Res.string.settings_save_failure)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            AiModelsEffect.ShowPickFailure -> snackbarScope.showMessage(snackbarHostState, pickFailure)
            AiModelsEffect.GoBack -> onGoBack()
        }
    }
}

@Composable
internal fun AiModelsContent(
    state: AiModelsUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (AiModelsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { SettingsTopBar(stringResource(Res.string.settings_ai_models)) { onIntent(AiModelsIntent.GoBack) } },
        snackbarHost = { MessageHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        ModelList(state = state, onIntent = onIntent, contentPadding = contentPadding, header = { Intro() })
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
