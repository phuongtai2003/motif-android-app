package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val travel = Tag(TagKind.THEME, "travel")
private val food = Tag(TagKind.THEME, "food")
private val minimal = Tag(TagKind.STYLE, "minimal")
private val playful = Tag(TagKind.STYLE, "playful")
private val warm = Tag(TagKind.TONE, "warm")
private val cool = Tag(TagKind.TONE, "cool")
private val pressTokens = setOf("pressEase", "pressDuration")

class SampleDesignTest {
    private val material =
        DesignMaterial(listOf(musicCard03, sampler01, ctaButton01), variedPresets, sampleThemeTexts)
    private val colorTokens = sampler01.tokens.filterValues { it is TokenValue.Color }.keys

    @Test
    fun `without a pick the sample has the texts and the values of its template`() {
        val sample = sampleOf()

        assertEquals("sampler_01", sample.template)
        assertEquals(sampler01.slots.mapValues { it.value.default }, sample.slots)
        assertEquals(sampler01.tokens, sample.tokens)
    }

    @Test
    fun `the first theme gives the texts and a second one changes nothing`() {
        val sample = sampleOf(travel)

        assertEquals(themeSets("travel").first(), sample.slots)
        assertEquals(sampler01.tokens, sample.tokens)
        assertEquals(sample, sampleOf(travel, food))
    }

    @Test
    fun `the last tone gives its first palette and changes only colors`() {
        val before = sampleOf(travel, minimal)

        listOf(sampleOf(travel, minimal, cool), sampleOf(travel, minimal, warm, cool)).forEach { sample ->
            assertEquals(paletteOf("cool"), sample.tokens.filterKeys { it in colorTokens })
            assertEquals(before.tokens - colorTokens, sample.tokens - colorTokens)
            assertEquals(before.slots, sample.slots)
        }
    }

    @Test
    fun `the last style changes neither colors nor texts nor the press`() {
        val before = sampleOf(travel, minimal, warm)

        val sample = sampleOf(travel, minimal, playful, warm)

        val changed = changedTokens(before, sample)
        assertTrue("radius" in changed)
        assertEquals(emptySet(), changed intersect (colorTokens + pressTokens))
        assertEquals(before.slots, sample.slots)
    }

    @Test
    fun `each slider changes only its own tokens`() {
        val picks = arrayOf(travel, playful, warm)
        val before = sampleOf(*picks)

        assertEquals(setOf("radius"), changedTokens(before, sampleOf(*picks, feel = Feel(sharpness = 0f))))
        assertEquals(setOf("space"), changedTokens(before, sampleOf(*picks, feel = Feel(density = 1f))))
        assertEquals(setOf("pressDuration"), changedTokens(before, sampleOf(*picks, feel = Feel(energy = 0f))))
        assertEquals(pressTokens, changedTokens(before, sampleOf(*picks, feel = Feel(energy = 1f))) + "pressDuration")
    }

    @Test
    fun `Welcome shows the music player card as its template draws it`() {
        val design = welcomeDesign(material)

        assertEquals("music_card_03", design.template)
        assertEquals(musicCard03.slots.mapValues { it.value.default }, design.slots)
        assertEquals(musicCard03.tokens, design.tokens)
    }

    private fun sampleOf(vararg tags: Tag, feel: Feel = Feel()): Recipe =
        sampleDesign(material, Picks(tags.toList()), feel)

    private fun changedTokens(before: Recipe, after: Recipe): Set<String> =
        before.tokens.keys.filter { before.tokens[it] != after.tokens[it] }.toSet()

    private fun themeSets(name: String) =
        sampleThemeTexts.themes.single { it.name == name }.sets.getValue(sampler01.id)

    private fun paletteOf(tone: String): Map<String, TokenValue> =
        variedPresets.tones.single { it.name == tone }.palettes.first().colors
}
