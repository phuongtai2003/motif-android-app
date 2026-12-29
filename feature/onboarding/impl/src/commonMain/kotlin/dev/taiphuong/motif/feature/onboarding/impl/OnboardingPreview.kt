package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.component.displayNames

private val previewPicks = Picks(listOf(Tag(TagKind.THEME, "music"), Tag(TagKind.THEME, "travel")))

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun OnboardingPreview() {
    MotifTheme(darkTheme = false) {
        OnboardingContent(
            state = OnboardingUiState(
                step = OnboardingStep.THEMES,
                taste = ShownTaste(
                    options = TasteOptions(themes = TagKind.THEME.displayNames.keys.toList()),
                    picks = previewPicks,
                ),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
