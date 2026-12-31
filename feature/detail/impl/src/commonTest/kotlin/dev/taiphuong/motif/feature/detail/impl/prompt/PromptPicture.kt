package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.detail.impl.musicCardState

@Composable
internal fun PromptPicture(darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            PromptContent(state = PromptUiState(prompt = musicCardState.prompt, isLoading = false), onIntent = {})
        }
    }
}
