package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.PromptSegment

private val previewState = PromptUiState(
    prompt = CompiledPrompt(
        listOf(
            PromptSegment.Plain("Design a music player card on a "),
            PromptSegment.Phrase("dark blue (#1B1740)", token = "bg"),
            PromptSegment.Plain(" background with a "),
            PromptSegment.Phrase("purple (#6C5CE7)", token = "primary"),
            PromptSegment.Plain(" play button."),
        ),
    ),
    isLoading = false,
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun PromptPreview() {
    MotifTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            PromptContent(state = previewState, onIntent = {})
        }
    }
}
