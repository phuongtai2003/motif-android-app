package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.generation.arrange.colorNames
import dev.taiphuong.motif.domain.generation.arrange.hexColor

private const val COLORS_KEY = "colors"

internal val limits = mapOf("radius" to 0..40, "space" to 12..32, "borderWidth" to 0..4)
internal val remixedTokens = colorNames + "font" + limits.keys

private val tokensByKey = mapOf(
    "background" to "bg",
    "panels" to "surface",
    "buttons" to "primary",
    "second color" to "accent",
    "second_color" to "accent",
    "text" to "text",
    "corners" to "radius",
    "space" to "space",
    "border" to "borderWidth",
    "font" to "font",
)

private val startingNumber = Regex("^\\d+")
private val word = Regex("[\\p{L}\\p{N}]+")

private val wordsOfShape = setOf(
    "corner", "corners", "round", "rounder", "rounded", "sharp", "sharper", "space", "spacing", "airy",
    "airier", "tight", "tighter", "padding", "border", "borders", "outline", "outlines", "line", "lines",
    "font", "serif", "sans", "mono", "monospace", "letter", "letters", "typeface",
)

private val helperWords = setOf(
    "a", "an", "the", "and", "or", "with", "without", "no", "more", "less", "much", "very", "slightly", "bit",
    "little", "use", "make", "it", "all", "big", "bigger", "small", "smaller", "large", "larger", "thick",
    "thicker", "thin", "thinner", "wide", "wider", "bolder",
)

internal fun readRemixReply(reply: String, wish: String, today: Map<String, TokenValue>): Map<String, TokenValue> {
    val valuesByKey = reply.lines().filter { ':' in it }
        .map { it.substringBefore(':').trim().lowercase() to it.substringAfter(':').trim() }
        .distinctBy { (key, _) -> key }
        .toMap()
    val singleValues = valuesByKey.mapNotNull { (key, text) ->
        tokensByKey[key]?.let { token -> valueOf(token, text, today)?.let { token to it } }
    }
    val values = fiveColorsIn(valuesByKey[COLORS_KEY].orEmpty()) + singleValues
    return if (isOnlyAboutShape(wish)) values - colorNames.toSet() else values
}

private fun isOnlyAboutShape(wish: String): Boolean {
    val words = word.findAll(wish.lowercase()).map { it.value }.toList()
    val isTheme = words == listOf("space")
    return !isTheme && words.any { it in wordsOfShape } && words.all { it in wordsOfShape || it in helperWords }
}

private fun fiveColorsIn(text: String): Map<String, TokenValue> {
    val colors = colorsIn(text)
    return if (colors.size < colorNames.size) emptyMap() else colorNames.zip(colors).toMap()
}

private fun colorsIn(text: String): List<TokenValue.Color> =
    hexColor.findAll(text).map { TokenValue.Color(it.value.uppercase()) }.toList()

private fun valueOf(token: String, text: String, today: Map<String, TokenValue>): TokenValue? =
    when (val spec = sharedTokens.getValue(token)) {
        TokenSpec.Color -> colorsIn(text).firstOrNull()

        is TokenSpec.Number -> startingNumber.find(text)?.value?.toIntOrNull()
            ?.let { TokenValue.Number(it.coerceIn(limitsOf(token, today))) }

        is TokenSpec.Option -> spec.options.find { text.startsWith(it, ignoreCase = true) }?.let(TokenValue::Option)
    }

private fun limitsOf(token: String, today: Map<String, TokenValue>): IntRange {
    val range = limits.getValue(token)
    val valueOfToday = today[token] as? TokenValue.Number ?: return range
    return minOf(range.first, valueOfToday.value)..range.last
}
