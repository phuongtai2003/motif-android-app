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

private const val LOWEST_CONTRAST_OF_SHAPES = 1.9

internal val textColors = listOf(NEAR_BLACK, NEAR_WHITE, BLACK, WHITE)

fun readableTokens(tokens: Map<String, TokenValue>): Map<String, TokenValue> {
    val text = tokens["text"] as? TokenValue.Color ?: return tokens
    val page = tokens["bg"] as? TokenValue.Color ?: return tokens
    val panel = colorBehindText(tokens) ?: return tokens
    if (isReadable(text.hex, page.hex, panel)) return tokens
    val readableText = textColors.firstOrNull { isReadable(it, page.hex, panel) }
    if (readableText != null) return tokens + ("text" to TokenValue.Color(readableText))
    val textForPage = strongestTextColor(page.hex)
    return withPanelNearPage(tokens, page.hex, textForPage) + ("text" to TokenValue.Color(textForPage))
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

private fun isReadable(text: String, vararg backgrounds: String): Boolean =
    backgrounds.all { contrastRatio(text, it) >= MIN_TEXT_CONTRAST }

private fun withPanelNearPage(tokens: Map<String, TokenValue>, page: String, text: String): Map<String, TokenValue> {
    val surface = tokens["surface"] as? TokenValue.Color ?: return tokens
    return (9 downTo 0)
        .map { tenths -> tokens + ("surface" to TokenValue.Color(blendColors(surface.hex, page, tenths / 10.0))) }
        .first { nearer -> isReadable(text, colorBehindText(nearer) ?: page) }
}
