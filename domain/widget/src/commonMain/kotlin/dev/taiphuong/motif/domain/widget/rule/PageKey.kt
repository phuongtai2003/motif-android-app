package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PageKey
import kotlinx.datetime.LocalDate

private val alwaysKey = PageKey("always")

fun HomeWidget.pageKeyOn(day: LocalDate): PageKey = when (kind) {
    WidgetKind.CLOCK, WidgetKind.DATE, WidgetKind.COUNTDOWN, WidgetKind.WEATHER -> alwaysKey

    WidgetKind.MONTH, WidgetKind.PROGRESS -> PageKey(day.toString())

    WidgetKind.QUOTE -> {
        val lineCount = recipe.blocks?.rows
            ?.flatMap { it.blocks }
            ?.find { it.kind == BlockKind.HEADING }
            ?.lines?.size ?: 1
        PageKey("line ${day.toEpochDays().mod(lineCount)}")
    }
}
