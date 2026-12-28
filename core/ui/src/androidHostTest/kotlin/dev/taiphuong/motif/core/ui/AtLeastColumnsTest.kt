package dev.taiphuong.motif.core.ui

import androidx.compose.ui.unit.Density
import kotlin.test.assertEquals
import org.junit.Test

private const val SPACING = 12
private const val PADDING = 16

class AtLeastColumnsTest {
    @Test
    fun `there are as many columns as cells of 180 dp fit, and never fewer than two`() {
        val widthsThatFitOneTwoThreeAndSixCells = listOf(180, 372, 564, 1140)

        val columns = widthsThatFitOneTwoThreeAndSixCells.map { cellSizes(it).size }

        assertEquals(listOf(2, 2, 3, 6), columns)
    }

    @Test
    fun `one more column needs its whole 180 dp`() {
        assertEquals(2, cellSizes(563).size)
    }

    @Test
    fun `the columns fill the width without the spaces, also when it can't be divided evenly`() {
        assertEquals(listOf(181, 181, 180), cellSizes(566))
    }

    @Test
    fun `a left pane of 400, 600 and 800 dp has two, three and four columns`() {
        val widthsInsideThePadding = listOf(400, 600, 800).map { it - 2 * PADDING }

        val columns = widthsInsideThePadding.map { cellSizes(it).size }

        assertEquals(listOf(2, 3, 4), columns)
    }

    private fun cellSizes(width: Int): List<Int> = with(AtLeastColumns()) {
        Density(density = 1f).calculateCrossAxisCellSizes(availableSize = width, spacing = SPACING)
    }
}
