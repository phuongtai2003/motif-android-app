package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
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
            deletePagesOfRemovedDesigns()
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

    private suspend fun drawMissingAreasOfToday(widget: WidgetCopy, place: PlaceId) {
        val day = today()
        drawMissingAreas(widget, place, day)
        val currentDay = today()
        if (currentDay != day) drawMissingAreas(widget, place, currentDay)
    }

    private suspend fun drawMissingAreas(widget: WidgetCopy, place: PlaceId, day: LocalDate) {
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
        val areasByWidget = copiesAt(places).groupBy({ it.first }, { it.second })
        areasByWidget.entries.shuffled(random).forEach { (widget, areasOfPlaces) ->
            areasOfPlaces.flatten().toSet().shuffled(random).forEach { if (drawAhead(widget, it)) hasDrawn = true }
            deleteOldPagesIfReady(widget.id)
        }
        return hasDrawn
    }

    private suspend fun deleteOldPagesIfReady(id: HomeWidgetId) {
        val copies = copiesAt(homeScreen.places()).filter { (widget, _) -> widget.id == id }
        if (copies.isEmpty() || copies.any { (_, areas) -> areas.isEmpty() }) return
        val (widget, _) = copies.last()
        val areas = copies.flatMap { (_, areas) -> areas }.toSet()
        if (areasOfToday(widget).containsAll(areas)) deleteOldPages(widget, areas)
    }

    private suspend fun copiesAt(places: Map<PlaceId, Set<WidgetArea>>): List<Pair<WidgetCopy, Set<WidgetArea>>> =
        places.entries.mapNotNull { (place, areas) -> widgetOrNull(place)?.let { it to areas } }

    private suspend fun drawAhead(widget: WidgetCopy, area: WidgetArea): Boolean {
        val drawnPages = repository.keysOf(widget.id, area)
        val days = widget.daysToDrawAhead(today(), drawnPages, homeScreen.language)
        for (day in days) {
            if (!draw(widget, area, day)) return day != days.first()
        }
        return days.isNotEmpty()
    }

    private suspend fun draw(widget: WidgetCopy, area: WidgetArea, day: LocalDate): Boolean {
        val page = painter.paint(widget, area, day) ?: return false
        return repository.savePage(widget.id, page)
    }

    private suspend fun deletePagesOfRemovedDesigns() {
        repository.widgets().filterIsInstance<DesignOfTheDay>().forEach { widget ->
            val drawnAreas = widget.keysInUse().flatMap { repository.areasOf(widget.id, it) }.toSet()
            deleteOldPages(widget, drawnAreas)
        }
    }

    private suspend fun deleteOldPages(widget: WidgetCopy, areas: Set<WidgetArea>) {
        val keys = widget.keysInUse()
        repository.keepPages(widget.id, areas.associateWith { keys })
    }

    private fun WidgetCopy.keysInUse(): Set<PageKey> {
        val today = today()
        return (-DAYS_KEPT_BEFORE_TODAY until DAYS_TO_DRAW_AHEAD)
            .map { keyOn(today.plus(it, DateTimeUnit.DAY)) }
            .toSet()
    }

    private suspend fun areasOfToday(widget: WidgetCopy): Set<WidgetArea> = areasOf(widget, today())

    private suspend fun areasOf(widget: WidgetCopy, day: LocalDate): Set<WidgetArea> =
        repository.areasOf(widget.id, widget.keyOn(day))

    private suspend fun widgetOrNull(place: PlaceId): WidgetCopy? =
        (repository.widgetAt(place) as? WidgetAtPlace.Found)?.widget

    private fun WidgetCopy.keyOn(day: LocalDate): PageKey = pageKeyOn(day, homeScreen.language)
}
