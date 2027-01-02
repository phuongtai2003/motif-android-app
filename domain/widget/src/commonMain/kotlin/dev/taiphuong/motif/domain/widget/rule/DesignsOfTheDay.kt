package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus

const val MAX_DESIGNS_OF_THE_DAY = 7

fun DesignOfTheDay.designOn(day: LocalDate): DayDesign? {
    if (designs.isEmpty()) return null
    return designs[firstDay.daysUntil(day).mod(designs.size)]
}

fun DesignOfTheDay.withNewest(newest: List<DayDesign>, today: LocalDate): DesignOfTheDay {
    val ownIds = designs.map { it.id }.toSet()
    val newestIds = newest.map { it.id }.toSet()
    if (newestIds == ownIds) return this
    val stillSaved = turnsFrom(today).filter { it.id in newestIds }
    val shownToday = stillSaved.filter { it == designOn(today) }
    val shownYesterday = stillSaved.filter { it == designOn(today.minus(1, DateTimeUnit.DAY)) } - shownToday
    val otherTurns = stillSaved - shownToday - shownYesterday
    val justSaved = newest.takeWhile { it.id !in ownIds }
    val movedUp = newest.drop(justSaved.size).filter { it.id !in ownIds }
    return copy(designs = shownToday + justSaved + otherTurns + movedUp + shownYesterday, firstDay = today)
}

fun WidgetCopy.recipeOn(day: LocalDate): Recipe? = when (this) {
    is HomeWidget -> recipe
    is DesignOfTheDay -> designOn(day)?.recipe
}

private fun DesignOfTheDay.turnsFrom(day: LocalDate): List<DayDesign> =
    designs.indices.mapNotNull { designOn(day.plus(it, DateTimeUnit.DAY)) }
