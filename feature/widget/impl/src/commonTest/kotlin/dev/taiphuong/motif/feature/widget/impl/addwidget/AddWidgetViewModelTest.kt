package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.rule.MAX_DAYS_LEFT
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@OptIn(ExperimentalCoroutinesApi::class)
class AddWidgetViewModelTest {
    private val sampleToday = LocalDate(2027, 5, 14)
    private val countdownRecipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }
    private val countdownDesign = Design(DesignId(1), countdownRecipe)
    private val clockDesign = Design(DesignId(2), strawberryClock)
    private val designs = FakeDesignRepository(listOf(countdownDesign, clockDesign))
    private val widgetRepository = FakeHomeWidgetRepository()
    private val homeScreen = FakeHomeScreen()
    private var painter = FakeWidgetPainter()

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
        val previewCaption = viewModel.state.value.previewRecipe?.blocks?.rows
            ?.flatMap { it.blocks }?.find { it.kind == BlockKind.CAPTION }?.value(0)
        assertEquals("days to Kyoto", previewCaption)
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
        val savedCaption = asked.recipe.blocks?.rows
            ?.flatMap { it.blocks }?.find { it.kind == BlockKind.CAPTION }?.value(0)
        assertEquals("until Kyoto", savedCaption)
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

    private fun viewModel(
        id: DesignId,
        savedState: SavedStateHandle = SavedStateHandle(),
        today: LocalDate = sampleToday,
    ): AddWidgetViewModel = AddWidgetViewModel(
        designRepository = designs,
        templateRepository = FakeTemplateRepository(),
        addWidget = AddWidget(widgetRepository, painter, homeScreen) { today },
        keepWidgetsRight = KeepWidgetsRight(homeScreen, widgetRepository, painter) { today },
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
