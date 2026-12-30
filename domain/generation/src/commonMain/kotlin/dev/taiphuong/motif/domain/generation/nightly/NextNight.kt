package dev.taiphuong.motif.domain.generation.nightly

import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

private val startOfNight = LocalTime(hour = 22, minute = 0)
private val endOfNight = LocalTime(hour = 6, minute = 0)

fun firstNight(now: Instant, timeZone: TimeZone = TimeZoneContext.System.currentTimeZone()): Instant {
    val time = now.toLocalDateTime(timeZone).time
    val isNight = time >= startOfNight || time < endOfNight
    return if (isNight) now else nextNight(now, timeZone)
}

fun nextNight(now: Instant, timeZone: TimeZone = TimeZoneContext.System.currentTimeZone()): Instant {
    val today = now.toLocalDateTime(timeZone)
    val date = if (today.time < startOfNight) today.date else today.date.plus(1, DateTimeUnit.DAY)
    return date.atTime(startOfNight).toInstant(timeZone, TransitionHandler.FIND_EARLIEST_VALID_TIME)
}
