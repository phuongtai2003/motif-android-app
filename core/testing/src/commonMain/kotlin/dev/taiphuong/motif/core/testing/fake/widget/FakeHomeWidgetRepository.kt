package dev.taiphuong.motif.core.testing.fake.widget

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetDays
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.canHavePage
import kotlinx.datetime.LocalDate

private const val MAX_ASKED = 3

class FakeHomeWidgetRepository : HomeWidgetRepository {
    private var nextId = 1L
    private val widgets = mutableMapOf<HomeWidgetId, WidgetCopy>()
    private val places = mutableMapOf<PlaceId, HomeWidgetId>()
    private val asked = mutableListOf<HomeWidgetId>()
    private val pages = mutableMapOf<Triple<HomeWidgetId, WidgetArea, PageKey>, WidgetPage>()
    private val forecasts = mutableMapOf<HomeWidgetId, Forecast>()
    val savedDays: MutableMap<HomeWidgetId, WidgetDays> = mutableMapOf()

    var readyWidget: WidgetCopy? = null
        private set
    var canStore: Boolean = true
    var canRead: Boolean = true
    var keptPlaces: Set<PlaceId>? = null
        private set

    override suspend fun makeReady(recipe: Recipe, setup: WidgetSetup): HomeWidget? {
        if (!canStore) return null
        return HomeWidget(HomeWidgetId(nextId++), recipe, setup).also(::storeReady)
    }

    override suspend fun makeDesignOfTheDayReady(designs: List<DayDesign>, firstDay: LocalDate): DesignOfTheDay? {
        if (!canStore) return null
        val stored = widgets.values.filterIsInstance<DesignOfTheDay>().firstOrNull()
        return (stored ?: DesignOfTheDay(HomeWidgetId(nextId++), designs, firstDay)).also(::storeReady)
    }

    override suspend fun changeDesigns(widget: DesignOfTheDay): Boolean {
        val stored = widgets[widget.id] as? DesignOfTheDay ?: return false
        if (!widget.designs.containsAll(stored.designs)) deleteRemovedDesigns(widget)
        if (!canStore) return false
        widgets[widget.id] = widget
        if (readyWidget?.id == widget.id) readyWidget = widget
        return true
    }

    override suspend fun widgets(): List<WidgetCopy> = widgets.values.sortedByDescending { it.id.value }

    override suspend fun widgetAt(place: PlaceId): WidgetAtPlace {
        if (!canRead) return WidgetAtPlace.NotReadable
        val existing = places[place]
        if (existing != null) return widgets[existing]?.let(WidgetAtPlace::Found) ?: WidgetAtPlace.None
        val ready = readyWidget ?: return WidgetAtPlace.None
        if (canStore) places[place] = ready.id
        return WidgetAtPlace.Found(ready)
    }

    override suspend fun put(id: HomeWidgetId, place: PlaceId): Boolean {
        if (!canStore || id !in widgets) return false
        places[place] = id
        asked.remove(id)
        return true
    }

    override suspend fun keepOnly(places: suspend () -> Set<PlaceId>) {
        val active = places()
        keptPlaces = active
        this.places.keys.retainAll(active)
        val keptIds = (this.places.values + listOfNotNull(readyWidget?.id) + asked).toSet()
        widgets.keys.retainAll(keptIds)
        pages.keys.retainAll { it.first in keptIds }
        savedDays.keys.retainAll(keptIds)
        forecasts.keys.retainAll(keptIds)
    }

    override suspend fun keepCopies(newest: Int, picked: Set<HomeWidgetId>) {
        val keptIds = buildSet {
            addAll(widgets.values.sortedByDescending { it.id.value }.take(newest).map { it.id })
            addAll(picked)
            readyWidget?.id?.let(::add)
            addAll(asked)
        }
        places.entries.retainAll { it.value in keptIds }
        widgets.keys.retainAll(keptIds)
        pages.keys.retainAll { it.first in keptIds }
        savedDays.keys.retainAll(keptIds)
        forecasts.keys.retainAll(keptIds)
    }

    override suspend fun page(id: HomeWidgetId, area: WidgetArea, key: PageKey): WidgetPage? =
        pages[Triple(id, area, key)]

    override suspend fun keysOf(id: HomeWidgetId, area: WidgetArea): Set<PageKey> =
        pages.keys.filter { it.first == id && it.second == area }.map { it.third }.toSet()

    override suspend fun areasOf(id: HomeWidgetId, key: PageKey): Set<WidgetArea> =
        pages.keys.filter { it.first == id && it.third == key }.map { it.second }.toSet()

    override suspend fun savePage(id: HomeWidgetId, page: WidgetPage): Boolean {
        if (!canStore || widgets[id]?.canHavePage(page.key) == false) return false
        pages[Triple(id, page.area, page.key)] = page
        return true
    }

    override suspend fun saveDays(id: HomeWidgetId, days: WidgetDays): Boolean {
        val widget = widgets[id] ?: return false
        if (!canStore || days.days.any { !widget.canHavePage(it.page) }) return false
        savedDays[id] = days
        return true
    }

    override suspend fun saveForecast(id: HomeWidgetId, forecast: Forecast): Boolean {
        if (!canStore || id !in widgets) return false
        forecasts[id] = forecast
        return true
    }

    override suspend fun forecastOf(id: HomeWidgetId): Forecast? = forecasts[id]

    override suspend fun deletePage(id: HomeWidgetId, area: WidgetArea, key: PageKey) {
        pages.remove(Triple(id, area, key))
    }

    override suspend fun keepPages(id: HomeWidgetId, pages: Map<WidgetArea, Set<PageKey>>) {
        this.pages.keys.retainAll { (widgetId, area, key) ->
            widgetId != id || key in pages[area].orEmpty()
        }
    }

    private fun deleteRemovedDesigns(widget: DesignOfTheDay) {
        savedDays.remove(widget.id)
        pages.keys.retainAll { (widgetId, _, key) -> widgetId != widget.id || widget.canHavePage(key) }
    }

    private fun storeReady(widget: WidgetCopy) {
        widgets[widget.id] = widget
        readyWidget = widget
        asked.remove(widget.id)
        asked += widget.id
        while (asked.size > MAX_ASKED) asked.removeAt(0)
    }
}
