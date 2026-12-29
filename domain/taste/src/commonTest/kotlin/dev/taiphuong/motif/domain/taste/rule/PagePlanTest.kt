package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

private const val SEED = 7
private const val LONGEST_WORD = 8

class PagePlanTest {
    private val texts = sampleThemeTexts
    private val material = DesignMaterial(listOf(musicCard03, sampler01, ctaButton01), variedPresets, texts)
    private val oneTone = variedPresets.copy(tones = variedPresets.tones.take(1))
    private val oneToneAndTheme = material.copy(presets = oneTone, texts = texts.copy(themes = texts.themes.take(1)))

    @Test
    fun `a page has 20 recipes of the wished type`() {
        val idsByType = mapOf(
            null to setOf("music_card_03", "sampler_01", "cta_button_01"),
            ComponentType.CARD to setOf("music_card_03", "sampler_01"),
            ComponentType.BUTTON to setOf("cta_button_01"),
        )

        idsByType.forEach { (type, ids) ->
            val page = planPages(1, type = type)

            assertEquals(20, page.size)
            assertEquals(ids, page.map { it.template }.toSet())
        }
    }

    @Test
    fun `the tags name the theme of the texts and the style and the tone of the colors`() {
        planPages(5).forEach { recipe ->
            val (theme, style, tone) = recipe.tags

            assertTrue(recipe.slots in themeNamed(theme).sets.getValue(recipe.template), "$recipe")
            assertTrue(style in variedPresets.styles.map { it.name }, "$recipe")
            assertTrue(variedPresets.tones.single { it.name == tone }.palettes.any { it.colors == colorsOf(recipe) })
        }
    }

    @Test
    fun `a music player card always has the theme music`() {
        val musicCards = planPages(5).filter { it.template == musicCard03.id }

        assertEquals(setOf("music"), musicCards.map { it.tags.first() }.toSet())
    }

    @Test
    fun `a name has a word of the tone and a word of the theme`() {
        planPages(5).forEach { recipe ->
            val (theme, _, tone) = recipe.tags
            val words = recipe.title.split(" ")

            assertEquals(2, words.size, recipe.title)
            assertTrue(words.first() in texts.toneWords.getValue(tone), "$recipe")
            assertTrue(words.last() in themeNamed(theme).words, "$recipe")
            assertTrue(words.all { it.length <= LONGEST_WORD }, recipe.title)
        }
    }

    @Test
    fun `no name comes twice in six pages`() {
        val names = planPages(6).map { it.title }

        assertEquals(names.distinct(), names)
    }

    @Test
    fun `the name used longest ago comes again after all 36 names of a tone and a theme`() {
        val names = planPages(2, oneToneAndTheme).map { it.title }

        assertEquals(36, names.take(36).distinct().size)
        assertEquals(names.take(4), names.drop(36))
    }

    @Test
    fun `the texts of a template take turns`() {
        val texts = planPages(1, oneToneAndTheme, ComponentType.BUTTON).map { it.slots }

        assertEquals(6, texts.take(6).distinct().size)
        texts.zip(texts.drop(6)).forEach { (before, after) -> assertEquals(before, after) }
    }

    @Test
    fun `a stored design uses up its palette until its colors are changed by hand`() {
        val (first, second, third) = oneTone.tones.single().palettes
        val changed = first.colors + ("accent" to TokenValue.Color("#123456"))
        val stored = listOf(buttonWith(changed), buttonWith(second.colors), buttonWith(third.colors))

        val page = planPage(oneToneAndTheme, wish(ComponentType.BUTTON, stored), Random(SEED))

        assertEquals<Map<String, TokenValue>>(first.colors, colorsOf(page.first()))
    }

    @Test
    fun `a stored design whose template is gone does not count`() {
        val gone = buttonWith(oneTone.tones.single().palettes.first().colors).copy(template = "gone_01")

        assertEquals(
            planPage(material, wish(type = null, stored = emptyList()), Random(SEED)),
            planPage(material, wish(type = null, stored = listOf(gone)), Random(SEED)),
        )
    }

    @Test
    fun `5 first designs start the page and none of the 15 others has the look of another one`() {
        repeat(200) { seed ->
            val firstDesigns = planPage(material, wish(type = null, stored = emptyList()), Random(seed)).take(5)

            val page = planPage(material, wish(type = null, stored = emptyList()), Random(-seed), firstDesigns)

            assertEquals(20, page.size)
            assertEquals(firstDesigns, page.take(5))
            val looks = page.map { Triple(it.template, colorsOf(it), it.tags[1]) }
            assertEquals(looks.distinct(), looks)
            page.zipWithNext { before, after -> assertNotEquals(before.template, after.template) }
        }
    }

    private fun planPages(
        count: Int,
        material: DesignMaterial = this.material,
        type: ComponentType? = null,
    ): List<Recipe> {
        val random = Random(SEED)
        return (0 until count).fold(emptyList()) { recipes, _ ->
            recipes + planPage(material, wish(type, recipes.asReversed()), random)
        }
    }

    private fun wish(type: ComponentType?, stored: List<Recipe>) =
        PageWish(type, Tastes(), stored.mapIndexed { index, recipe -> Design(DesignId(index + 1L), recipe) })

    private fun buttonWith(colors: Map<String, TokenValue>) =
        Recipe(ctaButton01.id, title = "Stored", slots = emptyMap(), tokens = colors, tags = emptyList())

    private fun themeNamed(name: String) = texts.themes.single { it.name == name }

    private fun colorsOf(recipe: Recipe) = recipe.tokens.filterValues { it is TokenValue.Color }
}
