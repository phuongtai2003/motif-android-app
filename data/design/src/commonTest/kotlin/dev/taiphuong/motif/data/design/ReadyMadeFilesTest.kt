package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.placementProblems
import dev.taiphuong.motif.core.testing.fixture.screenSizes
import dev.taiphuong.motif.data.design.mapper.asObject
import dev.taiphuong.motif.data.design.mapper.asText
import dev.taiphuong.motif.data.design.mapper.list
import dev.taiphuong.motif.data.design.mapper.parseReadyMade
import dev.taiphuong.motif.data.design.mapper.parseThemeTexts
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.fitIntoPage
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.blocks.toLines
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.rule.blocks
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

private const val SCREENS_OF_A_THEME = 4
private const val DESIGNS_OF_ANOTHER_TYPE = 2
private const val FEWEST_KINDS_OF_A_SCREEN = 4
private const val WORDS_OF_A_TITLE = 2
private const val LONGEST_CAPTION = 18
private const val LONGEST_WORD_OF_A_CITY = 7
private const val LINES_OF_A_QUOTE = 7
private const val LONGEST_LINE_OF_A_QUOTE = 45
private const val EMOJI_JOINER = '\u200D'

private val longestTexts = mapOf(
    BlockKind.HEADING to 32,
    BlockKind.TEXT to 110,
    BlockKind.BUTTON to 26,
    BlockKind.FIELD to 24,
    BlockKind.SWITCH to 26,
    BlockKind.TAGS to 17,
    BlockKind.TABLE to 16,
)

private val linesOfType = mapOf(
    ComponentType.SCREEN to 5..10,
    ComponentType.WIDGET to 1..9,
    ComponentType.CARD to 3..5,
    ComponentType.BUTTON to 1..2,
    ComponentType.INPUT to 2..3,
    ComponentType.TOGGLE to 1..2,
    ComponentType.NAVIGATION to 1..1,
    ComponentType.LIST to 3..6,
    ComponentType.CHART to 2..4,
    ComponentType.LOADER to 1..2,
    ComponentType.DATE_PICKER to 1..3,
    ComponentType.EMPTY_STATE to 3..4,
)

class ReadyMadeFilesTest {
    private val designs = readReadyMade()
    private val widgets = designs.filter { it.blocks.type == ComponentType.WIDGET }
    private val designsOnPages = designs - widgets.toSet()
    private val writtenLines = READY_MADE_JSON_BY_FILE.values.flatMap { json ->
        Json.parseToJsonElement(json).asObject("a file").list("designs").map { design ->
            design.asObject("a design").list("lines").map { it.asText("a line") }
        }
    }

    @Test
    fun `each theme has 4 screens and each kind of widget once and 2 designs of each other type`() {
        val themes = parseThemeTexts(THEME_TEXTS_JSON).themes.map { it.name }

        assertEquals(themes.sorted(), READY_MADE_JSON_BY_FILE.keys.map { it.removeSuffix(".json") })
        themes.forEach { theme ->
            val counts = designs.filter { it.theme == theme }.groupingBy { it.blocks.type }.eachCount()
            val expected = ComponentType.entries.associateWith { type ->
                when (type) {
                    ComponentType.SCREEN -> SCREENS_OF_A_THEME
                    ComponentType.WIDGET -> WidgetKind.entries.size
                    else -> DESIGNS_OF_ANOTHER_TYPE
                }
            }
            assertEquals(expected, counts, theme)
            assertEquals(WidgetKind.entries, widgets.filter { it.theme == theme }.map { it.blocks.widget }, theme)
        }
    }

    @Test
    fun `titles have two words or more and no title or subject is there twice`() {
        val titles = designs.map { it.title.lowercase() }
        val subjects = designs.map { it.subject.lowercase() }

        assertEquals(titles.distinct(), titles)
        assertEquals(subjects.distinct(), subjects)
        titles.forEach { assertTrue(it.split(' ').size >= WORDS_OF_A_TITLE, it) }
    }

    @Test
    fun `every line is read and nothing of it is lost`() {
        designs.zip(writtenLines).forEach { (design, lines) ->
            assertEquals(lines, design.blocks.toLines(), design.title)
        }
    }

    @Test
    fun `a line that nobody can read names its theme and its design`() {
        val json = """{ "designs": [
            { "type": "card", "subject": "a cat", "title": "Loud Cat", "lines": ["title: Hi", "purr: 3"] }
        ] }"""

        val failure = assertFailsWith<IllegalArgumentException> { parseReadyMade("nature", json) }

        assertEquals("Theme nature: Loud Cat: the line \"purr: 3\" can't be read", failure.message)
    }

    @Test
    fun `every design fits on its page as it is written`() = designsOnPages.forEach { design ->
        assertEquals(design.blocks, design.blocks.fitIntoPage(), design.title)
    }

    @Test
    fun `no block overlaps another or leaves the page on a phone and foldable and tablet and turned phone`() {
        val misplaced = designsOnPages.flatMap { design ->
            val random = Random(design.title.hashCode())
            val randomLooks = design.blocks.copy(looks = design.blocks.kinds.associateWith { it.looks.random(random) })
            (screenSizes + pageSizeOf(design.blocks.type)).distinct().flatMap { size ->
                listOf(design.blocks, randomLooks).flatMap { placementProblems(it, size) }
                    .map { "${design.title}: $it" }
            }
        }

        assertEquals(emptyList(), misplaced)
    }

