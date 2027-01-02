package dev.taiphuong.motif.domain.widget

import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository

interface HomeScreen {
    val kinds: Set<WidgetKind>

    val language: String

    val widgetsLoadForecasts: Boolean

    fun weatherNow(city: City, forecast: Forecast?): WeatherTexts

    suspend fun places(): Map<PlaceId, Set<WidgetArea>>

    suspend fun askToAdd(widget: WidgetCopy, preview: WidgetPage): Boolean

    suspend fun update(place: PlaceId)

    suspend fun showUpdates()

    suspend fun cleanUp(repository: HomeWidgetRepository) = repository.keepOnly { places().keys }
}
