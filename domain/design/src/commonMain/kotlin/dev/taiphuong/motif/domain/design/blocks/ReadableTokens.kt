package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.BLACK
import dev.taiphuong.motif.domain.design.rule.MIN_TEXT_CONTRAST
import dev.taiphuong.motif.domain.design.rule.NEAR_BLACK
import dev.taiphuong.motif.domain.design.rule.NEAR_WHITE
import dev.taiphuong.motif.domain.design.rule.WHITE
import dev.taiphuong.motif.domain.design.rule.blendColors
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.rule.strongestTextColor

const val CLEAR_TEXT_CONTRAST = 9.0
private const val LOWEST_CONTRAST_OF_SHAPES = 1.9

internal val textColors = listOf(NEAR_BLACK, NEAR_WHITE, BLACK, WHITE)

fun readableTokens(
    tokens: Map<String, TokenValue>,
    contrast: Double = MIN_TEXT_CONTRAST,
): Map<String, TokenValue> {
    val text = tokens["text"] as? TokenValue.Color ?: return tokens
    val givenPage = tokens["bg"] as? TokenValue.Color ?: return tokens
    val page = readablePage(givenPage.hex, contrast)
    val onPage = tokens + ("bg" to TokenValue.Color(page))
    val panel = colorBehindText(onPage) ?: return onPage
    if (isReadable(text.hex, contrast, page, panel)) return onPage
    val readableText = textColors.firstOrNull { isReadable(it, contrast, page, panel) }
    if (readableText != null) return onPage + ("text" to TokenValue.Color(readableText))
    val textForPage = strongestTextColor(page)
    return withPanelNearPage(onPage, page, textForPage, contrast) + ("text" to TokenValue.Color(textForPage))
}

fun withVisiblePrimary(tokens: Map<String, TokenValue>): Map<String, TokenValue> {
    val primary = tokens["primary"] as? TokenValue.Color ?: return tokens
    val text = tokens["text"] as? TokenValue.Color ?: return tokens
    val page = tokens["bg"] as? TokenValue.Color ?: return tokens
    val panel = colorBehindText(tokens) ?: return tokens
    val visiblePrimary = (10 downTo 0)
        .map { tenths -> blendColors(primary.hex, text.hex, tenths / 10.0) }
        .firstOrNull { color -> listOf(page.hex, panel).all { contrastRatio(color, it) >= LOWEST_CONTRAST_OF_SHAPES } }
    return tokens + ("primary" to TokenValue.Color(visiblePrimary ?: text.hex))
}

private fun isReadable(text: String, contrast: Double, vararg backgrounds: String): Boolean =
    backgrounds.all { contrastRatio(text, it) >= contrast }

private fun readablePage(page: String, contrast: Double): String {
    val text = strongestTextColor(page)
    if (isReadable(text, contrast, page)) return page
    val awayFromText = if (text == NEAR_BLACK || text == BLACK) WHITE else BLACK
    return (19 downTo 0)
        .map { twentieths -> blendColors(page, awayFromText, twentieths / 20.0) }
        .first { isReadable(strongestTextColor(it), contrast, it) }
}

private fun withPanelNearPage(
    tokens: Map<String, TokenValue>,
    page: String,
    text: String,
    contrast: Double,
): Map<String, TokenValue> {
    val surface = tokens["surface"] as? TokenValue.Color ?: return tokens
    return (9 downTo 0)
        .map { tenths -> tokens + ("surface" to TokenValue.Color(blendColors(surface.hex, page, tenths / 10.0))) }
        .first { nearer -> isReadable(text, contrast, colorBehindText(nearer) ?: page) }
}
