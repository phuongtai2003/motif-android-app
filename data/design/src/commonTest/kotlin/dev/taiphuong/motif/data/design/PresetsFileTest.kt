package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parsePresets
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.blendColors
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val MIN_TEXT_CONTRAST = 4.5
private const val PALETTES_IN_A_TONE = 3

class PresetsFileTest {
    private val presets by lazy { parsePresets(PRESETS_JSON) }

    @Test
    fun `the file has the styles and tones of the brief`() {
        assertEquals(
            listOf("glassmorphism", "minimal", "brutalist", "playful", "editorial", "retro", "futuristic"),
            presets.styles.map { it.name },
        )
        assertEquals(
            listOf("warm", "cool", "earthy", "pastel", "neon", "mono", "midnight"),
            presets.tones.map { it.name },
        )
    }

    @Test
    fun `glassmorphism has the ranges of the brief`() {
        val expected = StylePreset(
            name = "glassmorphism",
            ranges = mapOf(
                "surfaceAlpha" to TokenSpec.Number(8, 25),
                "blur" to TokenSpec.Number(16, 32),
                "radius" to TokenSpec.Number(16, 36),
                "borderWidth" to TokenSpec.Number(0, 1),
                "space" to TokenSpec.Number(16, 28),
                "font" to TokenSpec.Option(listOf("sans")),
            ),
        )

        assertEquals(expected, presets.styles.single { it.name == "glassmorphism" })
    }

    @Test
    fun `neon has the colors of the brief`() {
        val palette = Palette(
            mapOf(
                "bg" to TokenValue.Color("#0B0B14"),
                "surface" to TokenValue.Color("#16162A"),
                "primary" to TokenValue.Color("#39FF88"),
                "accent" to TokenValue.Color("#FF3DCB"),
                "text" to TokenValue.Color("#F5F7FF"),
            ),
        )

        assertEquals(palette, presets.tones.single { it.name == "neon" }.palettes.first())
    }

    @Test
    fun `each tone has 3 palettes and no two of the file are the same`() {
        presets.tones.forEach { tone -> assertEquals(PALETTES_IN_A_TONE, tone.palettes.size, tone.name) }

        val palettes = presets.tones.flatMap { it.palettes }
        assertEquals(palettes.distinct(), palettes)
    }

    @Test
    fun `the text of every palette can be read with every style`() {
        presets.styles.forEach { style ->
            val opacity = assertIs<TokenSpec.Number>(style.ranges["surfaceAlpha"], style.name)
            presets.tones.forEach { tone ->
                tone.palettes.forEach { palette ->
                    listOf(opacity.min, opacity.max).forEach { percent ->
                        val contrast = textContrast(palette, percent)
                        assertTrue(contrast >= MIN_TEXT_CONTRAST, "${style.name}, ${tone.name}, $percent%: $contrast")
                    }
                }
            }
        }
    }

    private fun textContrast(palette: Palette, surfaceOpacityPercent: Int): Double {
        fun hex(token: String) = palette.colors.getValue(token).hex
        val behindText = blendColors(hex("surface"), hex("bg"), surfaceOpacityPercent / 100.0)
        return contrastRatio(hex("text"), behindText)
    }
}
