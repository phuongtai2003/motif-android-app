package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

private const val SEED = 7
private const val LONGEST_WORD = 8
private const val PAGES = 100
private const val DESIGNS_TO_ARRANGE = 400
private const val WEIGHT_OF_A_PICK = 11.0
private val loudStyles = setOf("brutalist", "retro", "playful")

class PagePlanTest {
    private val texts = sampleThemeTexts
    private val material = DesignMaterial(listOf(musicCard03, sampler01, ctaButton01), variedPresets, texts)
    private val oneTone = variedPresets.copy(tones = variedPresets.tones.take(1))
    private val oneToneAndTheme = material.copy(presets = oneTone, texts = texts.copy(themes = texts.themes.take(1)))
    private val manyPresets = Presets(
        styles = listOf("glassmorphism", "minimal", "brutalist", "playful", "editorial", "retro", "futuristic")
            .map { StylePreset(it, ranges = emptyMap()) },
        tones = listOf("warm", "cool", "neon", "earthy", "pastel", "mono", "midnight")
            .mapIndexed { index, name -> toneOf(name, index) },
    )
    private val mixedMaterial = DesignMaterial(
        templates = material.templates,
        presets = manyPresets,
        texts = texts.copy(toneWords = manyPresets.tones.associate { it.name to listOf("Amber", "Misty") }),
        readyMade = sampleReadyMade,
    )
    private val severalPicks = Picks(
        listOf("food", "games", "nature").map { Tag(TagKind.THEME, it) } +
            listOf("minimal", "retro").map { Tag(TagKind.STYLE, it) } +
            listOf("warm", "mono").map { Tag(TagKind.TONE, it) },
    )
    private val severalTastes = Tastes(severalPicks.tags.associateWith { WEIGHT_OF_A_PICK })
    private val typesOfAPage = ComponentType.entries.associateWith { 1 } +
        mapOf(ComponentType.SCREEN to 7, ComponentType.CARD to 2, ComponentType.WIDGET to 2)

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

    @Test
    fun `each of 100 mixed pages has 7 screens and 2 cards and 2 widgets and no subject comes too soon`() {
        listOf(Tastes(), severalTastes).forEach { tastes ->
            val designs = mixedPages(PAGES, tastes = tastes)

            designs.chunked(DESIGNS_IN_A_PAGE).forEach { page -> assertEquals(typesOfAPage, page.typeCounts()) }
            val subjects = designs.map(::subjectOf)
            subjects.forEachIndexed { index, subject ->
                val before = subjects.subList(maxOf(0, index - DESIGNS_UNTIL_A_SUBJECT_IS_RESTED), index)
                assertTrue(subject !in before, "$subject comes again at $index")
            }
        }
    }

    @Test
    fun `5 designs of the onboarding are followed by 7 screens and 8 types that are still missing`() {
        repeat(PAGES) { seed ->
            val firstDesigns = planTaste(mixedMaterial, severalPicks, severalTastes, Random(seed))

            val page = planPage(mixedMaterial, PageWish(null, severalTastes, emptyList()), Random(-seed), firstDesigns)

            assertEquals(firstDesigns, page.take(5))
            assertEquals(20, page.size)
            val otherTypes = page.drop(5).map(::typeOf)
            assertEquals(7, otherTypes.count { it == ComponentType.SCREEN })
            val componentTypes = otherTypes - List(7) { ComponentType.SCREEN }.toSet()
            assertEquals(8, componentTypes.distinct().size)
            assertTrue(componentTypes.none { it in firstDesigns.map(::typeOf) }, "$componentTypes")
        }
    }

    @Test
    fun `with 3 themes and 2 styles and 2 tones more than half match in each and some match nothing`() {
        val designs = mixedPages(PAGES, tastes = severalTastes)

        TagKind.entries.forEachIndexed { place, kind ->
            val picks = severalPicks.namesOf(kind)
            val matches = designs.count { it.tags[place] in picks }
            assertTrue(matches > designs.size / 2, "$matches of ${designs.size} match in $kind")
        }
        val picks = severalPicks.tags.map { it.name }
        val surprises = designs.count { design -> design.tags.none { it in picks } }
        assertTrue(surprises >= PAGES, "$surprises designs in $PAGES pages match nothing")
    }

    @Test
    fun `without tastes each theme and style and tone comes evenly`() {
        val designs = mixedPages(PAGES).filter { it.blocks != null }

        val namesOfEachKind = listOf(
            sampleReadyMade.map { it.theme }.distinct(),
            manyPresets.styles.map { it.name },
            manyPresets.tones.map { it.name },
        )
        namesOfEachKind.forEachIndexed { place, names ->
            val even = designs.size.toDouble() / names.size
            names.forEach { name ->
                val count = designs.count { it.tags[place] == name }
                assertTrue(count in (even * 0.7).toInt()..(even * 1.3).toInt(), "$name comes $count times, not $even")
            }
        }
    }

    @Test
    fun `a picked type fills three pages with 20 subjects each and a returning one has other colors`() {
        ComponentType.entries.forEach { type ->
            val designs = mixedPages(count = 3, type)

            assertEquals(60, designs.size)
            assertEquals(setOf(type), designs.map(::typeOf).toSet())
            designs.chunked(DESIGNS_IN_A_PAGE).forEach { page -> assertEquals(20, page.distinctBy(::subjectOf).size) }
            designs.groupBy(::subjectOf).values.forEach { uses ->
                uses.zipWithNext { before, after -> assertNotEquals(colorsOf(before), colorsOf(after), "$after") }
            }
        }
    }

