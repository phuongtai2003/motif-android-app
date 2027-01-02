package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.BackButton
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.OnboardingStep

@Composable
internal fun StepFrame(
    steps: List<OnboardingStep>,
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
            StepTopRow(steps, step, onBack) { if (window.isLow) button(Modifier) }
        },
        bottomBar = {
            if (!window.isLow) ButtonBar { button(Modifier.fillMaxWidth()) }
        },
        snackbarHost = { MessageHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { barPadding ->
        SampleAndOptions(step, sample, window, Modifier.padding(barPadding), options)
    }
}

@Composable
private fun StepTopRow(
    steps: List<OnboardingStep>,
    step: OnboardingStep,
    onBack: () -> Unit,
    button: @Composable () -> Unit,
) {
    Box(
        Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 8.dp),
    ) {
        BackButton(onBack, Modifier.align(Alignment.CenterStart))
        StepDots(steps, step, Modifier.align(Alignment.Center))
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
