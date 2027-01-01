package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.ui.previewDesigns
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.VersionKind
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.generation.remix.RemixWish
import kotlin.time.Clock
import kotlin.time.Instant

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
)

private val previewVersions = listOf(
    DesignVersion(Design(previewCell.id, previewRecipe, isSaved = true), VersionKind.First),
    DesignVersion(previewDesigns[2].let { Design(it.id, it.recipe) }, VersionKind.Remix(RemixWish.DARKER.words)),
)

private val previewLines = """
    progress: 50 | Step 3 of 6 | 18 min left
    art: 🍜
    title: Rest the eggs in ice water
    > text: Two minutes are enough. The shell comes off in one piece, and the yolk stays soft.
    > stepper: Eggs | 4
    button: Next step
""".trimIndent()

private val previewBlocks = checkNotNull(readBlocks(previewLines, ComponentType.SCREEN))

private val previewBlocksRecipe = Recipe(
    template = ARRANGED_TEMPLATE,
    title = "Broth Buddy",
    slots = emptyMap(),
    tokens = emptyMap(),
    tags = listOf("playful", "warm"),
    blocks = previewBlocks,
)

private val previewWidgetRecipe = previewBlocksRecipe.copy(
    title = "Strawberry O'Clock",
    blocks = readWidget("art: 🍓\nlabel: Strawberry o'clock", WidgetKind.CLOCK),
)

private val previewClock = object : Clock {
    override fun now(): Instant = Instant.parse("2027-05-14T12:00:00Z")
}

private fun previewWording(name: String, value: TokenValue): TokenWording {
    val option = (value as? TokenValue.Option)?.name
    return TokenWording(unit = "", phrases = listOf(TokenPhrase("$name {value}", max = Int.MAX_VALUE, option = option)))
}

private fun previewStateOf(recipe: Recipe, manifest: TemplateManifest): DetailUiState {
    val resolvedRecipe = recipe.resolved(manifest)
    return DetailUiState(
        design = Design(previewCell.id, recipe, isSaved = true),
        recipe = resolvedRecipe,
        manifest = manifest,
        swatches = resolvedRecipe.colorsShownBy(manifest),
        prompt = compilePrompt(
            recipe = resolvedRecipe,
            manifest = manifest,
            wording = manifest.tokens.mapValues { (name, value) -> previewWording(name, value) },
            includeScreenSizes = true,
        ),
        isLoading = false,
        remix = RemixUiState(hasModel = true),
    )
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun DetailPreview() = PreviewOf(
    previewStateOf(previewRecipe, previewManifest).copy(versions = previewVersions),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun DetailWithBlocksPreview() =
    PreviewOf(previewStateOf(previewBlocksRecipe, previewBlocks.toManifest(previewBlocksRecipe.title)))

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun DetailWithWidgetPreview() = CompositionLocalProvider(LocalClock provides previewClock) {
    val manifest = checkNotNull(previewWidgetRecipe.blocks).toManifest(previewWidgetRecipe.title)
    PreviewOf(previewStateOf(previewWidgetRecipe, manifest))
}

@Composable
private fun PreviewOf(state: DetailUiState) {
    MotifTheme(darkTheme = false) {
        DetailContent(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            tabletopFold = null,
            onIntent = {},
        )
    }
}
