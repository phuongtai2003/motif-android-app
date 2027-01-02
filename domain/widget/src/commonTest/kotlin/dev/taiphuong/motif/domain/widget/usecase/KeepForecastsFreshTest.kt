package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.forecastLoadedAt
import dev.taiphuong.motif.core.testing.fixture.kolkata
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

class KeepForecastsFreshTest {
    private var now = Instant.parse("2027-05-14T12:10:00Z")
    private val newForecast = forecastLoadedAt(now)
    private val lagoonWeather = sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER }
    private val repository = FakeHomeWidgetRepository()
    private val homeScreen = FakeHomeScreen()
    private val weatherService = FakeWeatherService(onForecast = { newForecast })
    private val keepForecastsFresh = KeepForecastsFresh(homeScreen, repository, weatherService) { now }

    @Test
    fun `a phone without a weather widget on its home screen loads nothing`() = runTest {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        put(clock.id, PlaceId(1))
        assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(copenhagen)))

        keepForecastsFresh()

        assertEquals(emptyList(), weatherService.askedCities)
    }

    @Test
    fun `a phone whose widgets load by themselves or that has no widgets loads nothing`() = runTest {
        addWeather(copenhagen, listOf(PlaceId(1)))

        homeScreen.widgetsLoadForecasts = true
        keepForecastsFresh()
        homeScreen.widgetsLoadForecasts = false
        homeScreen.kinds = emptySet()
        keepForecastsFresh()

        assertEquals(emptyList(), weatherService.askedCities)
    }

    @Test
    fun `a widget without a forecast gets one and is shown again at each of its places`() = runTest {
        val id = addWeather(copenhagen, listOf(PlaceId(1), PlaceId(2)))

        keepForecastsFresh()

        assertEquals(listOf(copenhagen), weatherService.askedCities)
        assertEquals(newForecast, repository.forecastOf(id))
        assertEquals(listOf(PlaceId(1), PlaceId(2)), homeScreen.updated)
    }

    @Test
    fun `a forecast is loaded again from three hours on and when it is from the future`() = runTest {
        assertEquals(0, requestsWithForecastOfAge(0.seconds))
        assertEquals(0, requestsWithForecastOfAge(3.hours - 1.seconds))
        assertEquals(1, requestsWithForecastOfAge(3.hours))
        assertEquals(1, requestsWithForecastOfAge((-1).minutes))
    }

    @Test
    fun `the first failure ends the loading until the next hour and keeps the old forecast`() = runTest {
        val first = addWeather(copenhagen, listOf(PlaceId(1)))
        val second = addWeather(kolkata, listOf(PlaceId(2)))
        val old = forecastLoadedAt(now - 4.hours)
        repository.saveForecast(first, old)
        weatherService.onForecast = { null }

        keepForecastsFresh()
        now = Instant.parse("2027-05-14T12:59:00Z")
        keepForecastsFresh()

        assertEquals(listOf(copenhagen), weatherService.askedCities)
        assertEquals(old, repository.forecastOf(first))
        assertNull(repository.forecastOf(second))
        assertEquals(emptyList(), homeScreen.updated)

        now = Instant.parse("2027-05-14T13:00:00Z")
        keepForecastsFresh()
        assertEquals(listOf(copenhagen, copenhagen), weatherService.askedCities)
    }

    @Test
    fun `a failure does not stop the loading after the clock was set back`() = runTest {
        addWeather(copenhagen, listOf(PlaceId(1)))
        weatherService.onForecast = { null }
        keepForecastsFresh()

        now -= 3.hours
        keepForecastsFresh()

        assertEquals(2, weatherService.askedCities.size)
    }

    @Test
    fun `two runs at once make one request also when it fails`() = runTest {
        addWeather(copenhagen, listOf(PlaceId(1)))
        weatherService.onForecast = {
            delay(5.seconds)
            null
        }

        listOf(launch { keepForecastsFresh() }, launch { keepForecastsFresh() }).joinAll()
        assertEquals(1, weatherService.askedCities.size)

        now += 1.hours
        keepForecastsFresh()
        assertEquals(2, weatherService.askedCities.size)
    }

    private suspend fun requestsWithForecastOfAge(age: Duration): Int {
        weatherService.askedCities.clear()
        val id = addWeather(copenhagen, listOf(PlaceId(1)))
        repository.saveForecast(id, forecastLoadedAt(now - age))
        keepForecastsFresh()
        return weatherService.askedCities.size
    }

    private suspend fun addWeather(city: City, places: List<PlaceId>): HomeWidgetId {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(city)))
        places.forEach { put(widget.id, it) }
        return widget.id
    }

    private suspend fun put(id: HomeWidgetId, place: PlaceId) {
        repository.put(id, place)
        homeScreen.currentPlaces += place to setOf(WidgetArea(406, 225))
    }
}
