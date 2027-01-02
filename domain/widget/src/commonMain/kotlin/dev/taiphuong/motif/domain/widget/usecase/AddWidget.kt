package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.AddWidgetResult
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.LocalDate

private val PREVIEW_AREA = WidgetArea(WidgetSize.WIDE.width, WidgetSize.WIDE.height)
private val DRAW_TIMEOUT = 8.seconds

class AddWidget(
    private val repository: HomeWidgetRepository,
    private val painter: WidgetPainter,
    private val homeScreen: HomeScreen,
    private val today: () -> LocalDate = ::today,
) {
    suspend operator fun invoke(
        recipe: Recipe,
        setup: WidgetSetup = WidgetSetup.None,
        forecast: Forecast? = null,
    ): AddWidgetResult {
        val kind = recipe.blocks?.widget ?: return AddWidgetResult.FAILED
        if (kind == WidgetKind.COUNTDOWN && setup !is WidgetSetup.Countdown) return AddWidgetResult.NEEDS_DAY
        if (kind == WidgetKind.WEATHER && setup !is WidgetSetup.Weather) return AddWidgetResult.NEEDS_CITY
        val widget = repository.makeReady(recipe, setup) ?: return AddWidgetResult.FAILED
        if (forecast != null && !repository.saveForecast(widget.id, forecast)) return AddWidgetResult.FAILED
        return ask(widget, (setup as? WidgetSetup.Weather)?.let { homeScreen.weatherNow(it.city, forecast) })
    }

    suspend fun addDesignOfTheDay(designs: List<DayDesign>): AddWidgetResult {
        val widget = repository.makeDesignOfTheDayReady(designs, firstDay = today()) ?: return AddWidgetResult.FAILED
        return ask(widget)
    }

    private suspend fun ask(widget: WidgetCopy, weather: WeatherTexts? = null): AddWidgetResult {
        val preview = withTimeoutOrNull(DRAW_TIMEOUT) {
            painter.paintPreview(widget, PREVIEW_AREA, today(), weather)
        } ?: return AddWidgetResult.FAILED
        return if (homeScreen.askToAdd(widget, preview)) AddWidgetResult.ASKED else AddWidgetResult.BY_HAND
    }
}
