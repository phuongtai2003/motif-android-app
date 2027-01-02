package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.forecastLoadedAt
import dev.taiphuong.motif.core.testing.fixture.kolkata
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.CitySearch
import dev.taiphuong.motif.domain.widget.rule.MAX_DAYS_LEFT
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@OptIn(ExperimentalCoroutinesApi::class)
class AddWidgetViewModelTest {
    private val sampleToday = LocalDate(2027, 5, 14)
    private val countdownRecipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }
    private val countdownDesign = Design(DesignId(1), countdownRecipe)
    private val clockDesign = Design(DesignId(2), strawberryClock)
    private val weatherDesign =
        Design(DesignId(5), sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER })
    private val designs = FakeDesignRepository(listOf(countdownDesign, clockDesign, weatherDesign))
    private val widgetRepository = FakeHomeWidgetRepository()
    private val homeScreen = FakeHomeScreen()
    private var painter = FakeWidgetPainter()
    private val weatherService = FakeWeatherService()
    private val freshForecast = forecastLoadedAt(homeScreen.now)
    private val keepForecastsFresh = KeepForecastsFresh(homeScreen, widgetRepository, weatherService)

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `countdown opens with the design text and waits for both text and day before enabling Add`() {
        val viewModel = viewModel(countdownDesign.id)

        assertEquals(AddWidgetStep.COUNTDOWN, viewModel.state.value.step)
        assertEquals("days until Japan", viewModel.state.value.text)
        assertNull(viewModel.state.value.day)
        assertFalse(viewModel.state.value.canAdd)

        val picked = LocalDate(2027, 6, 20)
        viewModel.onIntent(AddWidgetIntent.OpenCalendar)
        assertTrue(viewModel.state.value.isCalendarOpen)
        viewModel.onIntent(AddWidgetIntent.SetDay(picked))
        assertFalse(viewModel.state.value.isCalendarOpen)
        assertEquals(picked, viewModel.state.value.day)
        assertEquals(37, viewModel.state.value.previewDaysLeft)
        assertTrue(viewModel.state.value.canAdd)

        viewModel.onIntent(AddWidgetIntent.SetText("   "))
        assertFalse(viewModel.state.value.canAdd)

        viewModel.onIntent(AddWidgetIntent.SetText("days to Kyoto"))
        assertTrue(viewModel.state.value.canAdd)
        assertEquals("days to Kyoto", viewModel.state.value.previewRecipe?.caption())
    }

    @Test
    fun `text is capped at thirty characters and day is limited to tomorrow through 999 days ahead`() {
        val viewModel = viewModel(countdownDesign.id)

        viewModel.onIntent(AddWidgetIntent.SetText("123456789012345678901234567890extra"))
        assertEquals(30, viewModel.state.value.text.length)
        assertEquals("123456789012345678901234567890", viewModel.state.value.text)

        viewModel.onIntent(AddWidgetIntent.SetDay(sampleToday))
        assertNull(viewModel.state.value.day)
        viewModel.onIntent(AddWidgetIntent.SetDay(sampleToday.plus(MAX_DAYS_LEFT + 1, DateTimeUnit.DAY)))
        assertNull(viewModel.state.value.day)

        val tomorrow = sampleToday.plus(1, DateTimeUnit.DAY)
        viewModel.onIntent(AddWidgetIntent.SetDay(tomorrow))
        assertEquals(tomorrow, viewModel.state.value.day)

        val maxDay = sampleToday.plus(MAX_DAYS_LEFT, DateTimeUnit.DAY)
        viewModel.onIntent(AddWidgetIntent.SetDay(maxDay))
        assertEquals(maxDay, viewModel.state.value.day)
    }

    @Test
    fun `a text that is too long never ends with half an emoji`() {
        val viewModel = viewModel(countdownDesign.id)

        viewModel.onIntent(AddWidgetIntent.SetText("12345678901234567890123456789🍓"))

        assertEquals("12345678901234567890123456789", viewModel.state.value.text)
    }

    @Test
    fun `a picked day that has come while the app was closed is empty again`() {
        val savedState = SavedStateHandle()
        viewModel(
            countdownDesign.id,
            savedState,
        ).onIntent(AddWidgetIntent.SetDay(sampleToday.plus(1, DateTimeUnit.DAY)))

        val nextDay = viewModel(countdownDesign.id, savedState, today = sampleToday.plus(1, DateTimeUnit.DAY))

        assertNull(nextDay.state.value.day)
        assertFalse(nextDay.state.value.canAdd)
    }

    @Test
    fun `the widget has the values that its design leaves out`() {
        val withoutRadius = countdownRecipe.copy(tokens = countdownRecipe.tokens - "radius")
        designs.setDesigns(listOf(Design(DesignId(3), withoutRadius)))
        val viewModel = viewModel(DesignId(3))

        viewModel.onIntent(AddWidgetIntent.SetDay(LocalDate(2027, 6, 20)))
        viewModel.onIntent(AddWidgetIntent.Add)

        val added = assertIs<HomeWidget>(homeScreen.asked.single().first).recipe
        assertEquals(defaultTokens["radius"], added.tokens["radius"])
        assertEquals(added, viewModel.state.value.previewRecipe)
    }

    @Test
    fun `typed text and picked day and by hand step survive process death in saved state`() {
        val savedState = SavedStateHandle()
        val first = viewModel(countdownDesign.id, savedState)
        val picked = LocalDate(2027, 6, 20)
        first.onIntent(AddWidgetIntent.SetText("days to Tokyo"))
        first.onIntent(AddWidgetIntent.SetDay(picked))

        val restored = viewModel(countdownDesign.id, savedState)
        assertEquals("days to Tokyo", restored.state.value.text)
        assertEquals(picked, restored.state.value.day)
        assertEquals(AddWidgetStep.COUNTDOWN, restored.state.value.step)

        homeScreen.acceptsPin = false
        restored.onIntent(AddWidgetIntent.Add)
        assertEquals(AddWidgetStep.BY_HAND, restored.state.value.step)

        val restoredByHand = viewModel(countdownDesign.id, savedState)
        assertEquals(AddWidgetStep.BY_HAND, restoredByHand.state.value.step)
        assertEquals("days to Tokyo", restoredByHand.state.value.text)
    }

    @Test
    fun `adding a countdown asks the home screen and dismisses while ignoring a second tap`() = runTest {
        painter = FakeWidgetPainter(
            onPaintPreview = { widget, area, day ->
                delay(100)
                WidgetPage(area, widget.pageKeyOn(day, "en-US"), emptyList(), byteArrayOf(1))
            },
        )
        val viewModel = viewModel(countdownDesign.id)
        val effects = effectsOf(viewModel)
        val picked = LocalDate(2027, 6, 20)
        viewModel.onIntent(AddWidgetIntent.SetText("until Kyoto"))
        viewModel.onIntent(AddWidgetIntent.SetDay(picked))

        repeat(2) { viewModel.onIntent(AddWidgetIntent.Add) }
        advanceUntilIdle()

        assertEquals(1, homeScreen.asked.size)
        val asked = assertIs<HomeWidget>(homeScreen.asked.single().first)
        assertEquals(WidgetSetup.Countdown(picked), asked.setup)
        assertEquals("until Kyoto", asked.recipe.caption())
        assertEquals(listOf<AddWidgetEffect>(AddWidgetEffect.Dismiss), effects)
    }

    @Test
    fun `when the home screen refuses a countdown the sheet moves to three steps by hand`() = runTest {
        homeScreen.acceptsPin = false
        val viewModel = viewModel(countdownDesign.id)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(AddWidgetIntent.SetDay(LocalDate(2027, 6, 20)))

        viewModel.onIntent(AddWidgetIntent.Add)

        assertEquals(AddWidgetStep.BY_HAND, viewModel.state.value.step)
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `a second tap on Add while waiting for the phone does nothing`() = runTest {
        val finishWaiting = CompletableDeferred<Unit>()
        homeScreen.acceptsPin = false
        homeScreen.onAsk = { _, _ -> finishWaiting.await() }
        val viewModel = viewModel(countdownDesign.id)
        viewModel.onIntent(AddWidgetIntent.SetDay(LocalDate(2027, 6, 20)))

        repeat(2) { viewModel.onIntent(AddWidgetIntent.Add) }
        finishWaiting.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, homeScreen.asked.size)
        assertEquals(AddWidgetStep.BY_HAND, viewModel.state.value.step)
    }

    @Test
    fun `when adding fails the sheet stays on the form and reports failure`() = runTest {
        widgetRepository.canStore = false
        val viewModel = viewModel(countdownDesign.id)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(AddWidgetIntent.SetDay(LocalDate(2027, 6, 20)))

        viewModel.onIntent(AddWidgetIntent.Add)

        assertEquals(AddWidgetStep.COUNTDOWN, viewModel.state.value.step)
        assertEquals(listOf<AddWidgetEffect>(AddWidgetEffect.ShowFailure), effects)
    }

    @Test
    fun `a non countdown widget opens directly on the three steps by hand`() {
        val viewModel = viewModel(clockDesign.id)

        assertEquals(AddWidgetStep.BY_HAND, viewModel.state.value.step)
        assertEquals(strawberryClock.blocks?.rows, viewModel.state.value.recipe?.blocks?.rows)
    }

    @Test
    fun `a missing design dismisses the sheet`() = runTest {
        val viewModel = viewModel(DesignId(999))

        assertEquals(listOf<AddWidgetEffect>(AddWidgetEffect.Dismiss), effectsOf(viewModel))
    }

    @Test
    fun `opening the steps by hand starts drawing placed widgets`() = runTest {
        val ready = assertNotNull(widgetRepository.makeReady(strawberryClock, WidgetSetup.None))
        val place = PlaceId(ready.id.value.toInt())
        val area = WidgetArea(338, 160)
        widgetRepository.put(ready.id, place)
        homeScreen.currentPlaces = mapOf(place to setOf(area))

        viewModel(clockDesign.id)

        assertEquals(1, painter.painted.size)
        assertEquals(1, homeScreen.updatesShown)
    }

    @Test
    fun `closing the steps by hand does not stop the drawing of the days ahead`() = runTest {
        val month = sampleWidgets.first { it.blocks?.widget == WidgetKind.MONTH }
        val ready = assertNotNull(widgetRepository.makeReady(month, WidgetSetup.None))
        val place = PlaceId(ready.id.value.toInt())
        homeScreen.currentPlaces = mapOf(place to setOf(WidgetArea(338, 160)))
        designs.setDesigns(listOf(Design(DesignId(4), month)))
        painter = FakeWidgetPainter(
            onPaint = { widget, area, day ->
                delay(100)
                WidgetPage(area, widget.pageKeyOn(day, "en-US"), emptyList(), byteArrayOf(1))
            },
        )
        val sheet = ViewModelStore()
        sheet.put("sheet", viewModel(DesignId(4)))
        assertEquals(1, painter.painted.size)

        sheet.clear()
        advanceUntilIdle()

        assertEquals(40, painter.painted.size)
        assertEquals(2, homeScreen.updatesShown)
    }

    @Test
    fun `countdown draws only once the sheet moves to the steps by hand`() = runTest {
        homeScreen.acceptsPin = false
        homeScreen.onAsk = { widget, _ ->
            val place = PlaceId(widget.id.value.toInt())
            homeScreen.currentPlaces = mapOf(place to setOf(WidgetArea(338, 160)))
        }
        val viewModel = viewModel(countdownDesign.id)
        assertEquals(0, painter.painted.size)

        viewModel.onIntent(AddWidgetIntent.SetDay(LocalDate(2027, 6, 20)))
        viewModel.onIntent(AddWidgetIntent.Add)

        assertEquals(AddWidgetStep.BY_HAND, viewModel.state.value.step)
        assertEquals(1, painter.painted.size)
        assertEquals(1, homeScreen.updatesShown)
    }

    @Test
    fun `weather opens with an empty city and sends nothing`() = runTest {
        val viewModel = viewModel(weatherDesign.id)
        advanceUntilIdle()

        assertEquals(AddWidgetStep.CITY, viewModel.state.value.step)
        assertEquals(WeatherUiState(), viewModel.state.value.weather)
        assertFalse(viewModel.state.value.canAdd)
        assertEquals(emptyList(), weatherService.searches)
    }

    @Test
    fun `typing sends one search after the pause in the language of the phone`() = runTest {
        weatherService.onSearch = { CitySearch.Found(listOf(copenhagen)) }
        val viewModel = viewModel(weatherDesign.id)

        listOf("Co", "Cop", " Copenh ").forEach {
            viewModel.onIntent(AddWidgetIntent.SetCityText(it))
            advanceTimeBy(500)
        }
        assertEquals(emptyList(), weatherService.searches)
        advanceUntilIdle()

        assertEquals(listOf("Copenh" to homeScreen.language), weatherService.searches)
        assertEquals(WeatherUiState(text = " Copenh ", places = listOf(copenhagen)), viewModel.state.value.weather)
        assertEquals(emptyList(), weatherService.askedCities)
    }

    @Test
    fun `fewer than two letters send nothing`() = runTest {
        val viewModel = viewModel(weatherDesign.id)

        listOf("C", " C ", "C1", "🌧️", "12", "", "Co", "C").forEach {
            viewModel.onIntent(AddWidgetIntent.SetCityText(it))
            advanceTimeBy(if (it == "Co") 500 else 1_000)
        }

        assertEquals(emptyList(), weatherService.searches)
        assertEquals(WeatherUiState(text = "C"), viewModel.state.value.weather)
    }

    @Test
    fun `a city text has one line of sixty characters at most`() = runTest {
        val viewModel = viewModel(weatherDesign.id)

        viewModel.onIntent(AddWidgetIntent.SetCityText("Ho Chi\n" + "x".repeat(1_000)))
        advanceUntilIdle()

        val expected = "Ho Chi " + "x".repeat(53)
        assertEquals(expected, viewModel.state.value.weather.text)
        assertEquals(listOf(expected), weatherService.searches.map { it.first })
    }

    @Test
    fun `a late answer never replaces the places of a newer text`() = runTest {
        weatherService.onSearch = { name ->
            withContext(NonCancellable) { delay(if (name == "Copenhagen") 5_000 else 100) }
            CitySearch.Found(listOf(if (name == "Copenhagen") copenhagen else kolkata))
        }
        val viewModel = viewModel(weatherDesign.id)

        viewModel.onIntent(AddWidgetIntent.SetCityText("Copenhagen"))
        advanceTimeBy(1_000)
        assertTrue(viewModel.state.value.weather.isLoading)
        viewModel.onIntent(AddWidgetIntent.SetCityText("Kolkata"))
        assertEquals(WeatherUiState(text = "Kolkata"), viewModel.state.value.weather)
        advanceUntilIdle()

        assertEquals(WeatherUiState(text = "Kolkata", places = listOf(kolkata)), viewModel.state.value.weather)
    }

    @Test
    fun `a name that no city has is a problem of its own`() = runTest {
        val viewModel = viewModel(weatherDesign.id)

        viewModel.onIntent(AddWidgetIntent.SetCityText("Copnhagn"))
        advanceUntilIdle()

        assertEquals(WeatherUiState("Copnhagn", problem = CityProblem.NONE_FOUND), viewModel.state.value.weather)
    }

    @Test
    fun `without a connection Try again searches the same text at once`() = runTest {
        weatherService.onSearch = { CitySearch.NoConnection }
        val viewModel = viewModel(weatherDesign.id)
        viewModel.onIntent(AddWidgetIntent.SetCityText("Copenhagen"))
        advanceUntilIdle()
        val withProblem = viewModel.state.value.weather
        weatherService.onSearch = { CitySearch.Found(listOf(copenhagen)) }

        viewModel.onIntent(AddWidgetIntent.TryAgain)

        assertEquals(WeatherUiState("Copenhagen", problem = CityProblem.NO_CONNECTION), withProblem)
        assertEquals(listOf("Copenhagen", "Copenhagen"), weatherService.searches.map { it.first })
        assertEquals(WeatherUiState("Copenhagen", places = listOf(copenhagen)), viewModel.state.value.weather)
    }

    @Test
    fun `a picked place puts its name and its weather of now into the preview`() = runTest {
        weatherService.onForecast = { freshForecast }
        val viewModel = viewModel(weatherDesign.id)

        pickCopenhagen(viewModel)

        val state = viewModel.state.value
        val texts = homeScreen.weatherNow(copenhagen, freshForecast)
        val picked =
            WeatherUiState("Copenhagen", city = copenhagen, forecast = freshForecast, texts = texts)
        assertEquals(picked, state.weather)
        assertEquals("Copenhagen", state.previewRecipe?.caption())
        assertTrue(state.canAdd)
        assertEquals(listOf(copenhagen), weatherService.askedCities)
        assertEquals(1, weatherService.searches.size)
    }

    @Test
    fun `a second tap on a place makes no second request`() = runTest {
        weatherService.onForecast = {
            delay(1_000)
            freshForecast
        }
        val viewModel = viewModel(weatherDesign.id)

        pickCopenhagen(viewModel)
        viewModel.onIntent(AddWidgetIntent.PickCity(copenhagen))
        advanceUntilIdle()

        assertEquals(listOf(copenhagen), weatherService.askedCities)
        assertTrue(viewModel.state.value.canAdd)
    }

    @Test
    fun `a tap on an old place does not stop a newer search`() = runTest {
        weatherService.onSearch = { name -> CitySearch.Found(listOf(if (name == "Cop") copenhagen else kolkata)) }
        val viewModel = viewModel(weatherDesign.id)
        viewModel.onIntent(AddWidgetIntent.SetCityText("Cop"))
        advanceUntilIdle()

        viewModel.onIntent(AddWidgetIntent.SetCityText("Kol"))
        viewModel.onIntent(AddWidgetIntent.PickCity(copenhagen))
        advanceUntilIdle()

        assertEquals(WeatherUiState("Kol", places = listOf(kolkata)), viewModel.state.value.weather)
        assertEquals(emptyList(), weatherService.askedCities)
    }

    @Test
    fun `typing after a picked place removes it and its late forecast never comes back`() = runTest {
        weatherService.onForecast = {
            withContext(NonCancellable) { delay(5_000) }
            freshForecast
        }
        val viewModel = viewModel(weatherDesign.id)
        pickCopenhagen(viewModel)
        assertTrue(viewModel.state.value.weather.isLoading)
        assertFalse(viewModel.state.value.canAdd)

        viewModel.onIntent(AddWidgetIntent.SetCityText("C"))
        advanceUntilIdle()

        assertEquals(WeatherUiState("C"), viewModel.state.value.weather)
        assertFalse(viewModel.state.value.canAdd)
    }

    @Test
    fun `a place without a forecast cannot be added and Try again loads its forecast`() = runTest {
        val viewModel = viewModel(weatherDesign.id)
        pickCopenhagen(viewModel)
        val failed = viewModel.state.value
        weatherService.onForecast = { freshForecast }

        viewModel.onIntent(AddWidgetIntent.TryAgain)

        assertEquals(
            WeatherUiState("Copenhagen", problem = CityProblem.NO_CONNECTION, city = copenhagen),
            failed.weather,
        )
        assertFalse(failed.canAdd)
        assertTrue(viewModel.state.value.canAdd)
        assertNull(viewModel.state.value.weather.problem)
        assertEquals(listOf(copenhagen, copenhagen), weatherService.askedCities)
        assertEquals(listOf("Cop"), weatherService.searches.map { it.first })
    }

    @Test
    fun `only Add stores the city and its forecast and then asks the phone`() = runTest {
        weatherService.onForecast = { freshForecast }
        val viewModel = viewModel(weatherDesign.id)
        val effects = effectsOf(viewModel)
        pickCopenhagen(viewModel)
        assertEquals(emptyList(), widgetRepository.widgets())

        viewModel.onIntent(AddWidgetIntent.Add)

        val asked = assertIs<HomeWidget>(homeScreen.asked.single().first)
        assertEquals(WidgetSetup.Weather(copenhagen), asked.setup)
        assertEquals("Copenhagen", asked.recipe.caption())
        assertEquals(freshForecast, widgetRepository.forecastOf(asked.id))
        assertEquals(listOf<AddWidgetEffect>(AddWidgetEffect.Dismiss), effects)
        assertEquals(1, weatherService.askedCities.size)
    }

    @Test
    fun `the steps by hand show the chosen city although its text was typed again while adding`() = runTest {
        val finishWaiting = CompletableDeferred<Unit>()
        homeScreen.acceptsPin = false
        homeScreen.onAsk = { _, _ -> finishWaiting.await() }
        weatherService.onForecast = { freshForecast }
        val viewModel = viewModel(weatherDesign.id)
        pickCopenhagen(viewModel)

        viewModel.onIntent(AddWidgetIntent.Add)
        viewModel.onIntent(AddWidgetIntent.SetCityText("Kolkata"))
        finishWaiting.complete(Unit)
        advanceUntilIdle()

        assertEquals(AddWidgetStep.BY_HAND, viewModel.state.value.step)
        assertEquals("Copenhagen", viewModel.state.value.previewRecipe?.caption())
        assertNotNull(viewModel.state.value.weather.texts)
        assertEquals(listOf("Cop"), weatherService.searches.map { it.first })
    }

    @Test
    fun `after the system ended Motif only the typed text is left and searched again`() = runTest {
        weatherService.onForecast = { freshForecast }
        val savedState = SavedStateHandle()
        val first = viewModel(weatherDesign.id, savedState)
        pickCopenhagen(first)
        assertEquals("Copenhagen", first.state.value.weather.text)
        assertEquals(listOf<Any?>("Cop"), savedState.keys().map { savedState.get<Any>(it) })

        val restored = viewModel(weatherDesign.id, savedState)
        advanceUntilIdle()

        assertEquals(WeatherUiState("Cop", places = listOf(copenhagen)), restored.state.value.weather)
        assertEquals(listOf("Cop", "Cop"), weatherService.searches.map { it.first })
    }

    private fun TestScope.pickCopenhagen(viewModel: AddWidgetViewModel) {
        weatherService.onSearch = { CitySearch.Found(listOf(copenhagen)) }
        viewModel.onIntent(AddWidgetIntent.SetCityText("Cop"))
        advanceUntilIdle()
        viewModel.onIntent(AddWidgetIntent.PickCity(copenhagen))
    }

    private fun Recipe.caption(): String? =
        blocks?.rows?.flatMap { it.blocks }?.find { it.kind == BlockKind.CAPTION }?.value(0)

    private fun viewModel(
        id: DesignId,
        savedState: SavedStateHandle = SavedStateHandle(),
        today: LocalDate = sampleToday,
    ): AddWidgetViewModel = AddWidgetViewModel(
        designRepository = designs,
        templateRepository = FakeTemplateRepository(),
        addWidget = AddWidget(widgetRepository, painter, homeScreen) { today },
        keepWidgetsRight = KeepWidgetsRight(homeScreen, widgetRepository, painter, keepForecastsFresh) { today },
        weatherService = weatherService,
        homeScreen = homeScreen,
        savedState = savedState,
        key = AddWidgetNavKey(id),
        today = { today },
    )

    private fun TestScope.effectsOf(viewModel: AddWidgetViewModel): MutableList<AddWidgetEffect> {
        val effects = mutableListOf<AddWidgetEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.collect(effects::add) }
        return effects
    }
}
