package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.practice.model.Meaning
import dev.taiphuong.motif.domain.practice.model.Meaning.Block
import dev.taiphuong.motif.domain.practice.model.Meaning.Type
import dev.taiphuong.motif.domain.practice.model.Tone
import kotlin.test.Test
import kotlin.test.assertEquals

class GuessReaderTest {
    @Test
    fun `the longest phrase wins and its words count for nothing else`() {
        assertMeanings("radio button", Block(BlockKind.CHOICE))
        assertMeanings("outline button", Block(BlockKind.SECOND_BUTTON))
        assertMeanings("sans-serif", Meaning.Font("sans"))
        assertMeanings("lots of white space", Meaning.Space.AIRY)
        assertEquals(emptyList(), readPhrases("lots of white space").colors)
    }

    @Test
    fun `a phrase can mean the type and a block`() {
        assertMeanings("bar chart", Type(ComponentType.CHART), Block(BlockKind.BARS))
    }

    @Test
    fun `plurals and other case count too`() {
        assertMeanings("RADIO Buttons", Block(BlockKind.CHOICE))
        assertMeanings("Text boxes", Type(ComponentType.INPUT), Block(BlockKind.FIELD))
        assertMeanings("Curves", Block(BlockKind.CURVE))
    }

    @Test
    fun `up to two words may stand inside a pair`() {
        assertMeanings("thin black border", Meaning.Border.THIN)
        assertEquals(listOf("black"), colorsOf("thin black border"))
        assertMeanings("thick dark green lines", Meaning.Border.THICK)
        assertMeanings("thick and very dark green lines")
        assertMeanings("without any outline", Meaning.Border.NONE)
        assertMeanings("price in very big", Block(BlockKind.BIG_VALUE))
    }

    @Test
    fun `dark counts alone only when no color follows`() {
        assertMeanings("dark page", Meaning.Dark, Type(ComponentType.SCREEN))
        assertMeanings("dark olive green page", Type(ComponentType.SCREEN))
        assertEquals(listOf(Tone.DARK, Tone.DARK), readPhrases("dark olive green page").colors.map { it.tone })
    }

    @Test
    fun `a light page leaves its words for the colors and the type`() {
        assertMeanings("light blue page", Meaning.LightPage, Type(ComponentType.SCREEN))
        assertEquals(listOf("blue"), colorsOf("light blue page"))
    }

    @Test
    fun `off-white is one color in each spelling`() {
        listOf("Off-white", "off white", "offwhite").forEach { assertEquals(listOf("off-white"), colorsOf(it)) }
    }

    @Test
    fun `text without a known phrase says nothing`() {
        listOf("", "?!", "nền tím đậm", "buttonhole").forEach { assertMeanings(it) }
    }

    private fun assertMeanings(guess: String, vararg meanings: Meaning) =
        assertEquals(meanings.toSet(), readPhrases(guess).meanings, guess)

    private fun colorsOf(guess: String): List<String?> = readPhrases(guess).colors.map { it.name }
}
