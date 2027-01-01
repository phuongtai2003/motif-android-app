package dev.taiphuong.motif.domain.widget.rule

import kotlinx.datetime.LocalDate

fun daysLeft(until: LocalDate, today: LocalDate): Int =
    (until.toEpochDays() - today.toEpochDays()).coerceAtLeast(0L).toInt()
