package dev.taiphuong.motif.feature.widget.impl.addwidget

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.EXAMPLE_DAYS_LEFT
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.withCaption
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.rule.MAX_DAYS_LEFT
import dev.taiphuong.motif.domain.widget.rule.daysLeft
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange
import kotlinx.datetime.plus

internal const val MAX_COUNTDOWN_TEXT = 30
internal const val MAX_CITY_TEXT = 60

internal enum class AddWidgetStep { COUNTDOWN, CITY, BY_HAND }

internal enum class CityProblem { NONE_FOUND, NO_CONNECTION }

internal data class WeatherUiState(
    val text: String = "",
    val isLoading: Boolean = false,
    val places: List<City> = emptyList(),
    val problem: CityProblem? = null,
    val city: City? = null,
    val forecast: Forecast? = null,
    val texts: WeatherTexts? = null,
)

internal data class AddWidgetUiState(
    val today: LocalDate,
    val recipe: Recipe? = null,
    val step: AddWidgetStep = AddWidgetStep.COUNTDOWN,
    val text: String = "",
    val day: LocalDate? = null,
    val isCalendarOpen: Boolean = false,
    val isAdding: Boolean = false,
    val weather: WeatherUiState = WeatherUiState(),
) {
    val selectableDays: LocalDateRange
        get() = today.plus(1, DateTimeUnit.DAY)..today.plus(MAX_DAYS_LEFT, DateTimeUnit.DAY)

    val setup: WidgetSetup?
        get() = when (step) {
            AddWidgetStep.COUNTDOWN -> day?.takeIf { text.isNotBlank() }?.let(WidgetSetup::Countdown)
            AddWidgetStep.CITY -> weather.city?.takeIf { weather.forecast != null }?.let(WidgetSetup::Weather)
            AddWidgetStep.BY_HAND -> null
        }

    val canAdd: Boolean get() = recipe != null && setup != null && !isAdding

    val previewRecipe: Recipe?
        get() = when (recipe?.blocks?.widget) {
            WidgetKind.COUNTDOWN -> recipe.withCaption(text)
            WidgetKind.WEATHER -> weather.city?.let { recipe.withCaption(it.name) } ?: recipe
            else -> recipe
        }

    val previewDaysLeft: Int
        get() = day?.let { daysLeft(it, today) } ?: EXAMPLE_DAYS_LEFT
}

private fun Recipe.withCaption(text: String): Recipe = copy(blocks = blocks?.withCaption(text))

internal sealed interface AddWidgetIntent {
    data class SetText(val text: String) : AddWidgetIntent

    data object OpenCalendar : AddWidgetIntent

    data object DismissCalendar : AddWidgetIntent

    data class SetDay(val day: LocalDate) : AddWidgetIntent

    data class SetCityText(val text: String) : AddWidgetIntent

    data class PickCity(val city: City) : AddWidgetIntent

    data object TryAgain : AddWidgetIntent

    data object Add : AddWidgetIntent
}

internal sealed interface AddWidgetEffect {
    data object Dismiss : AddWidgetEffect

    data object ShowFailure : AddWidgetEffect
}
