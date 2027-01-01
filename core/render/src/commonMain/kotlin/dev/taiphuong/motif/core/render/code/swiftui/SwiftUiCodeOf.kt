package dev.taiphuong.motif.core.render.code.swiftui

import dev.taiphuong.motif.core.render.code.BlocksCode
import dev.taiphuong.motif.core.render.code.CodeValues
import dev.taiphuong.motif.core.render.code.TemplatePieces
import dev.taiphuong.motif.core.render.code.codeValuesOf
import dev.taiphuong.motif.core.render.code.fontName
import dev.taiphuong.motif.core.render.code.guessNumberLines
import dev.taiphuong.motif.core.render.code.indented
import dev.taiphuong.motif.core.render.code.placedPageOf
import dev.taiphuong.motif.core.render.code.swiftui.templates.ctaButton
import dev.taiphuong.motif.core.render.code.swiftui.templates.musicCard
import dev.taiphuong.motif.core.render.code.swiftui.templates.sampler
import dev.taiphuong.motif.core.render.code.templateValuesOf
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.model.Recipe

private const val USE_OF_TEXT_STYLE = ".style(size:"
private val swiftUiTemplates: Map<String, TemplatePieces> = mapOf(
    "cta_button_01" to ctaButton,
    "music_card_03" to musicCard,
    "sampler_01" to sampler,
)

fun swiftUiCodeOf(recipe: Recipe): String {
    val arrangement = recipe.blocks ?: return codeOfTemplate(recipe)
    return codeOfBlocks(recipe, arrangement)
}

private fun codeOfBlocks(recipe: Recipe, arrangement: BlockArrangement): String {
    val tokens = recipe.toDesignTokens()
    val placed = placedPageOf(arrangement, tokens)
    val values = codeValuesOf(tokens, SwiftUiLanguage)
    val countNumberLines = guessNumberLines(recipe.fontName())
    val blocks = BlocksCode(arrangement, placed.page, SwiftUiLanguage, values) { block, isAloneInRow ->
        swiftUiPieceOf(block, isAloneInRow, countNumberLines)
    }
    val panel = if (placed.page.panels.isEmpty()) emptyList() else listOf(panelPiece(tokens))
    return swiftUiCode(
        recipe = recipe,
        values = values,
        content = SwiftUiPage(arrangement.type, placed, tokens, blocks::callsOf).lines(),
        pieces = panel.map { values.putInto(it, isOnPanel = true) } + blocks.functions,
    )
}

private fun codeOfTemplate(recipe: Recipe): String {
    val tokens = recipe.toDesignTokens()
    val template = swiftUiTemplates.getValue(recipe.template)
    val values = templateValuesOf(recipe, SwiftUiLanguage)
    return swiftUiCode(
        recipe = recipe,
        values = values,
        content = values.putInto(template.contentFor(tokens), isOnPanel = false).trim().lines(),
        pieces = template.functionsFor(tokens).map { values.putInto(it, isOnPanel = false) },
    )
}

private fun swiftUiCode(recipe: Recipe, values: CodeValues, content: List<String>, pieces: List<String>): String {
    val name = viewNameOf(recipe.title)
    val views = listOf(designView(name, content)) + pieces
    val textStyle = listOf(textStyle(recipe.fontName())).filter { views.any { view -> USE_OF_TEXT_STYLE in view } }
    val code = (views + textStyle + colorFromHex + preview(name)).joinToString("\n\n") { it.trim() }
    return listOf("import SwiftUI", values.definitionsFor(code).joinToString("\n"), code).joinToString("\n\n") + "\n"
}

private fun designView(name: String, content: List<String>): String = """
struct $name: View {
    var body: some View {
${content.indented().indented().flatMap(::inShortLines).joinToString("\n")}
    }
}
"""

private fun preview(name: String): String = """
#Preview {
    $name()
}
"""
