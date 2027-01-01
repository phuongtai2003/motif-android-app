package dev.taiphuong.motif.core.render.code.compose

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.code.BlocksCode
import dev.taiphuong.motif.core.render.code.CodeValues
import dev.taiphuong.motif.core.render.code.TemplatePieces
import dev.taiphuong.motif.core.render.code.codeValuesOf
import dev.taiphuong.motif.core.render.code.compose.templates.ctaButton
import dev.taiphuong.motif.core.render.code.compose.templates.musicCard
import dev.taiphuong.motif.core.render.code.compose.templates.sampler
import dev.taiphuong.motif.core.render.code.fontName
import dev.taiphuong.motif.core.render.code.guessNumberLines
import dev.taiphuong.motif.core.render.code.indented
import dev.taiphuong.motif.core.render.code.isBlurred
import dev.taiphuong.motif.core.render.code.namesIn
import dev.taiphuong.motif.core.render.code.placedPageOf
import dev.taiphuong.motif.core.render.code.templateValuesOf
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.math.roundToInt

private const val BLUR_LIBRARY = "dev.chrisbanes.haze:haze-blur:2.3.0"
private val composeTemplates: Map<String, TemplatePieces> = mapOf(
    "cta_button_01" to ctaButton,
    "music_card_03" to musicCard,
    "sampler_01" to sampler,
)

fun composeCodeOf(recipe: Recipe): ComposeCode {
    val arrangement = recipe.blocks ?: return codeOfTemplate(recipe)
    return codeOfBlocks(recipe, arrangement)
}

private fun codeOfBlocks(recipe: Recipe, arrangement: BlockArrangement): ComposeCode {
    val tokens = recipe.toDesignTokens()
    val size = pageSizeOf(arrangement.type)
    val placed = placedPageOf(arrangement, tokens)
    val hasPanels = placed.page.panels.isNotEmpty()
    val values = codeValuesOf(tokens, ComposeLanguage)
    val countNumberLines = guessNumberLines(recipe.fontName())
    val blocks = BlocksCode(arrangement, placed.page, ComposeLanguage, values) { block, isAloneInRow ->
        composePieceOf(block, isAloneInRow, countNumberLines)
    }
    val panelPieces = if (hasPanels) panelFunctions(tokens) else emptyList()
    return composeCode(
        recipe = recipe,
        values = values,
        letterSpacing = "0.sp",
        content = PageCode(arrangement.type, placed, tokens, blocks::callsOf).lines(),
        functions = panelPieces.map { values.putInto(it, isOnPanel = true) } + blocks.functions,
        previewSize = if (arrangement.type == ComponentType.SCREEN) {
            "widthDp = ${size.width.roundToInt()}, heightDp = ${size.height.roundToInt()}"
        } else {
            "widthDp = ${size.width.roundToInt()}"
        },
        isBlurred = hasPanels && tokens.isBlurred(),
    )
}

private fun codeOfTemplate(recipe: Recipe): ComposeCode {
    val tokens = recipe.toDesignTokens()
    val template = composeTemplates.getValue(recipe.template)
    val values = templateValuesOf(recipe, ComposeLanguage)
    return composeCode(
        recipe = recipe,
        values = values,
        letterSpacing = "0.5.sp",
        content = values.putInto(template.contentFor(tokens), isOnPanel = false).trim().lines(),
        functions = template.functionsFor(tokens).map { values.putInto(it, isOnPanel = false) },
        previewSize = "widthDp = 360, heightDp = 450",
        isBlurred = template.isBlurred(tokens),
    )
}

private fun composeCode(
    recipe: Recipe,
    values: CodeValues,
    letterSpacing: String,
    content: List<String>,
    functions: List<String>,
    previewSize: String,
    isBlurred: Boolean,
): ComposeCode {
    val parts = functions.joinToString("\n\n") { it.trim() }
    val name = functionNameOf(recipe.title, takenNames = importableNames + values.names + namesIn(parts))
    val design = designFunction(name, recipe.fontName(), letterSpacing, content)
    val code = listOf(design, parts, preview(name, previewSize)).joinToString("\n\n")
    val body = values.definitionsFor(code).joinToString("\n") + "\n\n" + code + "\n"
    return ComposeCode(library = BLUR_LIBRARY.takeIf { isBlurred }, imports = importsOf(body), body = body)
}

private fun designFunction(
    name: String,
    fontName: String,
    letterSpacing: String,
    content: List<String>,
): String = """
@Composable
fun $name(modifier: Modifier = Modifier) {
    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(
            fontFamily = FontFamily.$fontName,
            letterSpacing = $letterSpacing,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        ),
    ) {
${content.indented().indented().flatMap(::callInShortLines).joinToString("\n")}
    }
}
""".trim()

private fun preview(name: String, size: String): String = """
@Preview($size)
@Composable
private fun ${name}Preview() {
    $name()
}
""".trim()