    @Test
    fun `three pages of widgets bring no title twice`() {
        val titles = mixedPages(count = 3, ComponentType.WIDGET).map { it.title }

        assertEquals(titles.distinct(), titles)
    }

    @Test
    fun `each design of blocks has every token and loud looks come only in the three loud styles`() {
        val designs = mixedPages(PAGES).filter { it.blocks != null }

        designs.forEach { assertEquals(defaultTokens.keys, it.tokens.keys) }
        val stylesOfLoudLooks = designs.filter { design -> design.blocks?.looks.orEmpty().values.any { it.isLoud } }
            .map { it.tags[1] }
        assertEquals(loudStyles, stylesOfLoudLooks.toSet())
    }

    @Test
    fun `on a page for the model only the 2 cards and the button come from templates`() {
        repeat(PAGES) { seed ->
            val page = mixedPages(count = 1, isForModel = true, seed = seed)

            assertEquals(typesOfAPage, page.typeCounts())
            assertEquals(17, page.count { it.blocks != null })
            val typesOfTemplates = page.filter { it.blocks == null }.map(::typeOf)
            assertEquals(List(2) { ComponentType.CARD } + ComponentType.BUTTON, typesOfTemplates.sorted())
        }
    }

    @Test
    fun `the model gets only templates for cards and buttons and nothing for another type`() {
        ComponentType.entries.forEach { type ->
            val templates = mixedPages(count = 1, type, isForModel = true).count { it.blocks == null }

            assertEquals(if (type == ComponentType.CARD || type == ComponentType.BUTTON) 20 else 0, templates, "$type")
        }
    }

    @Test
    fun `an arranged design has its wished type and theme and style and tone against tastes far from them`() {
        val wishes = DesignWishes(ComponentType.CHART, "travel", listOf("glassmorphism", "editorial"), "cool")

        val designs = arrangedDesigns(wishes, severalTastes)

        val coolPalettes = manyPresets.tones.single { it.name == "cool" }.palettes.map { it.colors }
        assertEquals(setOf(ComponentType.CHART), designs.map { it.blocks?.type }.toSet())
        assertEquals(setOf("travel"), designs.map { it.tags[0] }.toSet())
        assertEquals(setOf("glassmorphism", "editorial"), designs.map { it.tags[1] }.toSet())
        assertEquals(setOf("cool"), designs.map { it.tags[2] }.toSet())
        assertTrue(designs.all { colorsOf(it) in coolPalettes && it.tokens.keys == defaultTokens.keys })
    }

    @Test
    fun `without wishes an arranged design has any type but a widget and follows the tastes`() {
        val designs = arrangedDesigns(DesignWishes(), severalTastes)

        val types = designs.groupingBy { it.blocks?.type }.eachCount()
        assertEquals((ComponentType.entries - ComponentType.WIDGET).toSet<ComponentType?>(), types.keys)
        assertEquals(ComponentType.SCREEN, types.maxBy { it.value }.key)
        TagKind.entries.forEachIndexed { place, kind ->
            assertTrue(designs.count { it.tags[place] in severalPicks.namesOf(kind) } > designs.size / 2, "$kind")
        }
    }

    private fun arrangedDesigns(wishes: DesignWishes, tastes: Tastes): List<Recipe> =
        List(DESIGNS_TO_ARRANGE) { seed -> planArranged(mixedMaterial, wishes, tastes, Random(seed)) }

    private fun mixedPages(
        count: Int,
        type: ComponentType? = null,
        tastes: Tastes = Tastes(),
        isForModel: Boolean = false,
        seed: Int = SEED,
    ): List<Recipe> {
        val random = Random(seed)
        return (0 until count).fold(emptyList()) { recipes, _ ->
            val newestFirst = designsOf(recipes.asReversed().take(NEWEST_DESIGNS_TO_COMPARE))
            recipes + planPage(mixedMaterial, PageWish(type, tastes, newestFirst, isForModel), random)
        }
    }

    private fun typeOf(recipe: Recipe): ComponentType =
        recipe.blocks?.type ?: mixedMaterial.templates.single { it.id == recipe.template }.type

    private fun subjectOf(recipe: Recipe): String = if (recipe.blocks == null) recipe.template else recipe.title

    private fun List<Recipe>.typeCounts(): Map<ComponentType, Int> = groupingBy(::typeOf).eachCount()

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
        PageWish(type, Tastes(), designsOf(stored))

    private fun designsOf(recipes: List<Recipe>) =
        recipes.mapIndexed { index, recipe -> Design(DesignId(index + 1L), recipe) }

    private fun buttonWith(colors: Map<String, TokenValue>) =
        Recipe(ctaButton01.id, title = "Stored", slots = emptyMap(), tokens = colors, tags = emptyList())

    private fun themeNamed(name: String) = texts.themes.single { it.name == name }

    private fun colorsOf(recipe: Recipe) = recipe.tokens.filterValues { it is TokenValue.Color }

    private fun toneOf(name: String, number: Int): TonePreset {
        val colors = variedPresets.tones.first().palettes.first().colors
        val palettes = List(3) { Palette(colors + ("bg" to TokenValue.Color("#FF${number}00$it"))) }
        return TonePreset(name, palettes)
    }
}
