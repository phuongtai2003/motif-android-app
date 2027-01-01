package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import kotlin.math.ceil
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FitIntoPageTest {
    private val crowdedLines = (1..3).joinToString("\n") { part ->
        """
        title: The complete plan for part $part of the summer party at the old harbor warehouse
        > big: $part,234 m | High tide on Saturday
        > ring: 8$part | 7 h 12 min asleep
        > item: 🥗 | Potato salad without mayonnaise | Enough for everybody | Magdalena $part
        """.trimIndent()
    }
    private val narrowFont = CountLines { text, size, width, _ -> ceil(text.length * size * 0.4f / width).toInt() }
    private val commonFont = CountLines { text, size, width, _ -> ceil(text.length * size * 0.55f / width).toInt() }

    @Test
    fun `blocks that don't fit leave from the end`() {
        typesKnownToModels.forEach { type ->
            val crowded = checkNotNull(readBlocks(crowdedLines, type))

            val fitted = crowded.fitIntoPage()

            assertTrue(fitted.rows.size in 1 until crowded.rows.size, "$type keeps ${fitted.rows.size}")
            assertEquals(crowded.rows.take(fitted.rows.size), fitted.rows)
        }
    }

    @Test
    fun `what stays has 75 percent of its size with any font and space and look`() {
        val random = Random(9)
        val arrangements = sampleBlocks.map { it.arrangement } +
            typesKnownToModels.map { checkNotNull(readBlocks(crowdedLines, it)) }
        arrangements.map { it.fitIntoPage() }.forEach { arrangement ->
            val page = pageSizeOf(arrangement.type)
            listOf(narrowFont, commonFont, guessLinesInWidestFont).forEach { font ->
                (8..32).forEach { space ->
                    val looks = arrangement.withRandomLooks(random)
                    val scale = placeBlocks(looks, space, page.width, page.height, font).scale
                    assertTrue(scale >= 0.75f, "scale $scale with space $space: $looks")
                }
            }
        }
    }

    @Test
    fun `every sample keeps all its blocks`() {
        sampleBlocks.forEach { assertEquals(it.arrangement, it.arrangement.fitIntoPage(), it.title) }
    }

    @Test
    fun `a list that is too long keeps its first rows and 75 percent of its size`() {
        val songs = (1..12).map { "item: 🎧 | Window Seat $it | Low Tide Radio | 3:$it" }
        val withHeading = listOf("title: For a rainy bus ride") + songs.take(7)

        listOf(withHeading, songs).forEach { lines ->
            val fitted = checkNotNull(readBlocks(lines.joinToString("\n"), ComponentType.LIST)).fitIntoPage()

            val page = pageSizeOf(ComponentType.LIST)
            val scale = placeBlocks(fitted, 20, page.width, page.height, guessLinesInWidestFont).scale
            assertTrue(BlockKind.LIST in fitted.kinds, "${lines.size} lines became $fitted")
            assertTrue(scale >= 0.75f, "${lines.size} lines have the scale $scale")
        }
    }

    @Test
    fun `lines leave from the end before the block above them and take their look along`() {
        val keys = (1..13).joinToString("\n") { "keys: $it | a | b" }
        val endless = checkNotNull(readBlocks("$keys\nbutton: Call", ComponentType.BUTTON))
            .let { it.copy(looks = it.kinds.associateWith(BlockKind::defaultLook)) }

        val fitted = endless.fitIntoPage()

        val keysLeft = fitted.rows.single().blocks.single().lines
        assertTrue(keysLeft.size in 2..12, "$keysLeft")
        assertEquals(endless.rows.first().blocks.single().lines.take(keysLeft.size), keysLeft)
        assertEquals(setOf(BlockKind.KEYS), fitted.looks.keys)
    }

    @Test
    fun `the first line stays also when it is too high`() {
        val choice = "choice: " + (1..14).joinToString(" | ") { "Day $it" }
        val crowded = checkNotNull(readBlocks("$choice\nbutton: Call", ComponentType.BUTTON))

        assertEquals(crowded.rows.take(1), crowded.fitIntoPage().rows)
    }

    @Test
    fun `a table never keeps only its header row`() {
        val table = "cells: Coach | Berth\ncells: 14 | 32\ncells: 15 | 7\ncells: 16 | 9"
        val linesOfTables = (1..10).map { count ->
            val songs = (1..count).joinToString("\n") { "item: 🎧 | Window Seat $it | Low Tide Radio | 3:$it" }
            val fitted = checkNotNull(readBlocks("$songs\n$table", ComponentType.LIST)).fitIntoPage()
            fitted.rows.flatMap { it.blocks }.find { it.kind == BlockKind.TABLE }?.lines?.size ?: 0
        }

        assertTrue(1 !in linesOfTables, "$linesOfTables")
        assertTrue(linesOfTables.containsAll(listOf(4, 0)), "$linesOfTables")
        assertTrue(linesOfTables.any { it in 2..3 }, "$linesOfTables")
    }
}
