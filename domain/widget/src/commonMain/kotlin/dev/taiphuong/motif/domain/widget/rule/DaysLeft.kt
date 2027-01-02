package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.domain.design.widget.EXAMPLE_DAYS_LEFT
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlinx.datetime.LocalDate

const val MAX_DAYS_LEFT = 999

fun daysLeft(until: LocalDate, today: LocalDate): Int =
    (until.toEpochDays() - today.toEpochDays()).coerceIn(0L, MAX_DAYS_LEFT.toLong()).toInt()

fun HomeWidget.daysLeftOn(day: LocalDate): Int = when (setup) {
    is WidgetSetup.Countdown -> daysLeft(setup.day, day)
    WidgetSetup.None, is WidgetSetup.Weather -> EXAMPLE_DAYS_LEFT
}
