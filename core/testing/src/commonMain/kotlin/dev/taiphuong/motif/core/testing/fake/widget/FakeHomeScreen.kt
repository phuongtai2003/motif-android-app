package dev.taiphuong.motif.core.testing.fake.widget

import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage

class FakeHomeScreen(
    override var kinds: Set<WidgetKind> = WidgetKind.entries.toSet() - WidgetKind.WEATHER,
    override var language: String = "en-US",
    var currentPlaces: Map<PlaceId, Set<WidgetArea>> = emptyMap(),
    var acceptsPin: Boolean = true,
) : HomeScreen {
    val asked: MutableList<Pair<WidgetCopy, WidgetPage>> = mutableListOf()
    val updated: MutableList<PlaceId> = mutableListOf()
    var updatesShown: Int = 0
        private set
    var onAsk: (suspend (WidgetCopy, WidgetPage) -> Unit)? = null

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
