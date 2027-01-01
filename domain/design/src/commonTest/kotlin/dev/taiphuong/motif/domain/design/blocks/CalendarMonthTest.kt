package dev.taiphuong.motif.domain.design.blocks

import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarMonthTest {
    @Test
    fun `a month with a year has its real days and weeks and first weekday`() {
        assertEquals(Month(emptyDays = 0, days = 28, weeks = 4), monthOf("February", 2027))
        assertEquals(Month(emptyDays = 1, days = 29, weeks = 5), monthOf("February", 2028))
        assertEquals(Month(emptyDays = 5, days = 31, weeks = 6), monthOf("August", 2026))
        assertEquals(Month(emptyDays = 5, days = 31, weeks = 6), monthOf("May", 2027))
        assertEquals(Month(emptyDays = 1, days = 31, weeks = 5), monthOf("December", 2026))
        assertEquals(Month(emptyDays = 1, days = 30, weeks = 5), monthOf("June", 2027))
    }

    @Test
    fun `a month without a year is as before`() {
        assertEquals(Month(emptyDays = 2, days = 31, weeks = 5), monthOf("January"))
        assertEquals(Month(emptyDays = 0, days = 28, weeks = 4), monthOf("FEB"))
        assertEquals(Month(emptyDays = 1, days = 31, weeks = 5), monthOf("may"))
        assertEquals(Month(emptyDays = 6, days = 30, weeks = 6), monthOf("June"))
        assertEquals(Month(emptyDays = 2, days = 31, weeks = 5), monthOf("Harvest"))
    }

    private fun monthOf(name: String, year: Int? = null) =
        Month(emptyDaysBefore(name, year), daysInMonth(name, year), weeksInMonth(name, year))

    private data class Month(val emptyDays: Int, val days: Int, val weeks: Int)
}
