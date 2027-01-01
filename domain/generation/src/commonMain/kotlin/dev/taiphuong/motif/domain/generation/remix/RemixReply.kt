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
private val wordsOfShape = Regex(
    "\\b(corners?|round(er|ed)?|sharp(er)?|spac(e|ing)|air(y|ier)|tight(er)?|padding|borders?|outlines?|lines?|" +
        "font|serif|sans|mono|monospace|letters?|typeface)\\b",
    RegexOption.IGNORE_CASE,
)
private val wordsOfColor = Regex(
    "\\b(colou?rs?|background|dark(er)?|light(er)?|red|green|blue|pink|yellow|orange|purple|violet|white|black|" +
        "gr[ae]y|brown|teal|warm(er)?|cool(er)?)\\b",
    RegexOption.IGNORE_CASE,
)

internal fun readRemixReply(reply: String, wish: String): Map<String, TokenValue> {
    val valuesByKey = reply.lines().filter { ':' in it }
        .map { it.substringBefore(':').trim().lowercase() to it.substringAfter(':').trim() }
        .distinctBy { (key, _) -> key }
        .toMap()
    val singleValues = valuesByKey.mapNotNull { (key, text) ->
        tokensByKey[key]?.let { token -> valueOf(token, text)?.let { token to it } }
    }
    val values = fiveColorsIn(valuesByKey[COLORS_KEY].orEmpty()) + singleValues
    return if (isOnlyAboutShape(wish)) values - colorNames.toSet() else values
}

private fun isOnlyAboutShape(wish: String): Boolean = wordsOfShape in wish && wordsOfColor !in wish

private fun fiveColorsIn(text: String): Map<String, TokenValue> {
    val colors = colorsIn(text)
    return if (colors.size < colorNames.size) emptyMap() else colorNames.zip(colors).toMap()
}

private fun colorsIn(text: String): List<TokenValue.Color> =
    hexColor.findAll(text).map { TokenValue.Color(it.value.uppercase()) }.toList()

private fun valueOf(token: String, text: String): TokenValue? = when (val spec = sharedTokens.getValue(token)) {
    TokenSpec.Color -> colorsIn(text).firstOrNull()

    is TokenSpec.Number -> startingNumber.find(text)?.value?.toIntOrNull()
        ?.let { TokenValue.Number(it.coerceIn(limits.getValue(token))) }

    is TokenSpec.Option -> TokenValue.Option(text.lowercase()).takeIf(spec::accepts)
}
