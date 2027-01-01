package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.placementProblems
import dev.taiphuong.motif.core.testing.fixture.screenSizes
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.blocks.toLines
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val LIMIT_OF_THE_REAL_REPLIES = 220

class ArrangedReplyTest {
    @Test
    fun `each of the 52 real replies for Create gives a design with five colors that fits each screen`() {
        val replies = firstScreens + moreScreens + components
        assertEquals(52, replies.size)

        replies.forEach { real ->
            val design = checkNotNull(real.read(asksForColors = true)) { real.text }

            assertEquals(colorNames, design.colors.keys.toList(), real.text)
            assertEquals(emptyList(), problemsOnEachScreen(design.blocks), real.text)
        }
    }

    @Test
    fun `each of the 8 real replies for Feed gives a design that fits each screen`() {
        assertEquals(8, screensOfFeed.size)

        screensOfFeed.forEach { real ->
            val design = checkNotNull(real.read(asksForColors = false)) { real.text }

            assertEquals(emptyMap(), design.colors, real.text)
            assertEquals(emptyList(), problemsOnEachScreen(design.blocks), real.text)
        }
    }

    @Test
    fun `each row of the real poll keeps its votes as its value`() {
        val poll = moreScreens.first { "Spring Adventure Poll" in it.reply }

        val blocks = checkNotNull(poll.read(asksForColors = true)).blocks.rows.flatMap { it.blocks }

        val rows = blocks.filter { it.kind == BlockKind.LIST }.flatMap { it.lines }
        assertTrue(rows.isNotEmpty())
        rows.forEach { row -> assertTrue(row.size == 4 && "of 45" in row.last(), "$row") }
    }

    @Test
    fun `a second name ends the reply also when it is on a panel`() {
        val reply = "> name: Tide\n> title: Low\n> big: 1 m\n> text: Go.\n> name: Tide\n> text: Again."

        val design = read(reply)

        assertEquals("Tide", design?.name)
        assertEquals(listOf("> title: Low", "> big: 1 m", "> text: Go."), design?.blocks?.toLines())
    }

    @Test
    fun `a second heading ends the reply also when it is beside a picture`() {
        val reply = "name: Tide\nart: 🌊 || title: Low\nbig: 1 m\nart: 🌙 || title: High\ntext: Again."

        assertEquals(listOf("art: 🌊 || title: Low", "big: 1 m"), read(reply)?.blocks?.toLines())
    }

    @Test
    fun `a reply at its limit loses its last line and one below it or without numbers keeps it`() {
        val text = "name: Tide\ntitle: Low\nbutton: Set an al"

        assertEquals("name: Tide\ntitle: Low", EngineReply.Text(text, stats(outputTokens = 110)).wholeLines(110))
        assertEquals(text, EngineReply.Text(text, stats(outputTokens = 109)).wholeLines(110))
        assertEquals(text, EngineReply.Text(text, stats = null).wholeLines(110))
    }

    @Test
    fun `a reply without a name or with two blocks or without the main block of its type is refused`() {
        assertNull(read("title: Low\nbig: 1 m\ntext: Go."))
        assertNull(read("name:\ntitle: Low\nbig: 1 m\ntext: Go."))
        assertNull(read("name: Tide\ntitle: Low\nbig: 1 m"))
        assertNull(read("name: Tide\ntitle: Low\nbig: 1 m\ntext: Go.", ComponentType.BUTTON))
        assertNull(read("I can't design that."))
    }

    @Test
    fun `an action with a text that is already there goes and another one stays`() {
        val once = listOf("title: Cockpit", "big: 12 km", "button: Thrust")

        assertEquals(once, linesOf("button: Thrust\n> button: THRUST"))
        assertEquals(once, linesOf("button: Thrust || button: Thrust"))
        assertEquals(once, linesOf("button: Thrust\nlink: thrust"))
        assertEquals(once + "link: Land", linesOf("button: Thrust\nlink: Land"))
        assertEquals(once.dropLast(1) + "button: Thrust || button: Land", linesOf("button: Thrust || button: Land"))
    }

    @Test
    fun `a link before the button with its text goes and the button stays`() {
        val button = read("name: Taco\nlink: Order\nbutton: Order", ComponentType.BUTTON)
        val input = read("name: Note\ninput: Your name\nlink: Send\nbutton: Send", ComponentType.INPUT)

        assertEquals(listOf("button: Order"), button?.blocks?.toLines())
        assertEquals(listOf("input: Your name", "button: Send"), input?.blocks?.toLines())
        assertEquals(listOf("title: Cockpit", "big: 12 km", "button: Thrust"), linesOf("link: thrust\nbutton: Thrust"))
        assertEquals(listOf("title: Cockpit", "big: 12 km", "link: Land"), linesOf("link: Land\n> link: LAND"))
    }

    @Test
    fun `a block that is already there goes and the rows around it stay one list`() {
        val lines = linesOf("item: 🌊 | Tide\n> big: 12 km\nitem: 🌙 | Moon\ntext: Go. || big: 12 km")

        assertEquals(listOf("title: Cockpit", "big: 12 km", "item: 🌊 | Tide", "item: 🌙 | Moon", "text: Go."), lines)
        val list = read("name: A\nbig: 1\nitem: 🌊 | Tide\n> big: 1\nitem: 🌙 | Moon\ntext: Go.")?.blocks?.rows?.get(1)
        assertEquals(2, list?.blocks?.single()?.lines?.size)
    }

