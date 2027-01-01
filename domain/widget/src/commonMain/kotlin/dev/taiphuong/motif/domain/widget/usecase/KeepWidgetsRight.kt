package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.rule.DAYS_TO_DRAW_AHEAD
import dev.taiphuong.motif.domain.widget.rule.daysToDrawAhead
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class KeepWidgetsRight(
    private val homeScreen: HomeScreen,
    private val repository: HomeWidgetRepository,
    private val painter: WidgetPainter,
    private val today: () -> LocalDate = ::today,
) {
    suspend operator fun invoke() {
        val places = homeScreen.places()
        repository.keepOnly(places.keys)
        val day = today()
        val widgetsById = linkedMapOf<HomeWidgetId, HomeWidget>()
        val areasByWidget = linkedMapOf<HomeWidgetId, MutableSet<WidgetArea>>()
        places.forEach { (place, areas) ->
            val widget = repository.widgetAt(place) ?: return@forEach
            widgetsById[widget.id] = widget
            val widgetAreas = areasByWidget.getOrPut(widget.id) { linkedSetOf() }
            areas.forEach { area ->
                ensurePage(widget, area, day)
                widgetAreas += area
            }
            homeScreen.update(place)
        }
        widgetsById.forEach { (id, widget) ->
            val areas = areasByWidget[id].orEmpty()
            areas.forEach { area -> drawAhead(widget, area, day) }
            val keptKeys = List(DAYS_TO_DRAW_AHEAD) { widget.pageKeyOn(day.plus(it, DateTimeUnit.DAY)) }.toSet()
            repository.keepPages(id, areas.associateWith { keptKeys })
        }
    }

    private suspend fun ensurePage(widget: HomeWidget, area: WidgetArea, day: LocalDate) {
        if (widget.pageKeyOn(day) in repository.keysOf(widget.id, area)) return
        painter.paint(widget, area, day)?.let { repository.savePage(widget.id, it) }
    }

    private suspend fun drawAhead(widget: HomeWidget, area: WidgetArea, day: LocalDate) {
        val existing = repository.keysOf(widget.id, area)
        widget.daysToDrawAhead(day, existing).forEach { futureDay ->
            painter.paint(widget, area, futureDay)?.let { repository.savePage(widget.id, it) }
        }
    }
}
