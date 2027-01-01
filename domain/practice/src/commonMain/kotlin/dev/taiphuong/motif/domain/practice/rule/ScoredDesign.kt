package dev.taiphuong.motif.domain.practice.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.PromptDetail
import dev.taiphuong.motif.domain.design.prompt.detailsOf
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.practice.model.Meaning
import dev.taiphuong.motif.domain.practice.model.ReadGuess
import dev.taiphuong.motif.domain.practice.words.colorsNamedBy

private const val SHARP_CORNERS_UP_TO = 4
private const val TIGHT_SPACE_UP_TO = 12
private const val COMFORTABLE_SPACE_UP_TO = 22
private const val THIN_BORDER_UP_TO = 2
private const val SOLID = 100
private const val CONTRAST_TO_BLACK_OF_DARK_BELOW = 1.88
private const val CONTRAST_TO_BLACK_OF_LIGHT_ABOVE = 12.3

private val tokensOfColors = mapOf(
    DetailKind.BACKGROUND to "bg",
    DetailKind.PANELS to "surface",
    DetailKind.MAIN_COLOR to "primary",
    DetailKind.SECOND_COLOR to "accent",
    DetailKind.TEXT_COLOR to "text",
)

internal class ScoredDesign(
    private val type: ComponentType,
    private val tokens: Map<String, TokenValue>,
    private val widget: WidgetKind?,
    val details: List<PromptDetail>,
) {
    fun detailsNamedIn(guess: ReadGuess): Set<PromptDetail> {
        val namedColors = colorsNamedBy(guess.colors, hexByKind())
        return details.filter { it.kind in namedColors || isNamedIn(guess.meanings, it) }.toSet()
    }

    private fun hexByKind(): Map<DetailKind, String> {
        val kinds = details.map { it.kind }
        return tokensOfColors.filterKeys { it in kinds }.mapValues { (_, token) -> hexOf(token) }
    }

    private fun isNamedIn(meanings: Set<Meaning>, detail: PromptDetail): Boolean = when (detail.kind) {
        DetailKind.TYPE -> Meaning.Type(type) in meanings
        DetailKind.BACKGROUND -> isBackgroundNamedIn(meanings)
        DetailKind.CORNERS -> corners() in meanings
        DetailKind.SPACE -> space() in meanings
        DetailKind.BORDER -> isBorderNamedIn(meanings)
        DetailKind.GLASS -> Meaning.SeeThrough in meanings
        DetailKind.FONT -> Meaning.Font((tokens.getValue("font") as TokenValue.Option).name) in meanings
        DetailKind.PART -> detail.block?.let { isBlockNamedIn(meanings, it) } == true
        else -> false
    }

    private fun isBlockNamedIn(meanings: Set<Meaning>, block: BlockKind): Boolean =
        Meaning.Block(block) in meanings ||
            (widget == WidgetKind.QUOTE && block == BlockKind.HEADING && Meaning.QuoteOfWidget in meanings)

    private fun isBackgroundNamedIn(meanings: Set<Meaning>): Boolean {
        val contrastToBlack = contrastRatio(hexOf("bg"), "#000000")
        return (Meaning.Dark in meanings && contrastToBlack < CONTRAST_TO_BLACK_OF_DARK_BELOW) ||
            (Meaning.LightPage in meanings && contrastToBlack > CONTRAST_TO_BLACK_OF_LIGHT_ABOVE)
    }

    private fun isBorderNamedIn(meanings: Set<Meaning>): Boolean {
        val borders = meanings.filterIsInstance<Meaning.Border>()
        return when {
            Meaning.Border.NONE in borders -> false
            tokens.numberOf("borderWidth") > THIN_BORDER_UP_TO -> Meaning.Border.THICK in borders
            else -> Meaning.Border.THIN in borders || borders == listOf(Meaning.Border.ANY)
        }
    }

    private fun corners(): Meaning =
        if (tokens.numberOf("radius") <= SHARP_CORNERS_UP_TO) Meaning.Corners.SHARP else Meaning.Corners.ROUND

    private fun space(): Meaning {
        val space = tokens.numberOf("space")
        return when {
            space <= TIGHT_SPACE_UP_TO -> Meaning.Space.TIGHT
            space <= COMFORTABLE_SPACE_UP_TO -> Meaning.Space.COMFORTABLE
            else -> Meaning.Space.AIRY
        }
    }

    private fun hexOf(token: String): String = (tokens.getValue(token) as TokenValue.Color).hex
}

internal fun scoredDesignOf(
    recipe: Recipe,
    manifest: TemplateManifest,
    wording: Map<String, TokenWording>,
): ScoredDesign {
    val tokens = recipe.resolved(manifest).tokens
    val visibleTokens = manifest.tokens.filterKeys { isVisible(it, tokens) }
    val visibleDetails = detailsOf(recipe, manifest.copy(tokens = visibleTokens, prompt = ""), wording)
    val type = visibleDetails.first { it.kind == DetailKind.TYPE }.text
    val details = visibleDetails.filter { it.kind != DetailKind.PART || (it.block != null && it.text != type) }
    return ScoredDesign(manifest.type, tokens, recipe.blocks?.widget, details)
}

private fun isVisible(token: String, tokens: Map<String, TokenValue>): Boolean = when (token) {
    "blur", "pressEase", "pressDuration" -> false
    "borderWidth" -> tokens.numberOf(token) > 0
    "surfaceAlpha" -> tokens.numberOf(token) < SOLID
    else -> true
}

private fun Map<String, TokenValue>.numberOf(token: String): Int = (getValue(token) as TokenValue.Number).value
