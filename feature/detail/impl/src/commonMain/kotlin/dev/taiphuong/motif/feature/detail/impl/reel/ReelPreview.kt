package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.ui.previewDesigns
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.TemplateManifest

private val previewCell = previewDesigns.first()
private val previewRecipe = previewCell.recipe.copy(title = previewCell.title, tags = listOf("glassmorphism", "cool"))

private val previewDesign = ReelDesign(
    design = Design(previewCell.id, previewRecipe, isSaved = previewCell.isSaved),
    manifest = TemplateManifest(
        id = previewRecipe.template,
        type = previewCell.type,
        component = "music player card",
        styles = previewRecipe.tags,
        slots = emptyMap(),
        tokens = previewRecipe.tokens,
        prompt = "",
        responsivePrompt = "",
        vaguePrompt = "",
    ),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun ReelPreview() {
    MotifTheme(darkTheme = false) {
        ReelContent(
            state = ReelUiState(ids = listOf(previewCell.id), designs = mapOf(previewCell.id to previewDesign)),
            snackbarHostState = remember { SnackbarHostState() },
            showsBack = true,
            onIntent = {},
        )
    }
}
