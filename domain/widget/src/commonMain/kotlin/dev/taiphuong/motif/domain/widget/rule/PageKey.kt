package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import kotlinx.datetime.LocalDate

private val alwaysKey = PageKey("always")
private val noDesignKey = PageKey("none")

fun WidgetCopy.pageKeyOn(day: LocalDate, language: String): PageKey = when (this) {
    is HomeWidget -> keyOfKindOn(day, language)
    is DesignOfTheDay -> designOn(day)?.pageKey ?: noDesignKey
}

fun WidgetCopy.canHavePage(key: PageKey): Boolean = when (this) {
    is HomeWidget -> true
    is DesignOfTheDay -> if (designs.isEmpty()) key == noDesignKey else designs.any { it.pageKey == key }
}

private val DayDesign.pageKey: PageKey get() = PageKey("design ${id.value}")

private fun HomeWidget.keyOfKindOn(day: LocalDate, language: String): PageKey = when (kind) {
    WidgetKind.CLOCK, WidgetKind.COUNTDOWN, WidgetKind.WEATHER -> alwaysKey

    WidgetKind.DATE -> PageKey(language)

    WidgetKind.MONTH, WidgetKind.PROGRESS -> PageKey(day.toString())

    WidgetKind.QUOTE -> {
        val lineCount = recipe.blocks?.rows
            ?.flatMap { it.blocks }
            ?.find { it.kind == BlockKind.HEADING }
            ?.lines?.size ?: 1
        PageKey("line ${day.toEpochDays().mod(lineCount)}")
    }
}
