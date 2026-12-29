package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PresetsJsonTest {
    private val validJson = """
        {
          "styles": { "retro": { "radius": [4, 12], "font": ["mono"] } },
          "tones": {
            "cool": [
              {
                "bg": "#EAF2F8", "surface": "#FFFFFF", "primary": "#1F6FB2", "accent": "#3BB7B0", "text": "#10222F"
              }
            ]
          }
        }
    """.trimIndent()

    private fun assertRejected(valid: String, broken: String, vararg expected: String) {
        assertContains(validJson, valid)
        val message = assertFailsWith<IllegalArgumentException> {
            parsePresets(validJson.replace(valid, broken))
        }.message.orEmpty()
        expected.forEach { assertContains(message, it) }
    }

    @Test
    fun `styles and tones are read`() {
        val retro = StylePreset(
            name = "retro",
            ranges = mapOf("radius" to TokenSpec.Number(4, 12), "font" to TokenSpec.Option(listOf("mono"))),
        )
        val coolPalette = Palette(
            mapOf(
                "bg" to TokenValue.Color("#EAF2F8"),
                "surface" to TokenValue.Color("#FFFFFF"),
                "primary" to TokenValue.Color("#1F6FB2"),
                "accent" to TokenValue.Color("#3BB7B0"),
                "text" to TokenValue.Color("#10222F"),
            ),
        )

        assertEquals(
            Presets(styles = listOf(retro), tones = listOf(TonePreset("cool", listOf(coolPalette)))),
            parsePresets(validJson),
        )
    }

    @Test
    fun `a missing part fails and is named`() {
        assertRejected("\"styles\":", "\"other\":", "styles")
        assertRejected("\"tones\":", "\"other\":", "tones")
    }

    @Test
    fun `a broken range fails and names the style and the token`() {
        listOf("[4]", "[4, 8, 12]", "[\"4\", 12]", "[4, 41]", "4").forEach { broken ->
            assertRejected("[4, 12]", broken, "retro", "radius")
        }
    }

    @Test
    fun `broken options fail and name the style and the token`() {
        listOf("[1, 2]", "[\"comic\"]", "[]").forEach { broken ->
            assertRejected("[\"mono\"]", broken, "retro", "font")
        }
    }

    @Test
    fun `an unknown token and a color in a style fail and are named`() {
        assertRejected("\"radius\"", "\"glow\"", "retro", "glow")
        assertRejected("\"radius\"", "\"bg\"", "retro", "bg")
    }

    @Test
    fun `a broken palette fails and names the tone`() {
        assertRejected("\"#10222F\"", "\"navy\"", "cool", "navy")
        assertRejected("\"text\"", "\"glow\"", "cool", "glow")
    }
}
