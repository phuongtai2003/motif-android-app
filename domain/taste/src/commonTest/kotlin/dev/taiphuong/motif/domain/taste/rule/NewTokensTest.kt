package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.taste.model.Feel
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val LARGEST_ROUNDING = 0.5

class NewTokensTest {
    private val seeds = 0 until 1_000
    private val palette = samplePresets.tones.single().palettes.single()
    private val glass = style("glassmorphism", radius = 16..36, space = 16..28)
    private val stylesOfTheBrief = listOf(
        glass,
        style("minimal", radius = 4..16, space = 20..32),
        style("brutalist", radius = 0..2, space = 12..24),
        style("playful", radius = 24..40, space = 16..28),
        style("editorial", radius = 0..6, space = 24..32),
        style("retro", radius = 4..12, space = 12..24),
        style("futuristic", radius = 8..20, space = 12..24),
    )

    @Test
    fun `radius and space stay in the range of the style and near the slider`() {
        stylesOfTheBrief.forEach { style ->
            listOf(0f, 0.25f, 0.5f, 1f).forEach { slider ->
                seeds.forEach { seed ->
                    val tokens = tokensOf(style = style, feel = Feel(sharpness = slider, density = slider), seed = seed)

                    listOf("radius", "space").forEach { assertNearSlider(style, it, slider, tokens) }
                }
            }
        }
    }

    @Test
    fun `radius takes every whole number that is at most 15 percent away from the slider`() {
        val radii = seeds.map { tokensOf(style = glass, seed = it)["radius"] }.toSet()

        assertEquals((23..29).map { TokenValue.Number(it) }.toSet<TokenValue?>(), radii)
    }

    @Test
    fun `a calm press is smooth and slow`() {
        assertPress(energy = 0.34f, ease = "smooth", millis = 400..600)
    }

    @Test
    fun `a press of medium energy is smooth and faster`() {
        assertPress(energy = 0.35f, ease = "smooth", millis = 200..350)
        assertPress(energy = 0.65f, ease = "smooth", millis = 200..350)
    }

    @Test
    fun `an energetic press is a spring with the duration of the template`() {
        assertPress(energy = 0.66f, ease = "spring", millis = 220..220)
    }

    @Test
    fun `only the tokens of the template get a value and the others follow the palette and the style`() {
        val withoutBlur = musicCard03.copy(tokens = musicCard03.tokens - "blur", prompt = "")
        val brutalist = samplePresets.styles.single()

        val tokens = tokensOf(withoutBlur, brutalist)

        assertEquals(withoutBlur.tokens.keys, tokens.keys)
        assertEquals<Map<String, TokenValue>>(palette.colors, tokens.filterKeys { it in palette.colors })
        assertEquals(TokenValue.Number(100), tokens["surfaceAlpha"])
        assertEquals(TokenValue.Option("mono"), tokens["font"])
    }

    private fun style(name: String, radius: IntRange, space: IntRange) = StylePreset(
        name = name,
        ranges = mapOf(
            "radius" to TokenSpec.Number(radius.first, radius.last),
            "space" to TokenSpec.Number(space.first, space.last),
        ),
    )

    private fun tokensOf(
        manifest: TemplateManifest = musicCard03,
        style: StylePreset = glass,
        feel: Feel = Feel(),
        seed: Int = 0,
    ): Map<String, TokenValue> = newTokens(manifest.tokens, style, palette, feel, Random(seed))

    private fun assertNearSlider(style: StylePreset, token: String, slider: Float, tokens: Map<String, TokenValue>) {
        val range = assertIs<TokenSpec.Number>(style.ranges[token])
        val value = assertIs<TokenValue.Number>(tokens[token]).value
        val width = range.max - range.min
        val distance = abs(value - (range.max - slider * width))

        assertTrue(value in range.min..range.max, "$token of ${style.name} is $value")
        assertTrue(distance <= 0.15 * width + LARGEST_ROUNDING, "$token of ${style.name} at $slider is $value")
    }

    private fun assertPress(energy: Float, ease: String, millis: IntRange) = seeds.forEach { seed ->
        val tokens = tokensOf(feel = Feel(energy = energy), seed = seed)

        assertEquals(TokenValue.Option(ease), tokens["pressEase"])
        assertTrue(assertIs<TokenValue.Number>(tokens["pressDuration"]).value in millis, "${tokens["pressDuration"]}")
    }
}
