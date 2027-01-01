package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.testing.fixture.sampleClock
import dev.taiphuong.motif.feature.detail.impl.DetailUiState
import dev.taiphuong.motif.feature.detail.impl.musicCardState

@Composable
internal fun PromptPicture(
    darkTheme: Boolean,
    state: PromptUiState = sheetStateOf(musicCardState),
) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            CompositionLocalProvider(LocalClock provides sampleClock) {
                PromptContent(state = state, onIntent = {})
            }
        }
    }
}

internal fun sheetStateOf(state: DetailUiState) = PromptUiState(
    prompt = state.prompt,
    isLoading = false,
    vague = state.vague,
    otherDesigns = state.otherDesigns,
    view = state.promptView,
    recipe = state.recipe,
)
