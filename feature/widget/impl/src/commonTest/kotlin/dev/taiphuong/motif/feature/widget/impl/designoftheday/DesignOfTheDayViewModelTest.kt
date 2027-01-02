package dev.taiphuong.motif.feature.widget.impl.designoftheday

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.domain.widget.usecase.FollowSavedDesigns
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.domain.widget.usecase.ObserveDesignsOfTheDay
import dev.taiphuong.motif.feature.widget.impl.savedDesigns
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DesignOfTheDayViewModelTest {
    private val sampleToday = LocalDate(2027, 5, 14)
    private val designs = FakeDesignRepository()
    private val widgetRepository = FakeHomeWidgetRepository()
    private val homeScreen = FakeHomeScreen()
    private val painter = FakeWidgetPainter()

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the sheet shows the saved designs and follows a change while it is open`() {
        save(savedDesigns.drop(1))
        val viewModel = viewModel()
        assertEquals(listOf(6L, 5L, 4L, 3L, 2L, 1L), viewModel.shownIds())

        save(savedDesigns)

        assertEquals(listOf(7L, 6L, 5L, 4L, 3L, 2L, 1L), viewModel.shownIds())
    }

    @Test
    fun `without a saved design nothing is added`() {
        val viewModel = viewModel()

        viewModel.onIntent(DesignOfTheDayIntent.Add)

        assertEquals(DesignOfTheDayUiState(designs = emptyList()), viewModel.state.value)
        assertEquals(emptyList(), homeScreen.asked)
        assertEquals(null, widgetRepository.readyWidget)
    }

    @Test
    fun `Add asks the home screen once for two taps and closes the sheet`() = runTest {
        save(savedDesigns)
        val answer = CompletableDeferred<Unit>()
        homeScreen.onAsk = { _, _ -> answer.await() }
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        repeat(2) { viewModel.onIntent(DesignOfTheDayIntent.Add) }
        answer.complete(Unit)
        viewModel.onIntent(DesignOfTheDayIntent.Add)

        val widget = assertIs<DesignOfTheDay>(homeScreen.asked.single().first)
        assertEquals(savedDesigns.map { it.id }, widget.designs.map { it.id })
        assertEquals(sampleToday, widget.firstDay)
        assertEquals(listOf<DesignOfTheDayEffect>(DesignOfTheDayEffect.Dismiss), effects)
    }

    @Test
    fun `a home screen that can not ask opens the steps by hand and they come back with the saved state`() = runTest {
        save(savedDesigns)
        homeScreen.acceptsPin = false
        val savedState = SavedStateHandle()
        val viewModel = viewModel(savedState)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(DesignOfTheDayIntent.Add)

        assertTrue(viewModel.state.value.isByHand)
        assertFalse(viewModel.state.value.isAdding)
        assertEquals(emptyList(), effects)
        assertTrue(viewModel(savedState).state.value.isByHand)
    }

    @Test
    fun `when the widget can not be stored the sheet reports it and Add works again`() = runTest {
        save(savedDesigns)
        widgetRepository.canStore = false
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        viewModel.onIntent(DesignOfTheDayIntent.Add)

        assertEquals(listOf<DesignOfTheDayEffect>(DesignOfTheDayEffect.ShowFailure), effects)
        assertFalse(viewModel.state.value.isAdding)

        widgetRepository.canStore = true
        viewModel.onIntent(DesignOfTheDayIntent.Add)

        assertEquals(DesignOfTheDayEffect.Dismiss, effects.last())
    }

    @Test
    fun `closing the steps by hand does not stop the drawing of the seven pictures`() = runTest {
        save(savedDesigns)
        homeScreen.acceptsPin = false
        homeScreen.onAsk = { widget, _ ->
            homeScreen.currentPlaces = mapOf(PlaceId(widget.id.value.toInt()) to setOf(WidgetArea(338, 160)))
        }
        painter.onPaint = { widget, area, day ->
            delay(100)
            WidgetPage(area, widget.pageKeyOn(day, "en-US"), emptyList(), byteArrayOf(1))
        }
        val viewModel = viewModel()
        val sheet = ViewModelStore().apply { put("sheet", viewModel) }
        viewModel.onIntent(DesignOfTheDayIntent.Add)
        assertEquals(1, painter.painted.size)

        sheet.clear()
        advanceUntilIdle()

        assertEquals(7, painter.painted.size)
    }

    @Test
    fun `a design that is removed while the sheet adds the widget leaves the widget`() {
        save(savedDesigns)
        homeScreen.onAsk = { _, _ -> save(savedDesigns.drop(1)) }

        viewModel().onIntent(DesignOfTheDayIntent.Add)

        assertEquals(listOf(6L, 5L, 4L, 3L, 2L, 1L), storedIds())
    }

    @Test
    fun `a design that is removed before the sheet is closed in the middle of adding leaves the widget too`() {
        save(savedDesigns)
        painter.onPaintPreview = { _, _, _ -> awaitCancellation() }
        val viewModel = viewModel()
        val sheet = ViewModelStore().apply { put("sheet", viewModel) }
        viewModel.onIntent(DesignOfTheDayIntent.Add)
        save(savedDesigns.drop(1))

        sheet.clear()

        assertEquals(listOf(6L, 5L, 4L, 3L, 2L, 1L), storedIds())
    }

    private fun storedIds(): List<Long> =
        assertIs<DesignOfTheDay>(widgetRepository.readyWidget).designs.map { it.id.value }

    private fun save(newestFirst: List<DayDesign>) =
        designs.setDesigns(newestFirst.map { Design(it.id, it.recipe, isSaved = true) })

    private fun viewModel(savedState: SavedStateHandle = SavedStateHandle()): DesignOfTheDayViewModel {
        val observeDesignsOfTheDay = ObserveDesignsOfTheDay(designs, FakeTemplateRepository())
        val keepForecastsFresh = KeepForecastsFresh(homeScreen, widgetRepository, FakeWeatherService())
        val keepWidgetsRight =
            KeepWidgetsRight(homeScreen, widgetRepository, painter, keepForecastsFresh) { sampleToday }
        return DesignOfTheDayViewModel(
            observeDesignsOfTheDay = observeDesignsOfTheDay,
            addWidget = AddWidget(widgetRepository, painter, homeScreen) { sampleToday },
            keepWidgetsRight = keepWidgetsRight,
            followSavedDesigns = FollowSavedDesigns(observeDesignsOfTheDay, widgetRepository, keepWidgetsRight) {
                sampleToday
            },
            savedState = savedState,
        )
    }

    private fun DesignOfTheDayViewModel.shownIds(): List<Long>? = state.value.designs?.map { it.id.value }

    private fun TestScope.effectsOf(viewModel: DesignOfTheDayViewModel): MutableList<DesignOfTheDayEffect> {
        val effects = mutableListOf<DesignOfTheDayEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.collect(effects::add) }
        return effects
    }
}
