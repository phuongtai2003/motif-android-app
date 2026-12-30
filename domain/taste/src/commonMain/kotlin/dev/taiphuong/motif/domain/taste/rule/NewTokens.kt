package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.newValue
import dev.taiphuong.motif.domain.design.rule.rangeOf
import dev.taiphuong.motif.domain.taste.model.Feel
import kotlin.math.roundToInt
import kotlin.random.Random

private const val LARGEST_SHIFT = 0.15
private const val LEAST_MEDIUM_ENERGY = 0.35f
private const val MOST_MEDIUM_ENERGY = 0.65f
private val calmPressMillis = 400..600
private val mediumPressMillis = 200..350

internal fun newTokens(
    manifest: TemplateManifest,
    style: StylePreset,
    palette: Palette,
    feel: Feel,
    random: Random,
): Map<String, TokenValue> = manifest.tokens.mapValues { (token, valueOfTemplate) ->
    val randomOfToken = Random(random.nextInt())
    when (token) {
        "radius" -> valueNearSlider(style.rangeOf(token), feel.sharpness, randomOfToken)
        "space" -> valueNearSlider(style.rangeOf(token), feel.density, randomOfToken)
        "pressEase" -> pressEase(feel.energy)
        "pressDuration" -> pressDuration(feel.energy, valueOfTemplate, randomOfToken)
        else -> newValue(token, style, palette, randomOfToken)
    }
}

private fun valueNearSlider(range: TokenSpec, slider: Float, random: Random): TokenValue {
    require(range is TokenSpec.Number) { "A slider moves a number, not $range." }
    val width = range.max - range.min
    val shift = random.nextDouble(-LARGEST_SHIFT, LARGEST_SHIFT)
    val value = range.max - (slider + shift) * width
    return TokenValue.Number(value.coerceIn(range.min.toDouble(), range.max.toDouble()).roundToInt())
}

private fun pressEase(energy: Float): TokenValue =
    TokenValue.Option(if (energy > MOST_MEDIUM_ENERGY) "spring" else "smooth")

private fun pressDuration(energy: Float, valueOfTemplate: TokenValue, random: Random): TokenValue = when {
    energy < LEAST_MEDIUM_ENERGY -> TokenValue.Number(calmPressMillis.random(random))
    energy <= MOST_MEDIUM_ENERGY -> TokenValue.Number(mediumPressMillis.random(random))
    else -> valueOfTemplate
}
