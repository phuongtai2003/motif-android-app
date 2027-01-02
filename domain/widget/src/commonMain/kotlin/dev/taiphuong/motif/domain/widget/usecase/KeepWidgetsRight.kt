package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.DAYS_TO_DRAW_AHEAD
import dev.taiphuong.motif.domain.widget.rule.daysToDrawAhead
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlin.random.Random
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private const val DAYS_KEPT_BEFORE_TODAY = 2

class KeepWidgetsRight(
    private val homeScreen: HomeScreen,
    private val repository: HomeWidgetRepository,
    private val painter: WidgetPainter,
    private val random: Random = Random.Default,
    private val today: () -> LocalDate = ::today,
) {
    private val lock = Mutex()

    suspend operator fun invoke() {
        if (homeScreen.kinds.isEmpty()) return
        showToday()
        lock.withLock {
            homeScreen.cleanUp(repository)
            if (drawAhead(homeScreen.places())) homeScreen.showUpdates()
        }
    }

    suspend fun showToday() {
        val places = homeScreen.places()
        places.keys.filter { hasPageOfToday(it) }.forEach { homeScreen.update(it) }
        places.filterNot { (place, areas) -> hasAllPagesOfToday(place, areas) }
            .keys
            .shuffled(random)
            .forEach { showToday(it) }
        if (places.isNotEmpty()) homeScreen.showUpdates()
    }

    suspend fun showToday(place: PlaceId) {
        val widget = widgetOrNull(place)
        if (widget != null) drawMissingAreasOfToday(widget, place)
        homeScreen.update(place)
    }

    private suspend fun drawMissingAreasOfToday(widget: HomeWidget, place: PlaceId) {
        val day = today()
        drawMissingAreas(widget, place, day)
        val currentDay = today()
        if (currentDay != day) drawMissingAreas(widget, place, currentDay)
    }

    private suspend fun drawMissingAreas(widget: HomeWidget, place: PlaceId, day: LocalDate) {
        val areas = homeScreen.places()[place].orEmpty()
        (areas - areasOf(widget, day)).forEach { draw(widget, it, day) }
    }

    private suspend fun hasPageOfToday(place: PlaceId): Boolean {
        val widget = widgetOrNull(place) ?: return true
        return areasOfToday(widget).isNotEmpty()
    }

    private suspend fun hasAllPagesOfToday(place: PlaceId, areas: Set<WidgetArea>): Boolean {
        val widget = widgetOrNull(place) ?: return true
        val drawnAreas = areasOfToday(widget)
        return drawnAreas.isNotEmpty() && drawnAreas.containsAll(areas)
    }

    private suspend fun drawAhead(places: Map<PlaceId, Set<WidgetArea>>): Boolean {
        var hasDrawn = false
        val areasByWidget = places.entries
            .mapNotNull { (place, areas) -> widgetOrNull(place)?.let { it to areas } }
            .groupBy({ it.first }, { it.second })
        areasByWidget.entries.shuffled(random).forEach { (widget, areasOfPlaces) ->
            areasOfPlaces.flatten().toSet().shuffled(random).forEach { if (drawAhead(widget, it)) hasDrawn = true }
            deleteOldPagesIfReady(widget)
        }
        return hasDrawn
    }

    private suspend fun deleteOldPagesIfReady(widget: HomeWidget) {
        val areasOfPlaces = homeScreen.places().entries
            .filter { (place, _) -> widgetOrNull(place)?.id == widget.id }
            .map { (_, areas) -> areas }
        if (areasOfPlaces.isEmpty() || areasOfPlaces.any { it.isEmpty() }) return
        val areas = areasOfPlaces.flatten().toSet()
        if (areasOfToday(widget).containsAll(areas)) deleteOldPages(widget, areas)
    }

    private suspend fun drawAhead(widget: HomeWidget, area: WidgetArea): Boolean {
        val drawnPages = repository.keysOf(widget.id, area)
        val days = widget.daysToDrawAhead(today(), drawnPages, homeScreen.language)
        for (day in days) {
            if (!draw(widget, area, day)) return day != days.first()
        }
        return days.isNotEmpty()
    }

    private suspend fun draw(widget: HomeWidget, area: WidgetArea, day: LocalDate): Boolean {
        val page = painter.paint(widget, area, day) ?: return false
        return repository.savePage(widget.id, page)
    }

    private suspend fun deleteOldPages(widget: HomeWidget, areas: Set<WidgetArea>) {
        val today = today()
        val keys = (-DAYS_KEPT_BEFORE_TODAY until DAYS_TO_DRAW_AHEAD)
            .map { widget.keyOn(today.plus(it, DateTimeUnit.DAY)) }
            .toSet()
        repository.keepPages(widget.id, areas.associateWith { keys })
    }

    private suspend fun areasOfToday(widget: HomeWidget): Set<WidgetArea> = areasOf(widget, today())

    private suspend fun areasOf(widget: HomeWidget, day: LocalDate): Set<WidgetArea> =
        repository.areasOf(widget.id, widget.keyOn(day))

    private suspend fun widgetOrNull(place: PlaceId): HomeWidget? =
        (repository.widgetAt(place) as? WidgetAtPlace.Found)?.widget

    private fun HomeWidget.keyOn(day: LocalDate): PageKey = pageKeyOn(day, homeScreen.language)
}
