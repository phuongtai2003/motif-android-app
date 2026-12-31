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

private val emojiAfterVersion13 = listOf(
    0x1F6DC..0x1F6DF,
    0x1F7F0..0x1F7F0,
    0x1F979..0x1F979,
    0x1F9CC..0x1F9CC,
    0x1FA75..0x1FA77,
    0x1FA7B..0x1FA7F,
    0x1FA87..0x1FA8F,
    0x1FAA9..0x1FAAF,
    0x1FAB7..0x1FABF,
    0x1FAC3..0x1FACF,
    0x1FAD7..0x1FAFF,
)

private class TypeRule(val lines: IntRange, val mustHave: List<Set<BlockKind>>, val mayHave: Set<BlockKind>)

private val rules = mapOf(
    ComponentType.SCREEN to TypeRule(
        lines = 5..10,
        mustHave = listOf(setOf(BlockKind.HEADING, BlockKind.BIG_VALUE)),
        mayHave = BlockKind.entries.toSet(),
    ),
    ComponentType.CARD to TypeRule(
        lines = 3..5,
        mustHave = listOf(setOf(BlockKind.HEADING)),
        mayHave = setOf(
            BlockKind.PICTURE,
            BlockKind.CAPTION,
            BlockKind.TEXT,
            BlockKind.STARS,
            BlockKind.PLAYER,
            BlockKind.TAGS,
            BlockKind.SWITCH,
            BlockKind.BUTTON,
        ),
    ),
    ComponentType.BUTTON to TypeRule(
        lines = 1..2,
        mustHave = listOf(setOf(BlockKind.BUTTON)),
        mayHave = setOf(BlockKind.SECOND_BUTTON, BlockKind.CAPTION),
    ),
    ComponentType.INPUT to TypeRule(
        lines = 2..3,
        mustHave = listOf(setOf(BlockKind.FIELD)),
        mayHave = setOf(BlockKind.CAPTION, BlockKind.TAGS, BlockKind.BUTTON),
    ),
    ComponentType.TOGGLE to TypeRule(
        lines = 1..2,
        mustHave = listOf(setOf(BlockKind.SWITCH, BlockKind.CHOICE)),
        mayHave = setOf(BlockKind.CAPTION),
    ),
    ComponentType.NAVIGATION to TypeRule(
        lines = 1..1,
        mustHave = listOf(setOf(BlockKind.NAVIGATION)),
        mayHave = emptySet(),
    ),
    ComponentType.LIST to TypeRule(
        lines = 3..6,
        mustHave = listOf(setOf(BlockKind.LIST, BlockKind.CHECKLIST, BlockKind.TABLE)),
        mayHave = setOf(BlockKind.HEADING, BlockKind.CAPTION),
    ),
    ComponentType.CHART to TypeRule(
        lines = 2..4,
        mustHave = listOf(setOf(BlockKind.BARS, BlockKind.CURVE, BlockKind.RING)),
        mayHave = setOf(BlockKind.HEADING, BlockKind.CAPTION, BlockKind.BIG_VALUE),
    ),
    ComponentType.LOADER to TypeRule(
        lines = 1..2,
        mustHave = listOf(setOf(BlockKind.LOADER)),
        mayHave = setOf(BlockKind.CAPTION),
    ),
    ComponentType.DATE_PICKER to TypeRule(
        lines = 1..3,
        mustHave = listOf(setOf(BlockKind.CALENDAR)),
        mayHave = setOf(BlockKind.CAPTION, BlockKind.BUTTON),
    ),
    ComponentType.EMPTY_STATE to TypeRule(
        lines = 3..4,
        mustHave = listOf(setOf(BlockKind.HEADING), setOf(BlockKind.PICTURE)),
        mayHave = setOf(BlockKind.TEXT, BlockKind.BUTTON),
    ),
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
            val rule = rules.getValue(design.blocks.type)
            val kinds = design.blocks.kinds

            assertTrue(lines.size in rule.lines, "${design.title} has ${lines.size} lines")
            assertTrue(rule.mustHave.all { choices -> kinds.any { it in choices } }, "${design.title}: $kinds")
            assertEquals(emptySet(), kinds - rule.mustHave.flatten().toSet() - rule.mayHave, design.title)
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
    fun `every emoji is one that Android 12 has`() = designs.forEach { design ->
        val text = design.blocks.toLines().joinToString()

        assertTrue(EMOJI_JOINER !in text, design.title)
        text.codePoints().forEach { code ->
            assertTrue(emojiAfterVersion13.none { code in it }, "${design.title}: ${code.toString(16)}")
        }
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

    private fun String.codePoints(): List<Int> = indices.filterNot { this[it].isLowSurrogate() }.map { index ->
        val high = this[index]
        if (high.isHighSurrogate()) {
            0x10000 + ((high.code - 0xD800) shl 10) + (this[index + 1].code - 0xDC00)
        } else {
            high.code
        }
    }
}
