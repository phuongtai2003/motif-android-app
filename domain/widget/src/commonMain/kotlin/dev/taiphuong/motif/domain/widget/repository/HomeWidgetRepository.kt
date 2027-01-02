package dev.taiphuong.motif.domain.widget.repository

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
import kotlinx.datetime.LocalDate

interface HomeWidgetRepository {
    suspend fun makeReady(recipe: Recipe, setup: WidgetSetup): HomeWidget?

    suspend fun makeDesignOfTheDayReady(designs: List<DayDesign>, firstDay: LocalDate): DesignOfTheDay?

    suspend fun changeDesigns(widget: DesignOfTheDay): Boolean

    suspend fun widgets(): List<WidgetCopy>

    suspend fun widgetAt(place: PlaceId): WidgetAtPlace

    suspend fun put(id: HomeWidgetId, place: PlaceId): Boolean

    suspend fun keepOnly(places: suspend () -> Set<PlaceId>)

    suspend fun keepCopies(newest: Int, picked: Set<HomeWidgetId>)

    suspend fun page(id: HomeWidgetId, area: WidgetArea, key: PageKey): WidgetPage?

    suspend fun keysOf(id: HomeWidgetId, area: WidgetArea): Set<PageKey>

    suspend fun areasOf(id: HomeWidgetId, key: PageKey): Set<WidgetArea>

    suspend fun savePage(id: HomeWidgetId, page: WidgetPage): Boolean

    suspend fun saveDays(id: HomeWidgetId, days: WidgetDays): Boolean

    suspend fun saveForecast(id: HomeWidgetId, forecast: Forecast): Boolean

    suspend fun forecastOf(id: HomeWidgetId): Forecast?

    suspend fun deletePage(id: HomeWidgetId, area: WidgetArea, key: PageKey)

    suspend fun keepPages(id: HomeWidgetId, pages: Map<WidgetArea, Set<PageKey>>)
}
