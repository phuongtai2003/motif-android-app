package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class KeepWidgetsRightTest {
    private val dayZero = LocalDate(2027, 5, 14)
    private val area = WidgetArea(406, 225)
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
        assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero)))
        assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero.plus(30, DateTimeUnit.DAY))))
        assertNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero.plus(40, DateTimeUnit.DAY))))
        assertEquals(40, repository.keysOf(widget.id, area).size)
    }

    @Test
    fun `when fewer than thirty days remain only the missing days up to forty are drawn`() = runTest {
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
        assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(currentDay)))
        assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(currentDay.plus(39, DateTimeUnit.DAY))))
        assertNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero)))
        assertNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero.plus(10, DateTimeUnit.DAY))))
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
}
