package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.ui.previewDesigns
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.rule.compilePrompt

private val previewCell = previewDesigns.first()
private val previewRecipe = previewCell.recipe.copy(title = previewCell.title)

private val previewManifest = TemplateManifest(
    id = previewRecipe.template,
    type = ComponentType.CARD,
    component = "music player card",
    styles = previewRecipe.tags,
    slots = emptyMap(),
    tokens = previewRecipe.tokens,
    prompt = "Design a music player card on a {bg} background with a {primary} play button.",
    responsivePrompt = "Keep the card centered on larger screens.",
    vaguePrompt = "Design a music player card.",
)

private val colorWording = TokenWording(unit = "", phrases = listOf(TokenPhrase("{name} ({value})")))

private val previewState = DetailUiState(
    design = Design(previewCell.id, previewRecipe, isSaved = true),
    recipe = previewRecipe,
    manifest = previewManifest,
    swatches = previewRecipe.distinctColors(),
    prompt = compilePrompt(
        recipe = previewRecipe,
        manifest = previewManifest,
        wording = mapOf("bg" to colorWording, "primary" to colorWording),
        includeScreenSizes = true,
    ),
    isLoading = false,
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun DetailPreview() {
    MotifTheme(darkTheme = false) {
        DetailContent(
            state = previewState,
            snackbarHostState = remember { SnackbarHostState() },
            showsBack = true,
            tabletopFold = null,
            onIntent = {},
        )
    }
}
