package dev.taiphuong.motif.core.testing.fake.widget

import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.weatherAt
import kotlin.time.Instant

class FakeHomeScreen(
    override var kinds: Set<WidgetKind> = WidgetKind.entries.toSet(),
    override var language: String = "en-US",
    var currentPlaces: Map<PlaceId, Set<WidgetArea>> = emptyMap(),
    var acceptsPin: Boolean = true,
    override var widgetsLoadForecasts: Boolean = false,
    var now: Instant = Instant.parse("2027-05-14T12:10:00Z"),
) : HomeScreen {
    val asked: MutableList<Pair<WidgetCopy, WidgetPage>> = mutableListOf()
    val updated: MutableList<PlaceId> = mutableListOf()
    var updatesShown: Int = 0
        private set
    var onAsk: (suspend (WidgetCopy, WidgetPage) -> Unit)? = null

    override fun weatherNow(city: City, forecast: Forecast?): WeatherTexts =
        weatherAt(now, forecast, city, isFahrenheit = false, usesTwelveHours = false)

    override suspend fun places(): Map<PlaceId, Set<WidgetArea>> = currentPlaces

    override suspend fun askToAdd(widget: WidgetCopy, preview: WidgetPage): Boolean {
        onAsk?.invoke(widget, preview)
        asked += widget to preview
        return acceptsPin
    }

    override suspend fun update(place: PlaceId) {
        updated += place
    }

    override suspend fun showUpdates() {
        updatesShown++
    }
}