    @Test
    fun `equal rows inside one table stay`() {
        val lines = linesOf("cells: Oxygen | 80\ncells: Oxygen |80\nbutton: Thrust")

        assertEquals(2, lines?.count { it == "cells: Oxygen | 80" })
    }

    @Test
    fun `a long name is cut to 60 characters`() {
        val reply = "name: ${"Tide ".repeat(40)}\ntitle: Low\nbig: 1 m\ntext: Go."

        assertEquals("Tide ".repeat(12).trim(), read(reply)?.name)
    }

    @Test
    fun `a component keeps only the blocks of its type and one kind of rows`() {
        val packingList = components.first { it.type == ComponentType.LIST }

        val design = packingList.read(asksForColors = true)

        assertEquals(setOf(BlockKind.CAPTION, BlockKind.LIST), design?.blocks?.kinds)
    }

    @Test
    fun `the first five colors are read in their order and fewer than five are none`() {
        val blocks = "title: Low\nbig: 1 m\ntext: Go."
        val colors = "#000001 #000002 #000003 #000004 #000005"
        val expected = colorNames.zip(colors.split(' ').map { TokenValue.Color(it) }).toMap()

        assertEquals(expected, read("name: Tide\ncolors: $colors #000006\n$blocks", asksForColors = true)?.colors)
        assertEquals(emptyMap(), read("name: Tide\ncolors: #000001 red\n$blocks", asksForColors = true)?.colors)
    }

    @Test
    fun `real replies of each widget kind become widgets of that kind`() {
        val replies = mapOf(
            WidgetKind.CLOCK to "name: Nocturne Glow\nart: 🦉\nlabel: Deep shadows",
            WidgetKind.DATE to "name: Kitty Date\ncolors: #FDEE99 #FFD966 #B3B3B3 #6B5B9F #FFFFFF\nart: 🐈",
            WidgetKind.MONTH to
                "name: Garden Bloom\ncolors: #E0F7FA #FFFFFF #64FFDA #FFEB3B #4CAF50\nart: 🌱\nlabel: Grow and thrive",
            WidgetKind.WEATHER to "name: Lisbon Breeze\ncolors: #ADD8E6 #FFFFFF #4682B4 #778899 #A9A9A9\nlabel: Lisbon",
            WidgetKind.COUNTDOWN to
                "name: Wedding Countdown\ncolors: #F0F8FF #FFFFFF #A9CCE3 #B0E0E6 #34495E\nart: 💍\nlabel: days to the wedding",
            WidgetKind.PROGRESS to "name: Turtle Progress\ncolors: #AEC6CF #D1E7FF #4299F7 #F0F7FF #E0F2F7\nart: 🐢",
            WidgetKind.QUOTE to """
                name: Ocean Whispers
                colors: #0077B6 #ADD8E6 #33AFFF #1E88E5 #F0F8FF
                art: 🌊
                label: Daily Tide
                title: Endless blue invites deep reflection.
                title: Waves speak secrets only the water hears.
                title: Salt air cleanses every weary thought.
                title: The horizon pulls the restless soul home.
                title: Beneath the surface, a silent world waits.
                title: Current guides the journey to the edge.
                title: Peace settles where the vastness begins.
            """.trimIndent(),
        )

        WidgetKind.entries.forEach { kind ->
            val request = ArrangeRequest(ComponentType.WIDGET, "widget", asksForColors = true, RequestedBy.USER, kind)
            val arranged = checkNotNull(readArrangedReply(replies.getValue(kind), request)) { kind.name }

            assertEquals(ComponentType.WIDGET, arranged.blocks.type, kind.name)
            assertEquals(kind, arranged.blocks.widget, kind.name)
        }
    }

    @Test
    fun `a quote keeps its lines and cuts off a second design at the second name`() {
        val reply = """
            name: Ocean Whispers
            art: 🌊
            label: Daily Tide
            title: Endless blue invites deep reflection.
            title: Waves speak secrets only the water hears.
            title: Salt air cleanses every weary thought.
            name: Second Widget
            title: Should not appear.
        """.trimIndent()
        val request =
            ArrangeRequest(ComponentType.WIDGET, "sea quote", asksForColors = false, RequestedBy.USER, WidgetKind.QUOTE)

        val arranged = checkNotNull(readArrangedReply(reply, request))
        val lines = arranged.blocks.rows.flatMap { it.blocks }.single { it.kind == BlockKind.HEADING }.lines

        assertEquals("Ocean Whispers", arranged.name)
        assertEquals(3, lines.size)
    }

    private fun linesOf(lines: String): List<String>? =
        read("name: Ship\ntitle: Cockpit\nbig: 12 km\n$lines")?.blocks?.toLines()

    private fun problemsOnEachScreen(blocks: BlockArrangement): List<String> =
        (screenSizes + pageSizeOf(blocks.type)).distinct().flatMap { placementProblems(blocks, it) }

    private fun RealReply.read(asksForColors: Boolean) = read(
        EngineReply.Text(reply, stats(outputTokens)).wholeLines(LIMIT_OF_THE_REAL_REPLIES),
        type,
        asksForColors,
    )

    private fun read(reply: String, type: ComponentType = ComponentType.SCREEN, asksForColors: Boolean = false) =
        readArrangedReply(reply, ArrangeRequest(type, "the tide", asksForColors, RequestedBy.USER))

    private fun stats(outputTokens: Int) = ReplyStats(outputTokens, tokensPerSecond = 20.0, firstTokenMillis = 1)
}
