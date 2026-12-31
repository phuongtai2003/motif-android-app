package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.isHexColor
import kotlin.math.pow
import kotlin.math.roundToInt

const val NEAR_BLACK = "#111111"
const val NEAR_WHITE = "#F5F5F5"
const val STRONGEST_ACCENT_SHAPE_OPACITY = 0.7
internal const val BLACK = "#000000"
internal const val WHITE = "#FFFFFF"

fun contrastRatio(first: String, second: String): Double {
    val a = luminance(first)
    val b = luminance(second)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}

fun blendColors(top: String, bottom: String, topAlpha: Double): String {
    val alpha = topAlpha.coerceIn(0.0, 1.0)
    val mixed = channels(top).zip(channels(bottom)) { t, b -> (t * alpha + b * (1 - alpha)).roundToInt() }
    return "#" + mixed.joinToString("") { it.toString(16).padStart(2, '0').uppercase() }
}

fun readableTextColor(background: String): String =
    if (contrastRatio(NEAR_BLACK, background) >= contrastRatio(NEAR_WHITE, background)) NEAR_BLACK else NEAR_WHITE

fun strongestTextColor(background: String): String =
    listOf(readableTextColor(background), BLACK, WHITE).first { contrastRatio(it, background) >= MIN_TEXT_CONTRAST }

fun colorBehindText(tokens: Map<String, TokenValue>): String? {
    val background = tokens["bg"] as? TokenValue.Color ?: return null
    val surface = tokens["surface"] as? TokenValue.Color ?: return background.hex
    val opacityPercent = tokens["surfaceAlpha"] as? TokenValue.Number ?: return background.hex
    return blendColors(surface.hex, background.hex, opacityPercent.value / 100.0)
}

fun softenAccentBehindText(tokens: Map<String, TokenValue>): Map<String, TokenValue> {
    val text = tokens["text"] as? TokenValue.Color ?: return tokens
    val background = tokens["bg"] as? TokenValue.Color ?: return tokens
    val surface = tokens["surface"] as? TokenValue.Color ?: return tokens
    val opacityPercent = tokens["surfaceAlpha"] as? TokenValue.Number ?: return tokens
    val accent = tokens["accent"] as? TokenValue.Color ?: return tokens
    val softAccents = (10 downTo 0).map { tenths -> blendColors(accent.hex, background.hex, tenths / 10.0) }
    val readableAccent = softAccents.firstOrNull { softAccent ->
        val shape = blendColors(softAccent, background.hex, STRONGEST_ACCENT_SHAPE_OPACITY)
        val behindText = blendColors(surface.hex, shape, opacityPercent.value / 100.0)
        contrastRatio(text.hex, behindText) >= MIN_TEXT_CONTRAST
    }
    return tokens + ("accent" to TokenValue.Color(readableAccent ?: background.hex))
}

internal fun channels(hex: String): List<Int> {
    require(isHexColor(hex)) { "A color is #RRGGBB, not \"$hex\"." }
    return listOf(1, 3, 5).map { hex.substring(it, it + 2).toInt(16) }
}

internal fun linearChannels(hex: String): List<Double> = channels(hex).map { value ->
    val c = value / 255.0
    if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
}

private fun luminance(hex: String): Double {
    val (r, g, b) = linearChannels(hex)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}
