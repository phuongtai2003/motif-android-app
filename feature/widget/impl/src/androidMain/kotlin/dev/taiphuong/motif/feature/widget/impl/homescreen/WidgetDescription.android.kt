package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.content.Context
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.blocksAt
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.rule.daysLeftOn
import dev.taiphuong.motif.domain.widget.rule.designOn
import dev.taiphuong.motif.feature.widget.impl.R
import kotlinx.datetime.LocalDate

internal fun Context.descriptionOf(widget: WidgetCopy, day: LocalDate, weather: WeatherTexts?): String? =
    when (widget) {
        is HomeWidget -> weather?.sentence ?: descriptionOfKind(widget, day)

        is DesignOfTheDay ->
            widget.designOn(day)?.let { getString(R.string.widget_talkback_design_of_the_day, it.recipe.title) }
                ?: getString(R.string.widget_talkback_no_design)
    }

private fun Context.descriptionOfKind(widget: HomeWidget, day: LocalDate): String? = when (widget.kind) {
    WidgetKind.CLOCK, WidgetKind.DATE, WidgetKind.WEATHER -> null

    WidgetKind.COUNTDOWN -> {
        val daysLeft = widget.daysLeftOn(day)
        getString(
            R.string.widget_talkback_countdown,
            daysLeft.withPhoneDigits(),
            countdownCaptionForVoice(daysLeft, widget.textOn(day, BlockKind.CAPTION)),
        )
    }

    WidgetKind.MONTH -> getString(
        R.string.widget_talkback_month,
        widget.textOn(day, BlockKind.CALENDAR),
        day.day.withPhoneDigits(),
        day.year.withPhoneDigits(),
    )

    WidgetKind.PROGRESS -> getString(
        R.string.widget_talkback_progress,
        widget.textOn(day, BlockKind.RING).toInt().withPhoneDigits(),
        day.year.withPhoneDigits(),
    )

    WidgetKind.QUOTE -> getString(R.string.widget_talkback_quote, widget.textOn(day, BlockKind.HEADING))
}

private fun HomeWidget.textOn(day: LocalDate, kind: BlockKind): String =
    checkNotNull(recipe.blocks).blocksAt(day).find { it.kind == kind }?.value(0).orEmpty()
