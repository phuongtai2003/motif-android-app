package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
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
        ComponentType.entries.forEach { type ->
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
            ComponentType.entries.map { checkNotNull(readBlocks(crowdedLines, it)) }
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
    fun `one row always stays and a look leaves with its block`() {
        val keys = (1..14).joinToString("\n") { "keys: $it | a | b" }
        val endless = checkNotNull(readBlocks("$keys\nbutton: Call", ComponentType.BUTTON))
        val crowded = checkNotNull(readBlocks("$crowdedLines\nbutton: Go", ComponentType.SCREEN))
            .let { it.copy(looks = it.kinds.associateWith(BlockKind::defaultLook)) }

        assertEquals(listOf(BlockKind.KEYS), endless.fitIntoPage().kinds.toList())
        assertEquals(crowded.fitIntoPage().kinds, crowded.fitIntoPage().looks.keys)
    }
}
