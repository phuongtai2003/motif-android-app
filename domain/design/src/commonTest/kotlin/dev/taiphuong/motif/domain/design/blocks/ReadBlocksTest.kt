package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReadBlocksTest {
    @Test
    fun `lines with panels and pairs and repeated kinds become rows in their order`() {
        val lines = """
            label: Night train 482
            art: 🍜 || title: Rest the eggs
            > versus: Oslo | 22:05 | Bergen | 06:51
            > cells: Coach | Berth
            > cells: 14 | 32, lower
            cells: 15 | 7
            them: The tomatoes are red.
            me: How many?
            button: Show the ticket
        """.trimIndent()

        val expected = listOf(
            row(Block(BlockKind.CAPTION, listOf(listOf("Night train 482")))),
            row(
                Block(BlockKind.PICTURE, listOf(listOf("🍜"))),
                Block(BlockKind.HEADING, listOf(listOf("Rest the eggs"))),
            ),
            row(Block(BlockKind.TWO_SIDES, listOf(listOf("Oslo", "22:05", "Bergen", "06:51"))), isOnPanel = true),
            row(
                Block(BlockKind.TABLE, listOf(listOf("Coach", "Berth"), listOf("14", "32, lower"))),
                isOnPanel = true,
            ),
            row(Block(BlockKind.TABLE, listOf(listOf("15", "7")))),
            row(
                Block(
                    BlockKind.CHAT,
                    listOf(listOf("them", "The tomatoes are red."), listOf("me", "How many?")),
                ),
            ),
            row(Block(BlockKind.BUTTON, listOf(listOf("Show the ticket")))),
        )
        assertEquals(BlockArrangement(ComponentType.SCREEN, expected), readBlocks(lines, ComponentType.SCREEN))
    }

    @Test
    fun `every line of a card is on its panel`() {
        val card = readBlocks("title: Olive\nbutton: I saw Olive", ComponentType.CARD)

        assertEquals(listOf(true, true), card?.rows?.map { it.isOnPanel })
    }

    @Test
    fun `unknown kinds and lines with too few values and double lines are dropped`() {
        val lines = """
            Here is your screen
            video: Cats
            versus: Owls | 58
            title:
            bars: none
            stars: many
            tags: Duet
            tags: Duet
            text: Two minutes are enough.
        """.trimIndent()

        assertEquals(
            listOf(BlockKind.TAGS, BlockKind.TEXT),
            readBlocks(lines, ComponentType.SCREEN)?.rows?.map { it.blocks.single().kind },
        )
    }

    @Test
    fun `line 15 is dropped`() {
        val lines = (1..15).joinToString("\n") { "title: Heading $it" }

        val headings = readBlocks(lines, ComponentType.SCREEN)?.rows?.map { it.blocks.single().value(0) }

        assertEquals((1..14).map { "Heading $it" }, headings)
    }

    @Test
    fun `braces leave a text and it ends after 160 characters`() {
        assertEquals(listOf("the tide"), valuesOf("text: {the} tide}"))
        assertEquals(listOf("a".repeat(160)), valuesOf("text: ${"a".repeat(161)}"))
        assertEquals(listOf("a".repeat(159)), valuesOf("text: ${"a".repeat(159)}🍜"))
    }

    @Test
    fun `a picture without an emoji is left out and a row without one keeps its text`() {
        assertNull(valuesOf("art: bowl"))
        assertNull(valuesOf("art: 🍜 bowl"))
        assertNull(valuesOf("art: -"))
        assertEquals(listOf("☕"), valuesOf("art: ☕"))
        assertEquals(listOf("", "Rice", "2 cups"), valuesOf("item: Rice | 2 cups"))
        assertEquals(listOf("", "Rice"), valuesOf("item: Rice"))
        assertEquals(listOf("", "Rice"), valuesOf("item: | Rice"))
        assertEquals(listOf("🍚", "Rice"), valuesOf("item: 🍚 | Rice"))
    }

    @Test
    fun `an emoji that came after Android 12 is left out`() {
        val face = "\uD83E\uDEE0"
        val jellyfish = "\uD83E\uDEBC"

        assertNull(valuesOf("art: $face"))
        assertEquals(listOf("", "Sea"), valuesOf("item: $jellyfish | Sea"))
        assertEquals(listOf("Sea", "🏠 Home"), valuesOf("nav: $jellyfish Sea | 🏠 Home"))
        assertEquals(listOf("🫖"), valuesOf("art: 🫖"))
    }

    @Test
    fun `a new emoji goes with its skin tone and with every emoji that is joined to it`() {
        val heartHands = "\uD83E\uDEF6"
        val skinTone = "\uD83C\uDFFD"
        val woman = "\uD83D\uDC69"
        val joiner = "\u200D"
        val waving = "\uD83D\uDC4B$skinTone"
        val astronaut = "$woman$joiner\uD83D\uDE80"

        assertNull(valuesOf("art: $heartHands$skinTone"))
        assertNull(valuesOf("art: $woman$skinTone$joiner$heartHands$skinTone"))
        assertNull(valuesOf("art: $heartHands$joiner$woman"))
        assertEquals(listOf("", "Thanks"), valuesOf("item: $heartHands$skinTone | Thanks"))
        assertEquals(listOf(waving), valuesOf("art: $waving$heartHands"))
        assertEquals(listOf(astronaut), valuesOf("art: $astronaut"))
    }

    @Test
    fun `a keycap is an emoji and a plain digit is none`() {
        val one = "1\uFE0F\u20E3"

        assertEquals(listOf(one), valuesOf("art: $one"))
        assertEquals(
            listOf(one, "Boil water", "One pot", "3 min"),
            valuesOf("item: $one | Boil water | One pot | 3 min"),
        )
        assertNull(valuesOf("art: $one step"))
        assertEquals(listOf("", "1", "Boil water"), valuesOf("item: 1 | Boil water"))
    }

    @Test
    fun `a row with too many values joins the middle ones and keeps its last value`() {
        assertEquals(
            listOf("", "Sea", "Camp, Most votes", "18 of 45"),
            valuesOf("item: Sea | Camp | Most votes | 18 of 45"),
        )
        assertEquals(listOf("", "Sea", "Camp", "18"), valuesOf("item: Sea | Camp | | 18"))
        assertEquals(listOf("🍚", "Rice", "white, dry", "2 cups"), valuesOf("item: 🍚 | Rice | white | dry | 2 cups"))
        assertEquals(listOf("", "Sea", "Camp", "18"), valuesOf("item: Sea | Camp | 18"))
    }

    @Test
    fun `numbers and states are repaired`() {
        val repaired = mapOf(
            "ring: 300% | asleep" to listOf("100", "asleep"),
            "progress: soon | Boarding" to listOf("50", "Boarding"),
            "slider: Tempo | 640" to listOf("Tempo", "100"),
            "stars: 9 of 10" to listOf("5"),
            "stars: 4.5" to listOf("4.5"),
            "bars: 1 2 3 4 5 6 7 8 9 10 11 12 13" to (1..12).map { "$it" },
            "curve: 2.5 | 5 | 4" to listOf("2.5", "5", "4"),
            "stepper: Eggs" to listOf("Eggs", "1"),
            "days: February | 31" to listOf("February", "28"),
            "switch: Light" to listOf("Light", "on"),
            "switch: Light | OFF" to listOf("Light", "off"),
            "check: Passport | Done" to listOf("Passport", "done"),
            "check: Swimsuit" to listOf("Swimsuit", "open"),
        )

        repaired.forEach { (line, values) -> assertEquals(values, valuesOf(line), line) }
    }

    @Test
    fun `one written number stays one value of a chart`() {
        val written = mapOf(
            "curve: 1.085 1.092 1.101" to listOf("1.085", "1.092", "1.101"),
            "bars: 1,200 900 1,450.5" to listOf("1200", "900", "1450.5"),
            "bars: 1,200,000 12,45 7,1234" to listOf("1200000", "12", "45", "7", "1234"),
            "curve: -5°C 0 -2.5" to listOf("-5", "0", "-2.5"),
            "curve: 3-5" to listOf("3", "5"),
        )

        written.forEach { (line, values) -> assertEquals(values, valuesOf(line), line) }
    }

    @Test
    fun `percent and stars start at 0 and stars have at most 4 characters`() {
        assertEquals(listOf("0"), valuesOf("ring: -20%"))
        assertEquals(listOf("Tempo", "0"), valuesOf("slider: Tempo | -3"))
        assertEquals(listOf("0"), valuesOf("stars: -2"))
        assertEquals(listOf("4.13"), valuesOf("stars: 4.12789"))
        assertEquals(listOf("5"), valuesOf("stars: 4.99999"))
    }

    @Test
    fun `a number with very many digits stays a number that can be drawn`() {
        val digits = "9".repeat(150)

        assertEquals(listOf("999999999", "-999999999"), valuesOf("curve: $digits | -$digits"))
        assertEquals(listOf("100"), valuesOf("ring: $digits"))
        assertEquals(listOf("5"), valuesOf("stars: $digits"))
        assertEquals(true, valuesOf("bars: 1.$digits 2")?.first()?.toFloat()?.isFinite())
    }

    @Test
    fun `nothing readable gives no arrangement`() {
        assertNull(readBlocks("", ComponentType.SCREEN))
        assertNull(readBlocks("I can't design that.\n\n{}", ComponentType.SCREEN))
    }

    @Test
    fun `the first row of a table is a header only without a digit`() {
        assertEquals(true, blockOf("cells: Coach | Berth")?.hasHeaderRow)
        assertEquals(false, blockOf("cells: Coach | 14")?.hasHeaderRow)
    }

    private fun row(vararg blocks: Block, isOnPanel: Boolean = false) = BlockRow(blocks.toList(), isOnPanel)

    private fun blockOf(line: String): Block? =
        readBlocks(line, ComponentType.SCREEN)?.rows?.single()?.blocks?.single()

    private fun valuesOf(line: String): List<String>? = blockOf(line)?.lines?.single()
}
