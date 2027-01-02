package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.forecastLoadedAt
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WeatherService
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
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
        val keepRight = keepWidgetsRight(homeScreen, repository, painter) { dayZero }

        keepRight()

        assertEquals(setOf(place), repository.keptPlaces)
        assertEquals(listOf(place), homeScreen.updated)
        assertNull(
            repository.page(widget.id, area, widget.pageKeyOn(dayZero.plus(-1, DateTimeUnit.DAY), homeScreen.language)),
        )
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
    fun `when fewer than thirty days remain only the missing days up to forty are drawn and older ones deleted`() =
        runTest {
            val repository = FakeHomeWidgetRepository()
            val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
            repository.put(widget.id, place)
            val homeScreen = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
            val painter = FakeWidgetPainter()
            var currentDay = dayZero
            val keepRight = keepWidgetsRight(homeScreen, repository, painter) { currentDay }

            keepRight()
            painter.painted.clear()

            currentDay = dayZero.plus(10, DateTimeUnit.DAY)
            keepRight()
            assertEquals(0, painter.painted.size)

            currentDay = dayZero.plus(11, DateTimeUnit.DAY)
            keepRight()
            assertEquals(11, painter.painted.size)
            assertNotNull(
                repository.page(
                    widget.id,
                    area,
                    widget.pageKeyOn(dayZero.plus(9, DateTimeUnit.DAY), homeScreen.language),
                ),
            )
            assertNotNull(
                repository.page(
                    widget.id,
                    area,
                    widget.pageKeyOn(dayZero.plus(10, DateTimeUnit.DAY), homeScreen.language),
                ),
            )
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
                    widget.pageKeyOn(dayZero.plus(8, DateTimeUnit.DAY), homeScreen.language),
                ),
            )
            assertEquals(42, repository.keysOf(widget.id, area).size)
        }

    @Test
    fun `an unknown place keeps the ready widget it took until put replaces it`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val first = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val byHand = PlaceId(7)

        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(byHand))

        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(byHand))

        repository.put(second.id, byHand)
        assertEquals(WidgetAtPlace.Found(second), repository.widgetAt(byHand))
    }

    @Test
    fun `a failed resize keeps the nearest page for the next update`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val refresh = keepWidgetsRight(home, repository, FakeWidgetPainter()) { dayZero }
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
        val refresh = keepWidgetsRight(home, repository, painter) { dayZero }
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

        keepWidgetsRight(home, FakeHomeWidgetRepository(), FakeWidgetPainter()) { dayZero }.invoke()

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
            override suspend fun keepOnly(places: suspend () -> Set<PlaceId>) {
                enteredKeepOnly.complete(Unit)
                proceed.await()
                repository.keepOnly(places)
            }
        }
        val refresh = keepWidgetsRight(home, delayed, painter) { dayZero }
        val firstRun = launch { refresh() }
        enteredKeepOnly.await()
        home.currentPlaces = mapOf(place to setOf(area))
        repository.put(first.id, place)
        val secondRun = launch { refresh() }
        proceed.complete(Unit)
        firstRun.join()
        secondRun.join()
        assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))

        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(place))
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
        val refresh = keepWidgetsRight(home, repository, painter) { dayZero }

        refresh()
        painter.painted.clear()

        home.language = "vi-VN"
        refresh()

        assertNotNull(repository.page(dateWidget.id, area, PageKey("vi-VN")))
        assertNull(repository.page(dateWidget.id, area, PageKey("en-US")))
        assertEquals(listOf(dateWidget), painter.painted.map { it.first })
    }

    @Test
    fun `a place that reports no area keeps all existing pictures of its widget`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.put(widget.id, place)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val refresh = keepWidgetsRight(home, repository, FakeWidgetPainter()) { dayZero }
        refresh()
        assertEquals(40, repository.keysOf(widget.id, area).size)

        home.currentPlaces = mapOf(place to emptySet())
        refresh()

        assertEquals(40, repository.keysOf(widget.id, area).size)
        assertNotNull(repository.page(widget.id, area, widget.pageKeyOn(dayZero, home.language)))
    }

    @Test
    fun `a picture that is never drawn holds back no other place`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val resized = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val other = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val otherPlace = PlaceId(2)
        repository.put(resized.id, place)
        repository.put(other.id, otherPlace)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area), otherPlace to setOf(area)))
        val painter = FakeWidgetPainter()
        val refresh = keepWidgetsRight(home, repository, painter) { dayZero }
        refresh()
        home.updated.clear()
        home.currentPlaces = mapOf(place to setOf(small), otherPlace to setOf(area))
        painter.onPaint = { _, _, _ -> awaitCancellation() }

        withTimeoutOrNull(8.seconds) { refresh() }

        assertEquals(listOf(place, otherPlace), home.updated)
    }

    @Test
    fun `a day that can not be drawn ends the drawing ahead of its area`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.put(widget.id, place)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val painter = FakeWidgetPainter()
        painter.onPaint = { model, targetArea, date ->
            if (date > dayZero) null else pageOf(model, targetArea, date, home.language)
        }

        keepWidgetsRight(home, repository, painter) { dayZero }.invoke()

        assertEquals(listOf(dayZero, dayZero.plus(1, DateTimeUnit.DAY)), painter.painted.map { it.third })
        assertEquals(1, repository.keysOf(widget.id, area).size)
    }

    @Test
    fun `showToday draws and updates a place while another run is still drawing ahead`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val month = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val newPlace = PlaceId(2)
        repository.put(month.id, place)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val painter = FakeWidgetPainter()
        painter.onPaint = { model, targetArea, date ->
            if (date > dayZero) awaitCancellation()
            pageOf(model, targetArea, date, home.language)
        }
        val keepRight = keepWidgetsRight(home, repository, painter) { dayZero }
        val longRun = launch { keepRight() }
        testScheduler.runCurrent()
        home.currentPlaces = mapOf(place to setOf(area), newPlace to setOf(small))
        repository.put(clock.id, newPlace)

        keepRight.showToday(newPlace)

        assertTrue(longRun.isActive)
        assertEquals(setOf(small), repository.areasOf(clock.id, PageKey("always")))
        assertEquals(listOf(place, newPlace), home.updated)
        longRun.cancel()
    }

    @Test
    fun `a new day is shown while another run is still drawing ahead`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        repository.put(widget.id, place)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val painter = FakeWidgetPainter()
        val keepRight = keepWidgetsRight(home, repository, painter) { dayZero }
        keepRight()
        home.currentPlaces = mapOf(place to setOf(area, small))
        painter.onPaint = { _, _, _ -> awaitCancellation() }
        val longRun = launch { keepRight() }
        testScheduler.runCurrent()
        home.updated.clear()

        val midnightRun = launch { keepRight() }
        testScheduler.runCurrent()

        assertEquals(listOf(place), home.updated)
        midnightRun.cancel()
        longRun.cancel()
    }

    @Test
    fun `without a home screen that shows widgets nothing is touched`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val home = FakeHomeScreen(kinds = emptySet(), currentPlaces = mapOf(place to setOf(area)))

        keepWidgetsRight(home, repository, FakeWidgetPainter()) { dayZero }.invoke()

        assertNull(repository.keptPlaces)
        assertEquals(emptyList(), home.updated)
    }

    @Test
    fun `using a pending design as a fallback does not consume its own add request`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val olderRequest = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val pendingRequest = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val otherPlace = PlaceId(2)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val refresh = keepWidgetsRight(home, repository, FakeWidgetPainter()) { dayZero }

        refresh.showToday(place)
        assertEquals(WidgetAtPlace.Found(pendingRequest), repository.widgetAt(place))
        assertTrue(repository.put(olderRequest.id, place))
        assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        refresh()
        home.currentPlaces += otherPlace to setOf(area)

        assertTrue(repository.put(pendingRequest.id, otherPlace))
    }

    @Test
    fun `a draw across midnight publishes the new day once its picture exists`() = runTest {
        val nextDay = dayZero.plus(1, DateTimeUnit.DAY)
        val repository = FakeHomeWidgetRepository()
        val month = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.put(month.id, place)
        val launcher = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        var currentDay = dayZero
        var shownPage: WidgetPage? = null
        val home = object : HomeScreen by launcher {
            override suspend fun update(place: PlaceId) {
                shownPage = repository.page(month.id, area, month.pageKeyOn(currentDay, launcher.language))
            }
        }
        val painter = FakeWidgetPainter(onPaint = { widget, targetArea, date ->
            currentDay = nextDay
            pageOf(widget, targetArea, date, launcher.language)
        })
        val refresh = keepWidgetsRight(home, repository, painter) { currentDay }

        refresh()

        val keyForToday = month.pageKeyOn(nextDay, launcher.language)
        assertNotNull(repository.page(month.id, area, keyForToday))
        assertEquals(keyForToday, shownPage?.key)
    }

    @Test
    fun `drawing ahead does not delete the picture from a completed resize update`() = runTest {
        val nextDay = dayZero.plus(1, DateTimeUnit.DAY)
        val repository = FakeHomeWidgetRepository()
        val month = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.put(month.id, place)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val drawingAhead = CompletableDeferred<Unit>()
        val resumeDrawing = CompletableDeferred<Unit>()
        val painter = FakeWidgetPainter(onPaint = { widget, targetArea, date ->
            if (targetArea == area && date == nextDay) {
                drawingAhead.complete(Unit)
                resumeDrawing.await()
            }
            pageOf(widget, targetArea, date, home.language)
        })
        val refresh = keepWidgetsRight(home, repository, painter) { dayZero }
        val earlierRun = launch { refresh() }
        drawingAhead.await()

        home.currentPlaces = mapOf(place to setOf(small))
        refresh.showToday(place)
        assertNotNull(repository.page(month.id, small, month.pageKeyOn(dayZero, home.language)))
        resumeDrawing.complete(Unit)
        earlierRun.join()

        assertNotNull(repository.page(month.id, small, month.pageKeyOn(dayZero, home.language)))
    }

    @Test
    fun `showUpdates runs once after today and once more only when days were drawn ahead`() = runTest {
        val clockRepository = FakeHomeWidgetRepository()
        val clock = assertNotNull(clockRepository.makeReady(strawberryClock, WidgetSetup.None))
        clockRepository.put(clock.id, place)
        val clockHome = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))

        keepWidgetsRight(clockHome, clockRepository, FakeWidgetPainter()) { dayZero }.invoke()

        assertEquals(1, clockHome.updatesShown)

        val monthRepository = FakeHomeWidgetRepository()
        val month = assertNotNull(monthRepository.makeReady(slowMonth, WidgetSetup.None))
        monthRepository.put(month.id, place)
        val monthHome = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val monthKeepRight = keepWidgetsRight(monthHome, monthRepository, FakeWidgetPainter()) { dayZero }

        monthKeepRight()
        assertEquals(2, monthHome.updatesShown)

        monthKeepRight()
        assertEquals(3, monthHome.updatesShown)

        val failingRepository = FakeHomeWidgetRepository()
        val failingMonth = assertNotNull(failingRepository.makeReady(slowMonth, WidgetSetup.None))
        failingRepository.put(failingMonth.id, place)
        val failingHome = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val failingPainter = FakeWidgetPainter(onPaint = { widget, targetArea, date ->
            if (date > dayZero) null else pageOf(widget, targetArea, date, failingHome.language)
        })

        keepWidgetsRight(failingHome, failingRepository, failingPainter) { dayZero }.invoke()

        assertEquals(1, failingHome.updatesShown)
    }

    @Test
    fun `showUpdates runs once after today and once more after drawing ahead with ten places`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val places = (1..10).associate { number ->
            val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
            val widgetPlace = PlaceId(number)
            repository.put(widget.id, widgetPlace)
            widgetPlace to setOf(area)
        }
        val home = FakeHomeScreen(currentPlaces = places)
        val keepRight = keepWidgetsRight(home, repository, FakeWidgetPainter()) { dayZero }

        keepRight()

        assertEquals(2, home.updatesShown)

        keepRight()

        assertEquals(3, home.updatesShown)
    }

    @Test
    fun `showToday shuffles the places that still need a picture`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widgetsByPlace = (1..6).associate { number ->
            val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
            val widgetPlace = PlaceId(number)
            repository.put(widget.id, widgetPlace)
            widgetPlace to widget
        }
        val home = FakeHomeScreen(currentPlaces = widgetsByPlace.keys.associateWith { setOf(area) })
        val painter = FakeWidgetPainter()
        val expectedOrder = widgetsByPlace.keys.shuffled(Random(1)).map(widgetsByPlace::getValue)
        assertNotEquals(widgetsByPlace.values.toList(), expectedOrder)

        keepWidgetsRight(home, repository, painter, random = Random(1)) { dayZero }.showToday()

        assertEquals(expectedOrder, painter.painted.map { it.first })
    }

    @Test
    fun `drawing ahead shuffles the order of widgets`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widgets = (1..6).map { number ->
            val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
            val widgetPlace = PlaceId(number)
            repository.put(widget.id, widgetPlace)
            repository.savePage(widget.id, pageOf(widget, area, dayZero, "en-US"))
            widgetPlace to widget
        }
        val home = FakeHomeScreen(currentPlaces = widgets.associate { (widgetPlace, _) -> widgetPlace to setOf(area) })
        val painter = FakeWidgetPainter()
        val expectedOrder = widgets.map { it.second }.shuffled(Random(1))
        assertNotEquals(widgets.map { it.second }, expectedOrder)

        keepWidgetsRight(home, repository, painter, random = Random(1)) { dayZero }.invoke()

        assertEquals(expectedOrder, painter.painted.map { it.first }.distinct())
    }

    @Test
    fun `an unreadable widget is treated like none when deciding what to draw`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val readable = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val unreadablePlace = PlaceId(1)
        val readablePlace = PlaceId(2)
        repository.put(readable.id, readablePlace)
        val flakyRepository = object : HomeWidgetRepository by repository {
            override suspend fun widgetAt(place: PlaceId): WidgetAtPlace =
                if (place == unreadablePlace) WidgetAtPlace.NotReadable else repository.widgetAt(place)
        }
        val home = FakeHomeScreen(
            currentPlaces = mapOf(unreadablePlace to setOf(area), readablePlace to setOf(area)),
        )
        val painter = FakeWidgetPainter()

        keepWidgetsRight(home, flakyRepository, painter) { dayZero }.invoke()

        assertEquals(listOf(readable), painter.painted.map { it.first })
        assertEquals(listOf(unreadablePlace, readablePlace), home.updated)
    }

    @Test
    fun `cleanup runs through the home screen`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        repository.put(widget.id, place)
        var cleanedUp = false
        val baseHome = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val home = object : HomeScreen by baseHome {
            override suspend fun cleanUp(repository: HomeWidgetRepository) {
                cleanedUp = true
            }
        }

        keepWidgetsRight(home, repository, FakeWidgetPainter()) { dayZero }.invoke()

        assertTrue(cleanedUp)
        assertNull(repository.keptPlaces)
    }

    @Test
    fun `an old forecast is loaded after the stored hour was shown and before days are drawn ahead`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val lagoonWeather = sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER }
        val weather = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(copenhagen)))
        repository.put(weather.id, place)
        val month = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val monthPlace = PlaceId(2)
        repository.put(month.id, monthPlace)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area), monthPlace to setOf(area)))
        var shownBeforeLoading = emptyList<PlaceId>()
        var drawnBeforeLoading = emptyList<LocalDate>()
        val painter = FakeWidgetPainter()
        val weatherService = FakeWeatherService(
            onForecast = {
                shownBeforeLoading = home.updated.toList()
                drawnBeforeLoading = painter.painted.map { it.third }
                forecastLoadedAt(home.now)
            },
        )

        keepWidgetsRight(home, repository, painter, weatherService) { dayZero }.invoke()

        assertEquals(setOf(place, monthPlace), shownBeforeLoading.toSet())
        assertEquals(setOf(dayZero), drawnBeforeLoading.toSet())
        assertEquals(place, home.updated.last())
        assertEquals(40, repository.keysOf(month.id, area).size)
    }

    private fun keepWidgetsRight(
        homeScreen: HomeScreen,
        repository: HomeWidgetRepository,
        painter: WidgetPainter,
        weatherService: WeatherService = FakeWeatherService(),
        random: Random = Random.Default,
        today: () -> LocalDate,
    ) = KeepWidgetsRight(
        homeScreen,
        repository,
        painter,
        KeepForecastsFresh(homeScreen, repository, weatherService),
        random,
        today,
    )

    private fun pageOf(widget: WidgetCopy, area: WidgetArea, day: LocalDate, language: String) =
        WidgetPage(area, widget.pageKeyOn(day, language), emptyList(), byteArrayOf(1))
}
