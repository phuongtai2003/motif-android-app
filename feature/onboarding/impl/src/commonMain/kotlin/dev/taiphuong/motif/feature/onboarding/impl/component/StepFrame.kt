package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.BackButton
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.OnboardingStep

private val stepsWithSample = listOf(OnboardingStep.STYLES, OnboardingStep.TONES, OnboardingStep.FEEL)

@Composable
internal fun StepFrame(
    step: OnboardingStep,
    sample: Recipe?,
    window: StepWindow,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    button: @Composable (Modifier) -> Unit,
    options: @Composable (OnboardingStep) -> Unit,
) {
    Scaffold(
        topBar = {
            StepTopRow(step, onBack) { if (window.isLow) button(Modifier) }
        },
        bottomBar = {
            if (!window.isLow) ButtonBar { button(Modifier.fillMaxWidth()) }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { barPadding ->
        val bodyModifier = Modifier
            .fillMaxSize()
            .padding(barPadding)
            .wrapContentWidth()
            .widthIn(max = ContentMaxWidth + ScreenPadding * 2)
            .padding(horizontal = ScreenPadding)
        val shownSample = sample.takeIf { step in stepsWithSample }
        if (window.showsHalves) {
            SampleBesideOptions(step, shownSample, bodyModifier, options)
        } else {
            SampleAboveOptions(step, sample, window.sampleHeight, bodyModifier, options)
        }
    }
}

@Composable
private fun SampleBesideOptions(
    step: OnboardingStep,
    sample: Recipe?,
    modifier: Modifier,
    options: @Composable (OnboardingStep) -> Unit,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(HalvesGap)) {
        if (sample != null) {
            Box(
                modifier = Modifier.weight(1f).padding(bottom = ScreenPadding),
                contentAlignment = Alignment.TopCenter,
            ) {
                SampleCard(
                    recipe = sample,
                    isLive = step == OnboardingStep.FEEL,
                    modifier = Modifier.aspectRatio(SampleSize.width / SampleSize.height),
                )
            }
        }
        StepChange(step, Modifier.weight(1f).fillMaxHeight()) { options(it) }
    }
}

@Composable
private fun SampleAboveOptions(
    step: OnboardingStep,
    sample: Recipe?,
    sampleHeight: Dp,
    modifier: Modifier,
    options: @Composable (OnboardingStep) -> Unit,
) {
    val sizeMotion = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Column(modifier) {
        AnimatedVisibility(
            visible = step in stepsWithSample,
            enter = expandVertically(sizeMotion) + fadeIn(fadeMotion),
            exit = shrinkVertically(sizeMotion) + fadeOut(fadeMotion),
        ) {
            if (sample != null) {
                SampleCard(
                    recipe = sample,
                    isLive = step == OnboardingStep.FEEL,
                    modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth().height(sampleHeight),
                )
            }
        }
        StepChange(step, Modifier.weight(1f)) { options(it) }
    }
}

@Composable
private fun StepTopRow(step: OnboardingStep, onBack: () -> Unit, button: @Composable () -> Unit) {
    Box(
        Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 8.dp),
    ) {
        BackButton(onBack, Modifier.align(Alignment.CenterStart))
        StepDots(step, Modifier.align(Alignment.Center))
        Box(Modifier.align(Alignment.CenterEnd)) { button() }
    }
}

@Composable
internal fun ButtonBar(button: @Composable () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Box(
            Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .padding(ScreenPadding)
                .fillMaxWidth()
                .wrapContentWidth()
                .widthIn(max = ButtonMaxWidth),
        ) {
            button()
        }
    }
}
