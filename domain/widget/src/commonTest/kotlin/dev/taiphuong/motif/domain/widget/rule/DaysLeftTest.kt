package dev.taiphuong.motif.domain.widget.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime

class DaysLeftTest {
    private val target = LocalDate(2027, 5, 26)

    @Test
    fun `days left counts down to zero and stays between zero and 999`() {
        assertEquals(MAX_DAYS_LEFT, daysLeft(until = LocalDate(2030, 5, 14), today = LocalDate(2027, 5, 14)))
        assertEquals(MAX_DAYS_LEFT, daysLeft(until = LocalDate(2030, 2, 7), today = LocalDate(2027, 5, 13)))
        assertEquals(12, daysLeft(until = target, today = LocalDate(2027, 5, 14)))
        assertEquals(1, daysLeft(until = target, today = LocalDate(2027, 5, 25)))
        assertEquals(0, daysLeft(until = target, today = LocalDate(2027, 5, 26)))
        assertEquals(0, daysLeft(until = target, today = LocalDate(2027, 5, 27)))
        assertEquals(0, daysLeft(until = target, today = LocalDate(2028, 1, 1)))
    }

    @Test
    fun `one moment in two time zones gives the right days left for each zone`() {
        val moment = Instant.parse("2027-05-25T20:00:00Z")
        val losAngeles = moment.toLocalDateTime(TimeZoneContext.System.get("America/Los_Angeles")).date
        val tokyo = moment.toLocalDateTime(TimeZoneContext.System.get("Asia/Tokyo")).date

        assertEquals(1, daysLeft(until = target, today = losAngeles))
        assertEquals(0, daysLeft(until = target, today = tokyo))
    }
}
