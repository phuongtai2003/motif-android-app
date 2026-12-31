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
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.fitIntoPage
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.rule.blocks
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
    private val writtenLines = READY_MADE_JSON_BY_FILE.values.flatMap { json ->
        Json.parseToJsonElement(json).asObject("a file").list("designs").map { design ->
            design.asObject("a design").list("lines").map { it.asText("a line") }
        }
    }

    @Test
    fun `each theme has 4 screens and 2 designs of each other type`() {
        val themes = parseThemeTexts(THEME_TEXTS_JSON).themes.map { it.name }

        assertEquals(themes.sorted(), READY_MADE_JSON_BY_FILE.keys.map { it.removeSuffix(".json") })
        themes.forEach { theme ->
            val counts = designs.filter { it.theme == theme }.groupingBy { it.blocks.type }.eachCount()
            val expected = ComponentType.entries.associateWith { type ->
                if (type == ComponentType.SCREEN) SCREENS_OF_A_THEME else DESIGNS_OF_ANOTHER_TYPE
            }
            assertEquals(expected, counts, theme)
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
    fun `every design fits on its page as it is written`() = designs.forEach { design ->
        assertEquals(design.blocks, design.blocks.fitIntoPage(), design.title)
    }

    @Test
    fun `no block overlaps another or leaves the page on a phone and foldable and tablet and turned phone`() {
        val misplaced = designs.flatMap { design ->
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

            assertTrue(lines.size in linesOfType.getValue(type), "${design.title} has ${lines.size} lines")
            assertTrue(main.isEmpty() || design.blocks.kinds.any { it in main }, design.title)
            assertEquals(emptySet(), design.blocks.kinds - (main + others).toSet(), design.title)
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
            longestTexts[block.kind]?.let { longest ->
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

    private fun ReadyMade.blockList(): List<Block> = blocks.rows.flatMap { it.blocks }

    private fun BlockArrangement.toLines(): List<String> = rows.flatMap { row ->
        val mark = if (row.isOnPanel && type != ComponentType.CARD) "> " else ""
        val lineCount = row.blocks.maxOf { it.lines.size }
        (0 until lineCount).map { index -> mark + row.blocks.joinToString(" || ") { it.lineText(index) } }
    }

    private fun Block.lineText(index: Int): String {
        val values = lines[index]
        return when (kind) {
            BlockKind.CHAT -> "${values[0]}: ${values[1]}"
            BlockKind.BARS, BlockKind.CURVE -> "${kind.lineKeys.first()}: ${values.joinToString(" ")}"
            else -> "${kind.lineKeys.first()}: ${values.joinToString(" | ")}"
        }
    }
}
