package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

private const val SEED = 7
private const val PAGE = 20
private const val VERY_HEAVY = 1_000_000.0
private const val TOLERANCE = 0.04

class ComboPickerTest {
    private val material = DesignMaterial(
        templates = listOf(musicCard03, sampler01, ctaButton01),
        presets = variedPresets,
        texts = sampleThemeTexts,
    )
    private val materialWithOneTone =
        material.copy(presets = variedPresets.copy(tones = variedPresets.tones.take(1)))
    private val heavyTastes = Tastes(
        mapOf(
            Tag(TagKind.STYLE, "retro") to VERY_HEAVY,
            Tag(TagKind.TONE, "neon") to VERY_HEAVY,
            Tag(TagKind.THEME, "travel") to VERY_HEAVY,
        ),
    )

    @Test
    fun `a very heavy style and tone and theme come in 80 percent plus their even share`() {
        val picks = pickInARow(1_000, tastes = heavyTastes)
        val picksWithThemes = picks.filter { it.combo.template != musicCard03 }

        assertShare(0.8 + 0.2 / 3, picks) { it.combo.style.name == "retro" }
        assertShare(0.8 + 0.2 / 3, picks) { it.combo.tone.name == "neon" }
        assertShare(0.8 + 0.2 / 3, picksWithThemes) { it.theme.name == "travel" }
    }

    @Test
    fun `one draw decides for the style and the tone and the theme of a design`() {
        val picksWithThemes = pickInARow(1_000, tastes = heavyTastes).filter { it.combo.template != musicCard03 }

        assertShare(0.8 + 0.2 / 27, picksWithThemes) {
            it.combo.style.name == "retro" && it.combo.tone.name == "neon" && it.theme.name == "travel"
        }
    }

    @Test
    fun `the templates are picked evenly and never twice in a row`() {
        val picks = pickInARow(1_000, tastes = heavyTastes)

        material.templates.forEach { template -> assertShare(1.0 / 3, picks) { it.combo.template == template } }
        picks.zipWithNext { before, after -> assertNotEquals(before.combo.template, after.combo.template) }
    }

    @Test
    fun `a pair of one tone comes again only when the tone has no other`() {
        assertFirstRepeat(type = null, designsBefore = 9)
        assertFirstRepeat(type = ComponentType.CARD, designsBefore = 6)
        assertFirstRepeat(type = ComponentType.BUTTON, designsBefore = 3)
    }

    private data class Pick(val combo: Combo, val theme: TextTheme)

    private fun pickInARow(
        count: Int,
        material: DesignMaterial = this.material,
        type: ComponentType? = null,
        tastes: Tastes = Tastes(),
        seed: Int = SEED,
    ): List<Pick> {
        val random = Random(seed)
        val picks = mutableListOf<Pick>()
        repeat(count) { index ->
            val page = picks.takeLast(index % PAGE).map { it.combo }
            val storedPairs = picks.dropLast(page.size).asReversed().map { it.combo.pair }
            val picker = ComboPicker(material, type, storedPairs, random)
            val weights = drawWeightsOfOneDesign(tastes, random)
            val combo = picker.pickCombo(weights, page)
            picks += Pick(combo, picker.pickTheme(weights, combo.template))
        }
        return picks
    }

    private fun assertShare(expected: Double, picks: List<Pick>, isCounted: (Pick) -> Boolean) {
        assertEquals(expected, picks.count(isCounted).toDouble() / picks.size, TOLERANCE)
    }

    private fun assertFirstRepeat(type: ComponentType?, designsBefore: Int) = (0 until 100).forEach { seed ->
        val combos = pickInARow(PAGE, materialWithOneTone, type, seed = seed).map { it.combo }
        val pairs = combos.map { it.pair }
        val firstRepeat = pairs.indices.first { pairs[it] in pairs.take(it) }
        assertEquals(designsBefore, firstRepeat, "$type with seed $seed")

        val before = combos.take(firstRepeat)
        val repeated = combos[firstRepeat]
        val usedLongestAgo = before.filter { it.template != before.last().template }.ifEmpty { before }
        val expected = usedLongestAgo.firstOrNull { it.style != repeated.style } ?: usedLongestAgo.first()
        assertEquals(expected.pair, repeated.pair, "$type with seed $seed")
    }
}
