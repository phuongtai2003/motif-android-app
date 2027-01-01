package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.practice.model.Meaning
import dev.taiphuong.motif.domain.practice.model.Meaning.Block
import dev.taiphuong.motif.domain.practice.model.Meaning.Type
import dev.taiphuong.motif.domain.practice.model.Tone
import kotlin.test.Test
import kotlin.test.assertContains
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
        assertMeanings("quote", Block(BlockKind.TEXT), Meaning.QuoteOfWidget)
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

    @Test
    fun `dark counts for the page when another color follows after a comma`() {
        listOf("dark background, white text", "dark mode, orange button").forEach { guess ->
            val read = readPhrases(guess)
            assertContains(read.meanings, Meaning.Dark, guess)
            assertEquals(listOf(null), read.colors.map { it.tone }, guess)
        }
    }

    @Test
    fun `a phrase does not reach over a comma`() {
        assertMeanings("heading, text, button", *partsAndType())
    }

    @Test
    fun `a break ends a pair and a tone and hyphens do not`() {
        listOf(",", ".", ";", ":", "\n", " (", ")", "?", "!").forEach { mark ->
            assertMeanings("thin$mark frame", Meaning.Border.ANY)
            assertEquals(listOf(null), readPhrases("deep$mark blue").colors.map { it.tone }, mark)
        }
        assertMeanings("see-through", Meaning.SeeThrough)
    }

    @Test
    fun `a tone belongs to a color only over tone and color words`() {
        assertEquals(listOf(Tone.LIGHT), readPhrases("soft pastel pink").colors.map { it.tone })
        assertEquals(listOf(Tone.DARK, Tone.DARK), readPhrases("dark mint green").colors.map { it.tone })
        assertMeanings("dark with green", Meaning.Dark)
        assertEquals(listOf(null), readPhrases("dark with green").colors.map { it.tone })
    }

    @Test
    fun `corners without rounding are sharp and almost solid is see-through`() {
        listOf("without rounded corners", "without round corners", "no round corners").forEach {
            assertMeanings(it, Meaning.Corners.SHARP)
        }
        assertMeanings("almost solid", Meaning.SeeThrough)
    }

    @Test
    fun `text right after a color is the color of the letters and not a block`() {
        assertMeanings("cream text")
        assertEquals(listOf(setOf(DetailKind.TEXT_COLOR)), readPhrases("cream text").colors.map { it.allowedKinds })
        assertMeanings("cream, text", Block(BlockKind.TEXT))
        assertMeanings("white text field", Type(ComponentType.INPUT), Block(BlockKind.FIELD))
        assertMeanings("white text boxes", Type(ComponentType.INPUT), Block(BlockKind.FIELD))
        assertMeanings("blue text button", Block(BlockKind.SECOND_BUTTON))
    }

    @Test
    fun `a pill button is a round button and no caption`() {
        assertMeanings(
            "white pill button",
            Type(ComponentType.BUTTON),
            Block(BlockKind.BUTTON),
            Meaning.Corners.ROUND,
        )
        assertEquals(listOf("white"), colorsOf("white pill button"))
    }

    @Test
    fun `words of other people for the same parts count`() {
        listOf("big total", "amount in huge", "large countdown", "giant timer").forEach {
            assertMeanings(it, Block(BlockKind.BIG_VALUE))
        }
        assertMeanings("switcher", Block(BlockKind.CHOICE))
        assertMeanings("a box to type in", Type(ComponentType.INPUT), Block(BlockKind.FIELD))
        listOf("comment", "notes").forEach { assertMeanings(it, Block(BlockKind.TEXT)) }
        listOf("lots of room", "room between them").forEach { assertMeanings(it, Meaning.Space.AIRY) }
        listOf("corners are almost square", "edges very sharp").forEach { assertMeanings(it, Meaning.Corners.SHARP) }
    }

    private fun partsAndType(): Array<Meaning> = arrayOf(
        Block(BlockKind.HEADING),
        Block(BlockKind.TEXT),
        Block(BlockKind.BUTTON),
        Type(ComponentType.BUTTON),
    )

    private fun assertMeanings(guess: String, vararg meanings: Meaning) =
        assertEquals(meanings.toSet(), readPhrases(guess).meanings, guess)

    private fun colorsOf(guess: String): List<String?> = readPhrases(guess).colors.map { it.name }
}
