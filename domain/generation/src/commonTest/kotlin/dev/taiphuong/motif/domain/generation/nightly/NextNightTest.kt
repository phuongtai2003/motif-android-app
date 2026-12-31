package dev.taiphuong.motif.domain.generation.nightly

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class NextNightTest {
    private val timeZone = TimeZoneContext.System.get("Europe/Berlin")

    @Test
    fun `the first night is now between 22 and 6 and at the next 22 by day`() {
        val firstNights = mapOf(
            "2026-12-31T14:00" to "2026-12-31T22:00",
            "2026-12-31T21:59" to "2026-12-31T22:00",
            "2026-12-31T22:00" to "2026-12-31T22:00",
            "2026-12-31T23:30" to "2026-12-31T23:30",
            "2026-12-31T02:00" to "2026-12-31T02:00",
            "2026-12-31T06:00" to "2026-12-31T22:00",
        )

        assertEquals(firstNights, firstNights.mapValues { (now, _) -> localTextOf(firstNight(at(now), timeZone)) })
    }

    @Test
    fun `the next night is always at the next 22`() {
        val nextNights = mapOf(
            "2026-12-31T14:00" to "2026-12-31T22:00",
            "2026-12-31T21:59" to "2026-12-31T22:00",
            "2026-12-31T22:00" to "2027-01-01T22:00",
            "2026-12-31T23:30" to "2027-01-01T22:00",
            "2026-12-31T02:00" to "2026-12-31T22:00",
            "2026-12-31T06:00" to "2026-12-31T22:00",
        )

        assertEquals(nextNights, nextNights.mapValues { (now, _) -> localTextOf(nextNight(at(now), timeZone)) })
    }

    @Test
    fun `a night in which the clock changes ends at 22 on the clock of the phone`() {
        val beforeSpring = at("2027-03-27T22:00")
        val beforeAutumn = at("2027-10-30T22:00")

        assertEquals(23.hours, nextNight(beforeSpring, timeZone) - beforeSpring)
        assertEquals(25.hours, nextNight(beforeAutumn, timeZone) - beforeAutumn)
    }

    private fun at(text: String): Instant = LocalDateTime.parse(
        text,
    ).toInstant(timeZone, TransitionHandler.REQUIRE_RESOLVED)

    private fun localTextOf(time: Instant): String = time.toLocalDateTime(timeZone).toString()
}
