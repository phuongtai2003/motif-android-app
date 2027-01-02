package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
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
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.ShownTaste
import dev.taiphuong.motif.feature.onboarding.impl.component.SampleAndOptions
import dev.taiphuong.motif.feature.onboarding.impl.component.StepWindow
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_save_failure
import dev.taiphuong.motif.feature.onboarding.impl.step
import dev.taiphuong.motif.feature.onboarding.impl.step.StepOptions
import dev.taiphuong.motif.feature.onboarding.impl.title
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ChangeTasteScreen(viewModel: ChangeTasteViewModel, onGoBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ChangeTasteEffects(viewModel.effects, snackbarHostState, onGoBack)
    ChangeTasteContent(state = state, snackbarHostState = snackbarHostState, onIntent = viewModel::onIntent)
}

@Composable
private fun ChangeTasteEffects(
    effects: Flow<ChangeTasteEffect>,
    snackbarHostState: SnackbarHostState,
    onGoBack: () -> Unit,
) {
    val saveFailure = stringResource(Res.string.onboarding_save_failure)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            ChangeTasteEffect.ShowSaveFailure -> snackbarScope.showMessage(snackbarHostState, saveFailure)
            ChangeTasteEffect.GoBack -> onGoBack()
        }
    }
}

@Composable
internal fun ChangeTasteContent(
    state: ChangeTasteUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ChangeTasteIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val window = StepWindow(maxWidth, maxHeight)
        Scaffold(
            topBar = { SettingsTopBar(stringResource(state.part.title)) { onIntent(ChangeTasteIntent.GoBack) } },
            snackbarHost = { MessageHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { contentPadding ->
            if (state.taste != null) {
                PartOfTaste(state.part.step, state.taste, window, onIntent, Modifier.padding(contentPadding))
            }
        }
    }
}

@Composable
private fun PartOfTaste(
    step: OnboardingStep,
    taste: ShownTaste,
    window: StepWindow,
    onIntent: (ChangeTasteIntent) -> Unit,
    modifier: Modifier,
) {
    SampleAndOptions(step, taste.sample, window, modifier) { shownStep ->
        StepOptions(
            step = shownStep,
            taste = taste,
            onToggle = { onIntent(ChangeTasteIntent.Toggle(it)) },
            onFeelChange = { onIntent(ChangeTasteIntent.ShowFeel(it)) },
            onFeelKept = { onIntent(ChangeTasteIntent.KeepFeel) },
            keepsLastPick = true,
        )
    }
}
