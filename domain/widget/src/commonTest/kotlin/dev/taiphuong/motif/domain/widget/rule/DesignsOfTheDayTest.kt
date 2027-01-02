package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class DesignsOfTheDayTest {
    private val firstDay = LocalDate(2027, 1, 2)

    @Test
    fun `without a design there is none on any day`() {
        assertEquals(List(400) { null }, widgetOf().shownFrom(firstDay, days = 400))
    }

    @Test
    fun `a single design is shown each day`() {
        assertEquals(List(400) { 1 }, widgetOf(1).shownFrom(firstDay, days = 400))
    }

    @Test
    fun `two to seven designs never show the same one on two following days`() {
        (2..MAX_DESIGNS_OF_THE_DAY).forEach { count ->
            val shown = widgetOf(*(1..count).toList().toIntArray()).shownFrom(firstDay, days = 400)

            assertEquals(0, shown.zipWithNext().count { (day, nextDay) -> day == nextDay }, "$count designs")
        }
    }

    @Test
    fun `the newest design comes first and after the oldest one the list starts over`() {
        assertEquals(listOf(3, 2, 1, 3, 2), widgetOf(3, 2, 1).shownFrom(firstDay, days = 5))
    }

    @Test
    fun `a day before the first one has a design too`() {
        assertEquals(1, widgetOf(3, 2, 1).shownOn(dayAfter(-1)))
    }

    @Test
    fun `a saved design shows tomorrow and leaves the one of today`() {
        val widget = widgetOf(3, 2, 1).withNewest(designs(4, 3, 2, 1), today = dayAfter(1))

        assertEquals(listOf(2, 4, 1, 3), widget.shownFrom(dayAfter(1), days = 4))
    }

    @Test
    fun `an eighth design takes the turn of the oldest one`() {
        val widget = widgetOf(7, 6, 5, 4, 3, 2, 1).withNewest(designs(8, 7, 6, 5, 4, 3, 2), today = firstDay)

        assertEquals(listOf(7, 8, 6, 5, 4, 3, 2), widget.shownFrom(firstDay, days = 7))
    }

    @Test
    fun `an eighth design shows at once when the oldest one is the design of today`() {
        val lastTurn = dayAfter(6)

        val widget = widgetOf(7, 6, 5, 4, 3, 2, 1).withNewest(designs(8, 7, 6, 5, 4, 3, 2), today = lastTurn)

        assertEquals(listOf(8, 7, 6, 5, 4, 3, 2), widget.shownFrom(lastTurn, days = 7))
    }

    @Test
    fun `a removed design is left out and an older one that moves up comes before the one of yesterday`() {
        val yesterday = firstDay
        val today = dayAfter(1)

        val widget = widgetOf(8, 7, 6, 5, 4, 3, 2).withNewest(designs(8, 7, 5, 4, 3, 2, 1), today)

        assertEquals(8, widgetOf(8, 7, 6, 5, 4, 3, 2).shownOn(yesterday))
        assertEquals(listOf(7, 5, 4, 3, 2, 1, 8), widget.shownFrom(today, days = 7))
    }

    @Test
    fun `removing all but the design of yesterday at once shows the one that moves up`() {
        val today = dayAfter(1)

        val widget = widgetOf(8, 7, 6, 5, 4, 3, 2).withNewest(designs(8, 1), today)

        assertEquals(listOf(1, 8), widget.shownFrom(today, days = 2))
    }

    @Test
    fun `removing all but the design of yesterday one by one shows it only when no other is left`() {
        val today = dayAfter(1)
        var widget = widgetOf(8, 7, 6, 5, 4, 3, 2)

        val shown = (7 downTo 2).map { removed ->
            val saved = listOf(8) + (removed - 1 downTo 1)
            widget = widget.withNewest(designs(*saved.toIntArray()), today)
            widget.shownOn(today)
        }

        assertEquals(listOf<Int?>(6, 5, 4, 3, 2, 1), shown)
        assertEquals(8, widget.withNewest(designs(8), today).shownOn(today))
    }

    @Test
    fun `the next design shows at once when the one of today is removed`() {
        val widget = widgetOf(3, 2, 1).withNewest(designs(3, 1), today = dayAfter(1))

        assertEquals(listOf(1, 3, 1), widget.shownFrom(dayAfter(1), days = 3))
    }

    @Test
    fun `after the last design is removed there is none and the next saved one shows at once`() {
        val empty = widgetOf(1).withNewest(emptyList(), today = firstDay)
        val filled = empty.withNewest(designs(2), today = firstDay)

        assertNull(empty.shownOn(firstDay))
        assertEquals(2, filled.shownOn(firstDay))
    }

    @Test
    fun `the same designs in another order change nothing`() {
        val widget = widgetOf(3, 2, 1)

        assertEquals(widget, widget.withNewest(designs(1, 3, 2), today = dayAfter(1)))
    }

    @Test
    fun `the design of yesterday never comes back today unless it is the only one left`() {
        val random = Random(447)
        repeat(300) {
            val saved = (random.nextInt(1, 9) downTo 1).toMutableList()
            var nextNumber = saved.size + 1
            var widget = widgetOf(*saved.take(MAX_DESIGNS_OF_THE_DAY).toIntArray())
            var yesterday: Int? = null
            (0..60).map(::dayAfter).forEach { today ->
                repeat(random.nextInt(0, 4)) {
                    val isSaving = saved.isEmpty() || random.nextBoolean()
                    if (isSaving) {
                        repeat(random.nextInt(1, 4)) { saved.add(0, nextNumber++) }
                    } else {
                        saved.removeAll(saved.shuffled(random).take(random.nextInt(1, 8)).toSet())
                    }
                    val newest = saved.take(MAX_DESIGNS_OF_THE_DAY)
                    val before = widget.shownOn(today)

                    widget = widget.withNewest(designs(*newest.toIntArray()), today)

                    val after = widget.shownOn(today)
                    assertEquals(newest.toSet(), widget.designs.map { it.id.value.toInt() }.toSet())
                    if (after != before && widget.designs.size > 1) assertNotEquals(yesterday, after)
                }
                yesterday = widget.shownOn(today)
            }
        }
    }

    private fun dayAfter(days: Int): LocalDate = firstDay.plus(days, DateTimeUnit.DAY)

    private fun widgetOf(vararg numbers: Int) = DesignOfTheDay(HomeWidgetId(1L), designs(*numbers), firstDay)

    private fun designs(vararg numbers: Int): List<DayDesign> = numbers.map { number ->
        DayDesign(DesignId(number.toLong()), sampleBlocks.first().recipe.copy(title = "Design $number"))
    }

    private fun DesignOfTheDay.shownOn(day: LocalDate): Int? = designOn(day)?.id?.value?.toInt()

    private fun DesignOfTheDay.shownFrom(day: LocalDate, days: Int): List<Int?> =
        List(days) { shownOn(day.plus(it, DateTimeUnit.DAY)) }
}
