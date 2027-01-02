package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

const val DAYS_TO_KEEP_AHEAD = 30
const val DAYS_TO_DRAW_AHEAD = 40

fun WidgetCopy.daysToDrawAhead(today: LocalDate, existing: Set<PageKey>, language: String): List<LocalDate> {
    val days = List(DAYS_TO_DRAW_AHEAD) { today.plus(it, DateTimeUnit.DAY) }
    val consecutiveCovered = days.takeWhile { pageKeyOn(it, language) in existing }.size
    if (consecutiveCovered >= DAYS_TO_KEEP_AHEAD) return emptyList()
    val seen = existing.toMutableSet()
    return days.filter { seen.add(pageKeyOn(it, language)) }
}
