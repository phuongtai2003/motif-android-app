package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.ui.previewDesigns
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.PromptSegment
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.PromptDetail
import dev.taiphuong.motif.domain.design.prompt.VaguePrompt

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
    recipe = previewDesigns.first().recipe,
    isLoading = false,
)

private val vaguePreviewState = previewState.copy(
    vague = VaguePrompt(
        text = "Design a nice playful card called “Tidal Glass”.",
        leftOpen = listOf(
            PromptDetail(DetailKind.BACKGROUND, "dark blue background"),
            PromptDetail(DetailKind.MAIN_COLOR, "purple main color"),
            PromptDetail(DetailKind.CORNERS, "very rounded corners"),
            PromptDetail(DetailKind.FONT, "clean sans-serif font"),
            PromptDetail(DetailKind.PART, "music player card"),
        ),
    ),
    otherDesigns = previewDesigns.take(3).map { it.recipe },
    view = PromptView.VAGUE,
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun PromptPreview() = PreviewOf(previewState)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun VaguePromptPreview() = PreviewOf(vaguePreviewState)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun ComposeCodePreview() = PreviewOf(previewState.copy(view = PromptView.COMPOSE))

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun SwiftUiCodePreview() = PreviewOf(previewState.copy(view = PromptView.SWIFT_UI))

@Composable
private fun PreviewOf(state: PromptUiState) {
    MotifTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            PromptContent(state = state, onIntent = {})
        }
    }
}
