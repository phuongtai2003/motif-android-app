package dev.taiphuong.motif.feature.onboarding.impl.startover

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.withoutDoubleTaps
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.StepFrame
import dev.taiphuong.motif.feature.onboarding.impl.component.StepWindow
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_continue
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_done
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_save_failure
import dev.taiphuong.motif.feature.onboarding.impl.step.StepOptions
import dev.taiphuong.motif.feature.onboarding.impl.stepsOfPicks
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource

private val stepsWithDot = OnboardingStep.entries.filter { it in stepsOfPicks }

@Composable
internal fun StartOverScreen(viewModel: StartOverViewModel, onGoBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.step != OnboardingStep.THEMES && lifecycleState.isAtLeast(Lifecycle.State.STARTED),
        onBackCompleted = { viewModel.onIntent(StartOverIntent.Back) },
    )
    val snackbarHostState = remember { SnackbarHostState() }
    StartOverEffects(viewModel.effects, snackbarHostState, onGoBack)
    StartOverContent(state = state, snackbarHostState = snackbarHostState, onIntent = viewModel::onIntent)
}

@Composable
private fun StartOverEffects(
    effects: Flow<StartOverEffect>,
    snackbarHostState: SnackbarHostState,
    onGoBack: () -> Unit,
) {
    val saveFailure = stringResource(Res.string.onboarding_save_failure)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            StartOverEffect.ShowSaveFailure -> snackbarScope.showMessage(snackbarHostState, saveFailure)
            StartOverEffect.GoBack -> onGoBack()
        }
    }
}

@Composable
internal fun StartOverContent(
    state: StartOverUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (StartOverIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.taste == null) return
    val onButtonIntent = withoutDoubleTaps(state.step, onIntent)
    BoxWithConstraints(modifier.fillMaxSize()) {
        StepFrame(
            steps = stepsWithDot,
            step = state.step,
            sample = state.taste.sample,
            window = StepWindow(maxWidth, maxHeight),
            snackbarHostState = snackbarHostState,
            onBack = { onIntent(StartOverIntent.Back) },
            button = { buttonModifier -> ContinueButton(state, onButtonIntent, buttonModifier) },
        ) { shownStep ->
            StepOptions(
                step = shownStep,
                taste = state.taste,
                onToggle = { onIntent(StartOverIntent.Toggle(it)) },
                onFeelChange = { onIntent(StartOverIntent.ShowFeel(it)) },
                onFeelKept = {},
            )
        }
    }
}

@Composable
private fun ContinueButton(state: StartOverUiState, onIntent: (StartOverIntent) -> Unit, modifier: Modifier) {
    val text = if (state.step == OnboardingStep.FEEL) Res.string.onboarding_done else Res.string.onboarding_continue
    MainButton(onClick = { onIntent(StartOverIntent.Continue) }, modifier = modifier, enabled = state.canContinue) {
        Text(stringResource(text))
    }
}
