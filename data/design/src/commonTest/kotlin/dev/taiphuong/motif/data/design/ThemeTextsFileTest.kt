package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parsePresets
import dev.taiphuong.motif.data.design.mapper.parseThemeTexts
import dev.taiphuong.motif.domain.design.model.RawRecipe
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val SETS_FOR_A_TEMPLATE = 6
private const val WORDS_OF_A_TONE = 12
private const val WORDS_OF_A_THEME = 6
private const val MAX_WORD_LENGTH = 8

class ThemeTextsFileTest {
    private val themeTexts by lazy { parseThemeTexts(THEME_TEXTS_JSON) }
    private val themes by lazy { themeTexts.themes }

    private val setsWithTemplate by lazy {
        themes.flatMap { it.sets.entries }.flatMap { (template, sets) -> sets.map { template to it } }
    }

    @Test
    fun `every set has exactly the slots of its template and needs no repair`() {
        val templates = readManifests()

        setsWithTemplate.forEach { (template, set) ->
            val raw = RawRecipe(template, title = "Theme text", slots = set, tokens = emptyMap(), tags = emptyList())
            val result = assertIs<ValidationResult.Valid>(validateRecipe(raw, templates))

            assertEquals(templates.single { it.id == template }.slots.keys, set.keys, "$template: $set")
            assertEquals(emptyList(), result.repairs, "$template: $set")
        }
    }

    @Test
    fun `no template has the same set twice`() {
        assertEquals(setsWithTemplate.distinct(), setsWithTemplate)
    }

    @Test
    fun `the 12 themes of the brief have 6 sets for each of their templates`() {
        assertEquals(
            listOf(
                "music",
                "travel",
                "food",
                "fitness",
                "money",
                "weather",
                "nature",
                "games",
                "books",
                "space",
                "fashion",
                "planning",
            ),
            themes.map { it.name },
        )
        themes.forEach { theme ->
            val templates = setOf("sampler_01", "cta_button_01") +
                if (theme.name == "music") setOf("music_card_03") else emptySet()
            val setCounts = theme.sets.mapValues { it.value.size }

            assertEquals(templates.associateWith { SETS_FOR_A_TEMPLATE }, setCounts, theme.name)
        }
    }

    @Test
    fun `each tone has 12 and each theme 6 short words and no word is there twice`() {
        assertEquals(parsePresets(PRESETS_JSON).tones.map { it.name }, themeTexts.toneWords.keys.toList())

        themeTexts.toneWords.values.forEach { words -> assertEquals(WORDS_OF_A_TONE, words.size, "$words") }
        themes.forEach { theme -> assertEquals(WORDS_OF_A_THEME, theme.words.size, theme.name) }
        val words = themeTexts.toneWords.values.flatten() + themes.flatMap { it.words }
        words.forEach { word -> assertTrue(word.length <= MAX_WORD_LENGTH, word) }
        assertEquals(words.distinct(), words)
    }
}
