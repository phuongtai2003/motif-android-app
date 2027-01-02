package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WeatherService
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.startOfHour
import dev.taiphuong.motif.domain.widget.rule.weatherCity
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.sync.Mutex

private val timeUntilOld = 3.hours

class KeepForecastsFresh(
    private val homeScreen: HomeScreen,
    private val repository: HomeWidgetRepository,
    private val weatherService: WeatherService,
    private val now: () -> Instant = Clock.System::now,
) {
    private val oneRunAtATime = Mutex()
    private var hourOfFailure: Instant? = null

    suspend operator fun invoke() {
        if (homeScreen.kinds.isEmpty() || homeScreen.widgetsLoadForecasts) return
        if (!oneRunAtATime.tryLock()) return
        try {
            val hour = now().startOfHour()
            if (hour != hourOfFailure && !loadOldForecasts()) hourOfFailure = hour
        } finally {
            oneRunAtATime.unlock()
        }
    }

    private suspend fun loadOldForecasts(): Boolean {
        val placesByWidget = homeScreen.places().keys.groupBy { widgetAt(it) }
        for ((widget, places) in placesByWidget) {
            val city = widget?.weatherCity ?: continue
            if (isFresh(widget.id)) continue
            val forecast = weatherService.forecastFor(city) ?: return false
            if (repository.saveForecast(widget.id, forecast)) places.forEach { homeScreen.update(it) }
        }
        return true
    }

    private suspend fun isFresh(id: HomeWidgetId): Boolean {
        val loadedAt = repository.forecastOf(id)?.loadedAt ?: return false
        val age = now() - loadedAt
        return age >= Duration.ZERO && age < timeUntilOld
    }

    private suspend fun widgetAt(place: PlaceId): WidgetCopy? =
        (repository.widgetAt(place) as? WidgetAtPlace.Found)?.widget
}
