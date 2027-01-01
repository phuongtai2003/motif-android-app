package dev.taiphuong.motif.domain.practice.reading

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.practice.model.Meaning
import dev.taiphuong.motif.domain.practice.model.Meaning.Block
import dev.taiphuong.motif.domain.practice.model.Meaning.Type
import dev.taiphuong.motif.domain.practice.model.NamedColor
import dev.taiphuong.motif.domain.practice.model.ReadGuess
import dev.taiphuong.motif.domain.practice.model.colorKinds
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GuessReplyTest {
    @Test
    fun `a real reply in another language is read and its invented font is not`() {
        val reply = "type: screen = screen\ncolors: tím đậm = #4B0082\nfont: to = sans\n" +
            "shape: góc bo tròn = round corners\n" +
            "parts: tiêu đề = heading, số lớn = big number, danh sách = list"
        val guess = "màn hình tủ lạnh, nền tím đậm, tiêu đề to, số lớn màu hồng, danh sách ba món ăn, góc bo tròn"

        val expected = ReadGuess(
            setOf(
                Meaning.Corners.ROUND,
                Block(BlockKind.HEADING),
                Block(BlockKind.BIG_VALUE),
                Block(BlockKind.LIST),
            ),
            listOf(NamedColor("#4b0082")),
        )
        assertEquals(expected, readGuessReply(reply, guess))
    }

    @Test
    fun `a real reply that repeats its lines and ends with not said is read`() {
        val reply = "type: screen = screen\ncolors: very dark purple = #4B0082\ncolors: neon pink = #FF69B4\n" +
            "colors: blue = #0000FF\nfont: code font = mono\nshape: sharp edges = sharp corners\n" +
            "shape: thick white borders = thick border\nparts: play button = play button\nparts: title = heading\n" +
            "parts: flower = picture\nparts: CD = picture\nparts: compact = not said"
        val guess = "Music player screen, very dark purple, neon pink play button and title, blue flower with a CD, " +
            "sharp edges, thick white borders, code font, compact"

        val expected = ReadGuess(
            setOf(
                Type(ComponentType.SCREEN),
                Meaning.Font("mono"),
                Meaning.Corners.SHARP,
                Meaning.Border.THICK,
                Block(BlockKind.PLAYER),
                Block(BlockKind.HEADING),
                Block(BlockKind.PICTURE),
            ),
            listOf("#4b0082", "#ff69b4", "#0000ff").map { NamedColor(it) },
        )
        assertEquals(expected, readGuessReply(reply, guess))
    }

    @Test
    fun `an answer whose words are not in the guess is dropped with and without a quote`() {
        val guess = "a green button"
        val reply = "type: button\ncolors: green = #00FF00; black = #000000\nfont: old letters = serif\n" +
            "shape: sharp corners\nparts: button, list, menu = menu bar"

        assertEquals(
            setOf(Type(ComponentType.BUTTON)) to listOf("#00ff00"),
            readGuessReply(reply, guess).let { read -> read.meanings to read.colors.map { it.hex } },
        )
        assertEquals(setOf(Block(BlockKind.BUTTON)), readGuessReply("parts: button, list", guess).meanings)
    }

    @Test
    fun `an answer whose words are only a piece of a word in the guess is dropped`() {
        val guess = "a bordered card that feels like spring"

        assertEquals(ReadGuess(), readGuessReply("colors: red = #DC2626\nparts: ring = ring", guess))
    }

    @Test
    fun `a color of a reply goes to the part that stands in its quote or right after it in the guess`() {
        val guess = "light blue button, white text on black, button"
        val reply = "colors: light blue = #ADD8E6; white text = #FFFFFF; black = #000000"

        assertEquals(
            listOf(
                setOf(DetailKind.MAIN_COLOR, DetailKind.SECOND_COLOR),
                setOf(DetailKind.TEXT_COLOR),
                colorKinds,
            ),
            readGuessReply(reply, guess).colors.map { it.allowedKinds },
        )
    }

    @Test
    fun `missing lines and unreadable values and text after the answer add nothing`() {
        val guess = "a page with a calendar in a nice red"

        assertEquals(ReadGuess(), readGuessReply("", guess))
        assertEquals(ReadGuess(), readGuessReply("I can't do that = page.", guess))
        assertEquals(
            ReadGuess(),
            readGuessReply("colors: red = #FF00\nparts: page = poster\nfont: nice = fancy", guess),
        )
        assertEquals(
            setOf(Type(ComponentType.DATE_PICKER)),
            readGuessReply("type: calendar = Calendar.\n\nparts: calendar = calendar", guess).meanings,
        )
    }

    @Test
    fun `a reply names each type that the prompt lists`() {
        val namesInPrompt = buildGuessPrompt("a page").lines().single { it.startsWith("type: screen, ") }
            .removePrefix("type: ").split(", ", " or ")

        val types = namesInPrompt.map { name -> readGuessReply("type: page = $name", "a page").meanings.single() }

        assertEquals(ComponentType.entries.map(::Type), types)
    }

    @Test
    fun `the prompt holds the guess twice on one line and names every block`() {
        val prompt = buildGuessPrompt(" a \"calm\"\npage ")

        assertTrue(prompt.startsWith("Read how someone describes a UI design: \"a 'calm' page\"\n\nAnswer with"))
        assertTrue(prompt.endsWith("parts: nút = button\n\nNow read: \"a 'calm' page\"\n"))
        assertContains(
            prompt,
            "= one of this list: heading, text, caption, big number, two sides, song lines, picture,",
        )
        assertEquals(BlockKind.entries.toSet(), wordsOfBlocks.keys)
        assertFalse("\"calm\"" in prompt)
    }
}
