package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class KeepWidgetsRightTest {
    private val dayZero = LocalDate(2027, 5, 14)
    private val area = WidgetArea(406, 225)
    private val small = WidgetArea(195, 225)
    private val place = PlaceId(1)

    @Test
    fun `drawn today has a picture thirty days later and none on day forty one`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.put(widget.id, place)
        val homeScreen = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val painter = FakeWidgetPainter()
        val keepRight = KeepWidgetsRight(homeScreen, repository, painter) { dayZero }

        keepRight()

        assertEquals(setOf(place), repository.keptPlaces)
        assertEquals(listOf(place), homeScreen.updated)
        assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero, homeScreen.language)))
        assertNotNull(
            repository.page(widget.id, area, widget.pageKeyOn(dayZero.plus(30, DateTimeUnit.DAY), homeScreen.language)),
        )
        assertNull(
            repository.page(widget.id, area, widget.pageKeyOn(dayZero.plus(40, DateTimeUnit.DAY), homeScreen.language)),
        )
        assertEquals(40, repository.keysOf(widget.id, area).size)
    }

    @Test
    fun `when fewer than thirty days remain only the missing days up to forty are drawn and past ones deleted`() =
        runTest {
            val repository = FakeHomeWidgetRepository()
            val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
            repository.put(widget.id, place)
            val homeScreen = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
            val painter = FakeWidgetPainter()
            var currentDay = dayZero
            val keepRight = KeepWidgetsRight(homeScreen, repository, painter) { currentDay }

            keepRight()
            painter.painted.clear()

            currentDay = dayZero.plus(10, DateTimeUnit.DAY)
            keepRight()
            assertEquals(0, painter.painted.size)

            currentDay = dayZero.plus(11, DateTimeUnit.DAY)
            keepRight()
            assertEquals(11, painter.painted.size)
            assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(currentDay, homeScreen.language)))
            assertNotNull(
                repository.page(
                    widget.id,
                    area,
                    widget.pageKeyOn(currentDay.plus(39, DateTimeUnit.DAY), homeScreen.language),
                ),
            )
            assertNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero, homeScreen.language)))
            assertNull(
                repository.page(
                    widget.id,
                    area,
                    widget.pageKeyOn(dayZero.plus(10, DateTimeUnit.DAY), homeScreen.language),
                ),
            )
            assertEquals(40, repository.keysOf(widget.id, area).size)
        }

    @Test
    fun `an unknown place keeps the ready widget it took until put replaces it`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val first = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val byHand = PlaceId(7)

        assertEquals(first, repository.widgetAt(byHand))

        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertEquals(first, repository.widgetAt(byHand))

        repository.put(second.id, byHand)
        assertEquals(second, repository.widgetAt(byHand))
    }

    @Test
    fun `a failed resize keeps the nearest page for the next update`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val refresh = KeepWidgetsRight(home, repository, FakeWidgetPainter()) { dayZero }
        refresh()
        home.currentPlaces = mapOf(place to setOf(small))
        repository.canStore = false

        refresh()

        assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero, home.language)))
    }

    @Test
    fun `a second run launched during a resize ends with all forty pages of the small area`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val painter = FakeWidgetPainter()
        val refresh = KeepWidgetsRight(home, repository, painter) { dayZero }
        var secondRun: Job? = null
        painter.onPaint = { model, targetArea, date ->
            if (targetArea == area && date == LocalDate(2027, 5, 15)) {
                home.currentPlaces = mapOf(place to setOf(small))
                secondRun = launch { refresh() }
            }
            WidgetPage(targetArea, model.pageKeyOn(date, home.language), emptyList(), byteArrayOf(1))
        }

        refresh()
        assertNotNull(secondRun).join()

        assertEquals(40, repository.keysOf(widget.id, small).size)
        assertEquals(emptySet(), repository.keysOf(widget.id, area))
    }

    @Test
    fun `a manual place without a ready widget receives an update`() = runTest {
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))

        KeepWidgetsRight(home, FakeHomeWidgetRepository(), FakeWidgetPainter()) { dayZero }.invoke()

        assertEquals(listOf(place), home.updated)
    }

    @Test
    fun `a place put between the start of a run and its keepOnly keeps its widget`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val home = FakeHomeScreen(currentPlaces = emptyMap())
        val painter = FakeWidgetPainter()
        val enteredKeepOnly = CompletableDeferred<Unit>()
        val proceed = CompletableDeferred<Unit>()
        val delayed = object : HomeWidgetRepository by repository {
            override suspend fun keepOnly(places: () -> Set<PlaceId>) {
                enteredKeepOnly.complete(Unit)
                proceed.await()
                repository.keepOnly(places)
            }
        }
        val refresh = KeepWidgetsRight(home, delayed, painter) { dayZero }
        val firstRun = launch { refresh() }
        enteredKeepOnly.await()
        home.currentPlaces = mapOf(place to setOf(area))
        repository.put(first.id, place)
        val secondRun = launch { refresh() }
        proceed.complete(Unit)
        firstRun.join()
        secondRun.join()
        assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))

        assertEquals(first.id, repository.widgetAt(place)?.id)
    }

    @Test
    fun `language change redraws date and deletes old page while clock is not redrawn`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val dateRecipe = Recipe(
            template = ARRANGED_TEMPLATE,
            title = "Date",
            slots = emptyMap(),
            tokens = defaultTokens,
            tags = emptyList(),
            blocks = checkNotNull(readWidget("art: 🌿", WidgetKind.DATE)),
        )
        val dateWidget = assertNotNull(repository.makeReady(dateRecipe, WidgetSetup.None))
        val clockWidget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val datePlace = PlaceId(1)
        val clockPlace = PlaceId(2)
        repository.put(dateWidget.id, datePlace)
        repository.put(clockWidget.id, clockPlace)
        val home = FakeHomeScreen(
            language = "en-US",
            currentPlaces = mapOf(datePlace to setOf(area), clockPlace to setOf(area)),
        )
        val painter = FakeWidgetPainter(language = { home.language })
        val refresh = KeepWidgetsRight(home, repository, painter) { dayZero }

        refresh()
        painter.painted.clear()

        home.language = "vi-VN"
        refresh()

        assertNotNull(repository.page(dateWidget.id, area, PageKey("vi-VN")))
        assertNull(repository.page(dateWidget.id, area, PageKey("en-US")))
        assertEquals(listOf(dateWidget), painter.painted.map { it.first })
    }
}
