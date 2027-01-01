package dev.taiphuong.motif.domain.widget.rule

import kotlinx.datetime.LocalDate

const val MAX_DAYS_LEFT = 999

fun daysLeft(until: LocalDate, today: LocalDate): Int =
    (until.toEpochDays() - today.toEpochDays()).coerceIn(0L, MAX_DAYS_LEFT.toLong()).toInt()