    @Test
    fun `every design has what its type must have and nothing else`() {
        designs.zip(writtenLines).forEach { (design, lines) ->
            val type = design.blocks.type
            val (main, others) = type.blocks
            val kinds = design.blockList().map { it.kind }.toSet()

            assertTrue(lines.size in linesOfType.getValue(type), "${design.title} has ${lines.size} lines")
            assertTrue(main.isEmpty() || kinds.any { it in main }, design.title)
            assertEquals(emptySet(), kinds - (main + others).toSet(), design.title)
        }
    }

    @Test
    fun `every screen has a heading or a big value and every empty state has a heading`() = designs.forEach { design ->
        val kinds = design.blocks.kinds

        when (design.blocks.type) {
            ComponentType.SCREEN -> assertTrue(BlockKind.HEADING in kinds || BlockKind.BIG_VALUE in kinds, design.title)
            ComponentType.EMPTY_STATE -> assertTrue(BlockKind.HEADING in kinds, design.title)
            else -> Unit
        }
    }

    @Test
    fun `the screens use every kind and no two have the same kinds in the same order`() {
        val screens = designs.filter { it.blocks.type == ComponentType.SCREEN }
        val kindsInOrder = screens.map { screen -> screen.blockList().map { it.kind } }

        assertEquals(BlockKind.entries.toSet(), kindsInOrder.flatten().toSet())
        assertEquals(kindsInOrder.distinct(), kindsInOrder)
        screens.forEach { assertTrue(it.blocks.kinds.size >= FEWEST_KINDS_OF_A_SCREEN, it.title) }
    }

    @Test
    fun `texts are short enough and stars are whole and a bar has 3 to 5 places`() = designs.forEach { design ->
        design.blockList().forEach { block ->
            longestTexts[block.kind]?.takeIf { design.blocks.widget == null }?.let { longest ->
                block.lines.flatten().forEach { assertTrue(it.length <= longest, "${design.title}: $it") }
            }
            if (block.kind == BlockKind.STARS) assertTrue(block.value(0).toIntOrNull() in 1..5, design.title)
            if (block.kind == BlockKind.NAVIGATION) assertTrue(block.lines.single().size in 3..5, design.title)
        }
    }

    @Test
    fun `no emoji is put together from others`() = writtenLines.flatten().forEach { line ->
        assertTrue(EMOJI_JOINER !in line, line)
    }

    @Test
    fun `the widgets of a theme and those of a kind have different pictures`() {
        val widgetsWithPicture = widgets.filter { it.blocks.widget != WidgetKind.WEATHER }

        (widgetsWithPicture.groupBy { it.theme } + widgetsWithPicture.groupBy { it.blocks.widget }).forEach {
            val pictures = it.value.map { widget -> widget.textsOf(BlockKind.PICTURE) }
            assertEquals(pictures.distinct(), pictures, "${it.key}")
        }
    }

    @Test
    fun `a widget has a short caption and a city short words and a quote 7 lines of its own`() {
        widgets.forEach { widget ->
            widget.textsOf(BlockKind.CAPTION).forEach { assertTrue(it.length <= LONGEST_CAPTION, widget.title) }
        }
        val cities = widgetsOfKind(WidgetKind.WEATHER).flatMap { it.textsOf(BlockKind.CAPTION) }
        assertEquals(cities.distinct(), cities)
        cities.flatMap { it.split(' ') }.forEach { assertTrue(it.length <= LONGEST_WORD_OF_A_CITY, it) }
        val quotes = widgetsOfKind(WidgetKind.QUOTE).map { it.textsOf(BlockKind.HEADING) }
        quotes.forEach { assertEquals(LINES_OF_A_QUOTE, it.size) }
        assertEquals(quotes.flatten().distinct(), quotes.flatten())
        quotes.flatten().forEach { assertTrue(it.length <= LONGEST_LINE_OF_A_QUOTE, it) }
    }

    @Test
    fun `a widget without one of its blocks or of an unknown kind names its theme and its design`() {
        val failures = listOf("clock", "toaster").map { kind ->
            val json = """{ "designs": [
                { "type": "widget", "widget": "$kind", "subject": "a cat", "title": "Loud Cat", "lines": ["art: 🐈"] }
            ] }"""
            assertFailsWith<IllegalArgumentException> { parseReadyMade("nature", json) }.message
        }

        assertEquals(
            listOf<String?>(
                "Theme nature: Loud Cat: a block of the widget is missing",
                "Theme nature: Loud Cat: unknown widget \"toaster\"",
            ),
            failures,
        )
    }

    private fun widgetsOfKind(kind: WidgetKind) = widgets.filter { it.blocks.widget == kind }

    private fun ReadyMade.textsOf(kind: BlockKind): List<String> =
        blockList().filter { it.kind == kind }.flatMap { it.lines.flatten() }

    private fun ReadyMade.blockList(): List<Block> = blocks.rows.flatMap { it.blocks }
}
