package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BenchmarkCasesTest {
    private val briefStyles =
        setOf("glassmorphism", "minimal", "brutalist", "playful", "editorial", "retro", "futuristic")
    private val briefTones = setOf("warm", "cool", "earthy", "pastel", "neon", "mono", "midnight")

    @Test
    fun `there are 10 different requests for the music player card`() {
        assertEquals(BENCHMARK_CASE_COUNT, benchmarkCases.size)
        assertEquals(BENCHMARK_CASE_COUNT, benchmarkCases.toSet().size)
        assertTrue(benchmarkCases.all { it.component == "music player card" })
    }

    @Test
    fun `styles and tones use the names of brief 6_8`() {
        benchmarkCases.forEach { case ->
            assertTrue(case.styles.all { it in briefStyles }, "${case.styles}")
            assertTrue(case.tone in briefTones, case.tone)
        }
    }

    @Test
    fun `the manifest matches brief 6_4`() {
        assertEquals("music_card_03", musicCard03.id)
        assertEquals("music player card", musicCard03.component)
        assertEquals(listOf("glassmorphism", "calm"), musicCard03.styles)
        assertEquals(
            mapOf("title" to SlotSpec(24, "Midnight Player"), "subtitle" to SlotSpec(32, "Low Tide Radio")),
            musicCard03.slots,
        )
        assertEquals(
            mapOf(
                "bg" to TokenValue.Color("#1B1740"),
                "surface" to TokenValue.Color("#FFFFFF"),
                "surfaceAlpha" to TokenValue.Number(14),
                "primary" to TokenValue.Color("#6C5CE7"),
                "accent" to TokenValue.Color("#FF8FB1"),
                "text" to TokenValue.Color("#FFFFFF"),
                "radius" to TokenValue.Number(28),
                "blur" to TokenValue.Number(24),
                "space" to TokenValue.Number(20),
                "font" to TokenValue.Option("sans"),
                "pressEase" to TokenValue.Option("spring"),
                "pressDuration" to TokenValue.Number(220),
            ),
            musicCard03.tokens,
        )
    }

    @Test
    fun `every default is inside the shared ranges`() {
        musicCard03.tokens.forEach { (name, value) ->
            when (val spec = sharedTokens.getValue(name)) {
                TokenSpec.Color -> assertTrue(value is TokenValue.Color, name)
                is TokenSpec.Number -> assertTrue(value is TokenValue.Number && value.value in spec.min..spec.max, name)
                is TokenSpec.Option -> assertTrue(value is TokenValue.Option && value.name in spec.options, name)
            }
        }
    }
}
