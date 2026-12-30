package dev.taiphuong.motif.feature.onboarding.impl.startover

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.pictureTasteOf

internal const val START_OVER_PICTURE = "startover.feel"

internal fun startOverStateOf(step: OnboardingStep) = StartOverUiState(step, pictureTasteOf(step))

@Composable
internal fun StartOverPicture(
    state: StartOverUiState,
    darkTheme: Boolean = false,
    onIntent: (StartOverIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        StartOverContent(state, remember { SnackbarHostState() }, onIntent)
    }
}
