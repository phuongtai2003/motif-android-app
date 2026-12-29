package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.OnboardingStep

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun OnboardingPreview() {
    MotifTheme(darkTheme = false) {
        OnboardingContent(
            state = OnboardingUiState(step = OnboardingStep.THEMES, taste = previewTaste),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
