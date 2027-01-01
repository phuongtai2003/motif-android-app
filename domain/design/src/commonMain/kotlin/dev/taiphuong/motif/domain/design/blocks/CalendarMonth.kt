package dev.taiphuong.motif.domain.design.blocks

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.isoDayNumber

const val DAYS_IN_WEEK = 7

private val months = listOf("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec")
private val monthsOf30Days = setOf("apr", "jun", "sep", "nov")

fun daysInMonth(month: String, year: Int? = null): Int = when {
    year != null -> YearMonth(year, numberOf(month)).numberOfDays
    shortName(month) == "feb" -> 28
    shortName(month) in monthsOf30Days -> 30
    else -> 31
}

fun emptyDaysBefore(month: String, year: Int? = null): Int {
    if (year != null) return LocalDate(year, numberOf(month), 1).dayOfWeek.isoDayNumber - 1
    return ((numberOf(month) - 1) * 5 + 2) % DAYS_IN_WEEK
}

fun weeksInMonth(month: String, year: Int? = null): Int =
    (emptyDaysBefore(month, year) + daysInMonth(month, year) + DAYS_IN_WEEK - 1) / DAYS_IN_WEEK

private fun numberOf(month: String): Int = months.indexOf(shortName(month)).coerceAtLeast(0) + 1

private fun shortName(month: String) = month.take(3).lowercase()
