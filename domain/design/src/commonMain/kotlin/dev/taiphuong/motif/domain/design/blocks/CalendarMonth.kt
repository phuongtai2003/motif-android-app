package dev.taiphuong.motif.domain.design.blocks

const val DAYS_IN_WEEK = 7

private val months = listOf("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec")
private val monthsOf30Days = setOf("apr", "jun", "sep", "nov")

fun daysInMonth(month: String): Int = when (shortName(month)) {
    "feb" -> 28
    in monthsOf30Days -> 30
    else -> 31
}

fun emptyDaysBefore(month: String): Int {
    val index = months.indexOf(shortName(month)).coerceAtLeast(0)
    return (index * 5 + 2) % DAYS_IN_WEEK
}

fun weeksInMonth(month: String): Int =
    (emptyDaysBefore(month) + daysInMonth(month) + DAYS_IN_WEEK - 1) / DAYS_IN_WEEK

private fun shortName(month: String) = month.take(3).lowercase()
