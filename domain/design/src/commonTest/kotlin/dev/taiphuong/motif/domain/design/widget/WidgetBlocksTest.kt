package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class WidgetBlocksTest {
    private val firstDay = LocalDate(2027, 1, 1)
    private val leapDay = LocalDate(2028, 2, 29)
    private val dayInSixthWeek = LocalDate(2026, 8, 31)
    private val lastDay = LocalDate(2027, 12, 31)
    private val lastDayOfLeapYear = LocalDate(2028, 12, 31)

    @Test
    fun `a date shows weekday and month and day`() {
        assertEquals(listOf("Friday", "January", "1"), textsAt(firstDay))
        assertEquals(listOf("Tuesday", "February", "29"), textsAt(leapDay))
        assertEquals(listOf("Monday", "August", "31"), textsAt(dayInSixthWeek))
        assertEquals(listOf("Friday", "December", "31"), textsAt(lastDay))
    }

    @Test
    fun `a month shows its name with day and year`() {
        val valuesAt = { day: LocalDate -> filledBlocks(WidgetKind.MONTH, day).single().lines.single() }

        assertEquals(listOf("January", "1", "2027"), valuesAt(firstDay))
        assertEquals(listOf("February", "29", "2028"), valuesAt(leapDay))
        assertEquals(listOf("August", "31", "2026"), valuesAt(dayInSixthWeek))
        assertEquals(listOf("December", "31", "2027"), valuesAt(lastDay))
    }

    @Test
    fun `progress shows percent rounded down with the days behind and ahead`() {
        assertProgress(firstDay, percent = "0", year = "of 2027", behind = "Day 1", ahead = "364 days left")
        assertProgress(leapDay, percent = "16", year = "of 2028", behind = "Day 60", ahead = "306 days left")
        assertProgress(dayInSixthWeek, percent = "66", year = "of 2026", behind = "Day 243", ahead = "122 days left")
        assertProgress(lastDay, percent = "100", year = "of 2027", behind = "Day 365", ahead = "0 days left")
        assertProgress(lastDayOfLeapYear, percent = "100", year = "of 2028", behind = "Day 366", ahead = "0 days left")
    }

    @Test
    fun `clock and countdown and weather show the same example on every day`() {
        listOf(firstDay, leapDay, dayInSixthWeek, lastDay).forEach { day ->
            assertEquals(listOf(listOf("9:41")), filledLines(WidgetKind.CLOCK, day))
            assertEquals(listOf(listOf("12")), filledLines(WidgetKind.COUNTDOWN, day))
            assertEquals(listOf(listOf("28°", "▲ 31°  ▼ 24°"), listOf("⛅")), filledLines(WidgetKind.WEATHER, day))
        }
    }

    @Test
    fun `a quote shows its next line each day also over the end of a year`() {
        listOf(firstDay, leapDay, dayInSixthWeek, lastDay, lastDayOfLeapYear).forEach { day ->
            val lines = (0..3).map { lineOfQuoteAt(day.plus(it, DateTimeUnit.DAY)) }

            assertEquals(setOf("One", "Two", "Three"), lines.take(3).toSet(), "$day")
            assertEquals(lines.first(), lines.last(), "$day")
        }
    }

    @Test
    fun `one day is left on the day before the last one`() {
        val bar = filledBlocks(WidgetKind.PROGRESS, LocalDate(2027, 12, 30)).last()

        assertEquals("1 day left", bar.value(2))
    }

    @Test
    fun `a quote has a line on a phone whose clock was reset west of Greenwich`() {
        assertEquals("Three", lineOfQuoteAt(LocalDate(1969, 12, 31)))
        assertEquals("One", lineOfQuoteAt(LocalDate(1970, 1, 1)))
    }

    @Test
    fun `each kind has its own blocks and then the filled ones`() {
        WidgetKind.entries.forEach { kind ->
            val kinds = sampleWidget(kind).blocksAt(firstDay).map { it.kind }

            assertEquals(kind.own + kind.filled, kinds)
        }
    }

    @Test
    fun `countdown uses the given days left`() {
        val value = sampleWidget(WidgetKind.COUNTDOWN)
            .blocksAt(firstDay, daysLeft = 42)
            .single { it.kind == BlockKind.BIG_VALUE }
            .value(0)

        assertEquals("42", value)
    }

    @Test
    fun `withCaption replaces the caption block text`() {
        val updated = sampleWidget(WidgetKind.COUNTDOWN).withCaption("days until Kyoto")
        val caption = updated.blocksAt(firstDay).single { it.kind == BlockKind.CAPTION }.value(0)

        assertEquals("days until Kyoto", caption)
    }

    private fun textsAt(day: LocalDate) = filledBlocks(WidgetKind.DATE, day).map { it.value(0) }

    private fun assertProgress(day: LocalDate, percent: String, year: String, behind: String, ahead: String) =
        assertEquals(
            listOf(listOf(percent, year), listOf(percent, behind, ahead)),
            filledLines(WidgetKind.PROGRESS, day),
        )

    private fun lineOfQuoteAt(day: LocalDate): String =
        sampleWidget(WidgetKind.QUOTE).blocksAt(day).single { it.kind == BlockKind.HEADING }.lines.single().single()

    private fun filledLines(kind: WidgetKind, day: LocalDate) = filledBlocks(kind, day).map { it.lines.single() }

    private fun filledBlocks(kind: WidgetKind, day: LocalDate): List<Block> =
        sampleWidget(kind).blocksAt(day).filter { it.kind in kind.filled }
}
