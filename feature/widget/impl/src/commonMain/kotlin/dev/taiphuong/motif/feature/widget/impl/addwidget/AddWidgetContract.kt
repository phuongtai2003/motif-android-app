package dev.taiphuong.motif.feature.widget.impl.addwidget

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.EXAMPLE_DAYS_LEFT
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.withCaption
import dev.taiphuong.motif.domain.widget.rule.MAX_DAYS_LEFT
import dev.taiphuong.motif.domain.widget.rule.daysLeft
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange
import kotlinx.datetime.plus

internal const val MAX_COUNTDOWN_TEXT = 30

internal enum class AddWidgetStep { COUNTDOWN, BY_HAND }

internal data class AddWidgetUiState(
    val today: LocalDate,
    val recipe: Recipe? = null,
    val step: AddWidgetStep = AddWidgetStep.COUNTDOWN,
    val text: String = "",
    val day: LocalDate? = null,
    val isCalendarOpen: Boolean = false,
    val isAdding: Boolean = false,
) {
    val selectableDays: LocalDateRange
        get() = today.plus(1, DateTimeUnit.DAY)..today.plus(MAX_DAYS_LEFT, DateTimeUnit.DAY)

    val canAdd: Boolean get() = recipe != null && text.isNotBlank() && day != null && !isAdding

    val previewRecipe: Recipe?
        get() = if (recipe?.blocks?.widget == WidgetKind.COUNTDOWN) {
            recipe.copy(blocks = recipe.blocks?.withCaption(text))
        } else {
            recipe
        }

    val previewDaysLeft: Int
        get() = day?.let { daysLeft(it, today) } ?: EXAMPLE_DAYS_LEFT
}

internal sealed interface AddWidgetIntent {
    data class SetText(val text: String) : AddWidgetIntent

    data object OpenCalendar : AddWidgetIntent

    data object DismissCalendar : AddWidgetIntent

    data class SetDay(val day: LocalDate) : AddWidgetIntent

    data object Add : AddWidgetIntent
}

internal sealed interface AddWidgetEffect {
    data object Dismiss : AddWidgetEffect

    data object ShowFailure : AddWidgetEffect
}
