package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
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
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.StepChange
import dev.taiphuong.motif.feature.onboarding.impl.component.StepFrame
import dev.taiphuong.motif.feature.onboarding.impl.component.StepWindow
import dev.taiphuong.motif.feature.onboarding.impl.component.withoutDoubleTaps
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_continue
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_done
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_save_failure
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_skip
import dev.taiphuong.motif.feature.onboarding.impl.step.FeelStep
import dev.taiphuong.motif.feature.onboarding.impl.step.StylesStep
import dev.taiphuong.motif.feature.onboarding.impl.step.ThemesStep
import dev.taiphuong.motif.feature.onboarding.impl.step.ThisOrThatStep
import dev.taiphuong.motif.feature.onboarding.impl.step.TonesStep
import dev.taiphuong.motif.feature.onboarding.impl.step.WelcomeStep
import dev.taiphuong.motif.feature.onboarding.impl.step.YourTasteStep
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource

private enum class StepLayout { WELCOME, FRAME, YOUR_TASTE }

private val OnboardingStep.layout: StepLayout
    get() = when (this) {
        OnboardingStep.WELCOME -> StepLayout.WELCOME
        OnboardingStep.YOUR_TASTE -> StepLayout.YOUR_TASTE
        else -> StepLayout.FRAME
    }

@Composable
internal fun OnboardingScreen(viewModel: OnboardingViewModel, onShowFeed: () -> Unit, onShowChooseModel: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val hasStepBefore = state.step != null && state.step != OnboardingStep.WELCOME
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = hasStepBefore && lifecycleState.isAtLeast(Lifecycle.State.STARTED),
        onBackCompleted = { viewModel.onIntent(OnboardingIntent.Back) },
    )
    val snackbarHostState = remember { SnackbarHostState() }
    OnboardingEffects(viewModel.effects, snackbarHostState, onShowFeed, onShowChooseModel)
    OnboardingContent(state = state, snackbarHostState = snackbarHostState, onIntent = viewModel::onIntent)
}

@Composable
private fun OnboardingEffects(
    effects: Flow<OnboardingEffect>,
    snackbarHostState: SnackbarHostState,
    onShowFeed: () -> Unit,
    onShowChooseModel: () -> Unit,
) {
    val saveFailure = stringResource(Res.string.onboarding_save_failure)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            OnboardingEffect.ShowSaveFailure -> snackbarScope.showMessage(snackbarHostState, saveFailure)
            OnboardingEffect.ShowFeed -> onShowFeed()
            OnboardingEffect.ShowChooseModel -> onShowChooseModel()
        }
    }
}

@Composable
internal fun OnboardingContent(
    state: OnboardingUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.step == null) return
    val onButtonIntent = withoutDoubleTaps(state.step, onIntent)
    BoxWithConstraints(modifier.fillMaxSize()) {
        val window = StepWindow(maxWidth, maxHeight)
        StepChange(state.step, contentKey = { it.layout }) { step ->
            when (step.layout) {
                StepLayout.WELCOME -> WelcomeStep(
                    player = state.welcomeDesign,
                    window = window,
                    isEnabled = !state.isFinishing,
                    snackbarHostState = snackbarHostState,
                    onStart = { onButtonIntent(OnboardingIntent.Start) },
                    onSkip = { onButtonIntent(OnboardingIntent.SkipAll) },
                )

                StepLayout.YOUR_TASTE -> YourTasteStep(
                    state = state,
                    isLow = window.isLow,
                    snackbarHostState = snackbarHostState,
                    onChange = { onIntent(OnboardingIntent.Change(it)) },
                    onFinish = { onButtonIntent(OnboardingIntent.Finish) },
                )

                StepLayout.FRAME -> StepsInFrame(
                    step = step,
                    state = state,
                    window = window,
                    snackbarHostState = snackbarHostState,
                    onIntent = onIntent,
                    onButtonIntent = onButtonIntent,
                )
            }
        }
    }
}

@Composable
private fun StepsInFrame(
    step: OnboardingStep,
    state: OnboardingUiState,
    window: StepWindow,
    snackbarHostState: SnackbarHostState,
    onIntent: (OnboardingIntent) -> Unit,
    onButtonIntent: (OnboardingIntent) -> Unit,
) {
    StepFrame(
        step = step,
        sample = state.sample,
        window = window,
        snackbarHostState = snackbarHostState,
        onBack = { onIntent(OnboardingIntent.Back) },
        button = { buttonModifier -> StepButton(step, state, onButtonIntent, buttonModifier) },
    ) { shownStep ->
        StepOptions(shownStep, state, onIntent)
    }
}

@Composable
private fun StepButton(
    step: OnboardingStep,
    state: OnboardingUiState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier,
) {
    if (step == OnboardingStep.THIS_OR_THAT) {
        FilledTonalButton(onClick = { onIntent(OnboardingIntent.SkipRound) }, modifier = modifier) {
            Text(stringResource(Res.string.onboarding_skip))
        }
        return
    }
    val text = if (state.isChangingTaste) Res.string.onboarding_done else Res.string.onboarding_continue
    Button(onClick = { onIntent(OnboardingIntent.Continue) }, modifier = modifier, enabled = state.canContinue) {
        Text(stringResource(text))
    }
}

@Composable
private fun StepOptions(step: OnboardingStep, state: OnboardingUiState, onIntent: (OnboardingIntent) -> Unit) {
    val onToggle = { tag: Tag -> onIntent(OnboardingIntent.Toggle(tag)) }
    when (step) {
        OnboardingStep.THEMES -> ThemesStep(state.options.themes, state.picks, onToggle)

        OnboardingStep.STYLES -> StylesStep(state.options.styles, state.styleSamples, state.picks, onToggle)

        OnboardingStep.TONES -> TonesStep(state.options.tones, state.picks, onToggle)

        OnboardingStep.FEEL -> FeelStep(
            feel = state.feel,
            sample = state.sample,
            onFeelChange = { onIntent(OnboardingIntent.ShowFeel(it)) },
            onFeelKept = { onIntent(OnboardingIntent.KeepFeel) },
        )

        OnboardingStep.THIS_OR_THAT -> state.round?.let { round ->
            ThisOrThatStep(round, onAnswer = { onIntent(OnboardingIntent.Answer(it)) })
        }

        OnboardingStep.WELCOME, OnboardingStep.YOUR_TASTE, OnboardingStep.DONE -> Unit
    }
}
