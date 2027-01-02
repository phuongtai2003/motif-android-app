package dev.taiphuong.motif.feature.detail.impl.reel

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.usecase.ObserveIdsOfList
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

@OptIn(ExperimentalCoroutinesApi::class)
class ReelViewModelTest {
    private val feed = DesignList.Feed(type = null)
    private val saved = DesignList.Saved(tag = null)
    private val fiveDesigns = (1L..5).map { sampleDesign(it, "Design $it") }
    private val designs = FakeDesignRepository(fiveDesigns)
    private val collections = FakeCollectionRepository(fiveDesigns)
    private val widgetRepository = FakeHomeWidgetRepository()
    private val homeScreen = FakeHomeScreen()
    private var painter = FakeWidgetPainter()

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the third of five designs opens with the second before it and the fourth after it`() {
        val state = reel(opened = 3).state.value

        assertEquals(listOf<Long>(1, 2, 3, 4, 5), state.idNumbers())
        assertEquals(2, state.shown)
        assertEquals("Design 3", state.shownDesign?.design?.title)
        assertEquals(musicCard03, state.shownDesign?.manifest)
        assertEquals(fiveDesigns[2].recipe.resolved(musicCard03), state.shownDesign?.design?.recipe)
    }

    @Test
    fun `the designs of two pages before and after the shown one are read and no others`() {
        designs.setDesigns((1L..9).map { sampleDesign(it, "Design $it") })
        val viewModel = reel(opened = 5)
        assertEquals((3L..7).toList(), viewModel.readDesigns())

        viewModel.onIntent(ReelIntent.Show(page = 5))

        assertEquals((4L..8).toList(), viewModel.readDesigns())
    }

    @Test
    fun `a new design comes last and the shown page stays`() = runTest {
        val viewModel = reel(opened = 3)

        designs.addToFeed(listOf(sampleDesign(6, "New").recipe), DesignSource.SHUFFLE)

        assertEquals(listOf<Long>(1, 2, 3, 4, 5, 6), viewModel.state.value.idNumbers())
        assertEquals("Design 3", viewModel.shownTitle())
    }

    @Test
    fun `a hidden design keeps its place`() = runTest {
        val viewModel = reel(opened = 3)

        designs.hide(DesignId(1))

        assertEquals(listOf<Long>(1, 2, 3, 4, 5), viewModel.state.value.idNumbers())
        assertEquals("Design 3", viewModel.shownTitle())
    }

    @Test
    fun `the end of the stored Feed moves when its last design is hidden and stays in the reel`() = runTest {
        val reel = reel(opened = 5)

        designs.hide(DesignId(5))

        assertEquals(listOf<Long>(1, 2, 3, 4, 5), reel.state.value.idNumbers())
        assertEquals(DesignId(4), reel.state.value.lastStoredDesign)
    }

    @Test
    fun `a design that is not saved any more keeps its place and shows it`() = runTest {
        listOf<Long>(1, 2, 3).forEach { designs.save(DesignId(it)) }
        val viewModel = reel(opened = 2, list = saved)
        assertEquals(listOf<Long>(3, 2, 1), viewModel.state.value.idNumbers())

        viewModel.onIntent(ReelIntent.ToggleSave)
        designs.save(DesignId(5))

        assertEquals(listOf<Long>(3, 2, 1, 5), viewModel.state.value.idNumbers())
        assertEquals("Design 2", viewModel.shownTitle())
        assertEquals(false, viewModel.state.value.shownDesign?.design?.isSaved)
    }

    @Test
    fun `an opened design that is not in its list comes first`() = runTest {
        designs.save(DesignId(4))

        val state = reel(opened = 2, list = saved).state.value

        assertEquals(listOf<Long>(2, 4), state.idNumbers())
        assertEquals("Design 2", state.shownDesign?.design?.title)
    }

    @Test
    fun `a design on its own is the only page`() {
        val state = reel(opened = 2, list = DesignList.OnlyThisOne).state.value

        assertEquals(listOf<Long>(2), state.idNumbers())
        assertEquals("Design 2", state.shownDesign?.design?.title)
    }

    @Test
    fun `the next design that Create makes takes the place of the one before`() {
        val viewModel = reel(opened = 5, list = DesignList.OnlyThisOne)

        viewModel.onIntent(ReelIntent.Open(DesignId(4)))

        assertEquals(listOf<Long>(4), viewModel.state.value.idNumbers())
    }

    @Test
    fun `the reel closes when its only design is gone before it opens`() = runTest {
        val viewModel = reel(opened = 9, list = DesignList.OnlyThisOne)

        assertEquals(listOf<ReelEffect>(ReelEffect.LeaveMissingDesign), effectsOf(viewModel))
        assertTrue(viewModel.state.value.designs.isEmpty())
    }

    @Test
    fun `the reel closes when the opened design is gone before it opens and the list has others`() = runTest {
        val viewModel = reel(opened = 9)

        assertEquals(listOf<ReelEffect>(ReelEffect.LeaveMissingDesign), effectsOf(viewModel))
    }

    @Test
    fun `the reel closes when a design that is opened from outside is gone`() = runTest {
        val viewModel = reel(opened = 3)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ReelIntent.Open(DesignId(9)))

        assertEquals(listOf<ReelEffect>(ReelEffect.LeaveMissingDesign), effects)
    }

    @Test
    fun `a swipe to a design that is gone shows a page without a design and the reel stays`() = runTest {
        val viewModel = reel(opened = 1)
        val effects = effectsOf(viewModel)
        designs.setDesigns(fiveDesigns.filterNot { it.id == DesignId(5) })

        viewModel.onIntent(ReelIntent.Show(page = 4))
        viewModel.onIntent(ReelIntent.Open(DesignId(5)))

        assertTrue(DesignId(5) in viewModel.state.value.designs)
        assertNull(viewModel.state.value.shownDesign)
        assertEquals(listOf<ReelEffect>(ReelEffect.KeepPlace(DesignId(5))), effects)
    }

    @Test
    fun `the reel closes when its only design goes while it is open`() = runTest {
        val viewModel = reel(opened = 2, list = DesignList.OnlyThisOne)
        val effects = effectsOf(viewModel)
        assertEquals(emptyList(), effects)

        designs.setDesigns(emptyList())

        assertEquals(listOf<ReelEffect>(ReelEffect.LeaveMissingDesign), effects)
    }

    @Test
    fun `a design that goes among others leaves a page without a design`() = runTest {
        val viewModel = reel(opened = 3)
        val effects = effectsOf(viewModel)

        designs.setDesigns(fiveDesigns.filterNot { it.id == DesignId(3) })

        val state = viewModel.state.value
        assertEquals(listOf<Long>(1, 2, 3, 4, 5), state.idNumbers())
        assertTrue(DesignId(3) in state.designs)
        assertNull(state.shownDesign)
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `a design with an unknown template is a page without a design and the reel stays`() = runTest {
        val unknown = fiveDesigns[1].copy(recipe = fiveDesigns[1].recipe.copy(template = "gone_01"))
        designs.setDesigns(listOf(unknown))
        val viewModel = reel(opened = 2, list = DesignList.OnlyThisOne)

        assertTrue(DesignId(2) in viewModel.state.value.designs)
        assertNull(viewModel.state.value.shownDesign)
        assertEquals(emptyList(), effectsOf(viewModel))
    }

    @Test
    fun `a swipe keeps the new place and the open that follows from it changes nothing`() = runTest {
        val viewModel = reel(opened = 3)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ReelIntent.Show(page = 2))
        assertEquals(emptyList(), effects)
        viewModel.onIntent(ReelIntent.Show(page = 3))
        val stateAfterSwipe = viewModel.state.value
        viewModel.onIntent(ReelIntent.Open(DesignId(4)))

        assertEquals(stateAfterSwipe, viewModel.state.value)
        assertEquals("Design 4", viewModel.shownTitle())
        assertEquals(listOf<ReelEffect>(ReelEffect.KeepPlace(DesignId(4))), effects)
    }

    @Test
    fun `an open from outside jumps to its design and keeps no place`() = runTest {
        val viewModel = reel(opened = 1)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ReelIntent.Open(DesignId(5)))
        viewModel.onIntent(ReelIntent.Show(page = 4))

        assertEquals("Design 5", viewModel.shownTitle())
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `an open of a design that is not in the reel puts it first`() = runTest {
        designs.save(DesignId(1))
        designs.save(DesignId(2))
        val viewModel = reel(opened = 1, list = saved)

        viewModel.onIntent(ReelIntent.Open(DesignId(5)))

        assertEquals(listOf<Long>(5, 2, 1), viewModel.state.value.idNumbers())
        assertEquals("Design 5", viewModel.shownTitle())
    }

    @Test
    fun `a page that does not exist is not shown`() {
        val viewModel = reel(opened = 3)

        viewModel.onIntent(ReelIntent.Show(page = 9))

        assertEquals("Design 3", viewModel.shownTitle())
    }

    @Test
    fun `Save saves the shown design and a second tap takes the mark away`() = runTest {
        val viewModel = reel(opened = 3)
        viewModel.onIntent(ReelIntent.Show(page = 3))

        viewModel.onIntent(ReelIntent.ToggleSave)
        assertEquals(true, designs.design(DesignId(4))?.isSaved)
        assertEquals(false, designs.design(DesignId(3))?.isSaved)
        assertEquals(true, viewModel.state.value.shownDesign?.design?.isSaved)

        viewModel.onIntent(ReelIntent.ToggleSave)
        assertEquals(false, designs.design(DesignId(4))?.isSaved)
    }

    @Test
    fun `a second tap on Save while the first one is written does not write again`() = runTest {
        designs.writeMillis = 100
        designs.failsWrites = true
        val viewModel = reel(opened = 3)
        val effects = effectsOf(viewModel)

        repeat(2) { viewModel.onIntent(ReelIntent.ToggleSave) }
        advanceUntilIdle()

        assertEquals(listOf<ReelEffect>(ReelEffect.ShowSaveFailure), effects)
    }

    @Test
    fun `a failed save and a failed unsave each show a message and change nothing`() = runTest {
        designs.save(DesignId(2))
        designs.failsWrites = true
        val viewModel = reel(opened = 1)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ReelIntent.ToggleSave)
        assertEquals(listOf<ReelEffect>(ReelEffect.ShowSaveFailure), effects)
        assertEquals(false, viewModel.state.value.shownDesign?.design?.isSaved)

        viewModel.onIntent(ReelIntent.Show(page = 1))
        effects.clear()
        viewModel.onIntent(ReelIntent.ToggleSave)
        assertEquals(listOf<ReelEffect>(ReelEffect.ShowSaveFailure), effects)
        assertEquals(true, viewModel.state.value.shownDesign?.design?.isSaved)
    }

    @Test
    fun `three pages that came to rest in Feed are marked once when the reel is left`() {
        val viewModel = reel(opened = 2)
        listOf(2, 3, 2).forEach { viewModel.onIntent(ReelIntent.Show(it)) }
        assertEquals(emptyList(), designs.seenWrites)

        viewModel.onIntent(ReelIntent.Left)
        viewModel.onIntent(ReelIntent.Left)

        assertEquals(listOf(setOf(DesignId(2), DesignId(3), DesignId(4))), designs.seenWrites.toList())
    }

    @Test
    fun `pages that came to rest outside Feed are never marked`() {
        val otherLists = listOf(
            saved,
            DesignList.InCollection(CollectionId(1)),
            DesignList.History,
            DesignList.OnlyThisOne,
        )
        otherLists.forEach { list ->
            val viewModel = reel(opened = 2, list = list)
            viewModel.onIntent(ReelIntent.Show(page = 0))
            viewModel.onIntent(ReelIntent.Left)
        }

        assertEquals(emptyList(), designs.seenWrites)
    }

    @Test
    fun `the first new design takes the place of the last page of Feed`() = runTest {
        val viewModel = reel(opened = 5)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(ReelIntent.Show(page = 5))
        assertTrue(viewModel.state.value.isOnLastPage)
        assertNull(viewModel.state.value.shownDesign)

        designs.addToFeed(List(2) { sampleDesign(6, "New").recipe }, DesignSource.SHUFFLE)
        viewModel.onIntent(ReelIntent.Left)

        val state = viewModel.state.value
        assertEquals(listOf<Long>(1, 2, 3, 4, 5, 6, 7), state.idNumbers())
        assertEquals(DesignId(6), state.shownId)
        assertEquals("New", state.shownDesign?.design?.title)
        val expected = listOf<ReelEffect>(
            ReelEffect.KeepPlace(DesignId(5), isOnLastPage = true),
            ReelEffect.KeepPlace(DesignId(6)),
        )
        assertEquals(expected, effects)
        assertEquals(listOf(setOf(DesignId(5), DesignId(6))), designs.seenWrites.toList())
    }

    @Test
    fun `a tap on the last design leaves the last page`() {
        val viewModel = reel(opened = 5)
        viewModel.onIntent(ReelIntent.Show(page = 5))

        viewModel.onIntent(ReelIntent.Open(DesignId(5)))

        assertEquals("Design 5", viewModel.shownTitle())
    }

    @Test
    fun `no other list ends with a last page`() = runTest {
        designs.save(DesignId(2))
        val otherLists = listOf(
            saved,
            DesignList.InCollection(CollectionId(1)),
            DesignList.History,
            DesignList.OnlyThisOne,
        )
        otherLists.forEach { list ->
            val viewModel = reel(opened = 2, list = list)

            viewModel.onIntent(ReelIntent.Show(page = 1))

            assertEquals("Design 2", viewModel.shownTitle())
            assertEquals(1, viewModel.state.value.pageCount)
        }
    }

    @Test
    fun `Prompt and Customize open for the shown design and Back goes back`() = runTest {
        val viewModel = reel(opened = 3)
        val effects = effectsOf(viewModel)

        listOf(ReelIntent.ShowPrompt, ReelIntent.Customize, ReelIntent.GoBack).forEach(viewModel::onIntent)

        val expected = listOf(
            ReelEffect.Navigate(PromptNavKey(DesignId(3))),
            ReelEffect.Navigate(DetailNavKey(DesignId(3))),
            ReelEffect.GoBack,
        )
        assertEquals(expected, effects)
    }

    @Test
    fun `there is no Add to home screen for a card or for a widget kind that the phone does not show`() {
        val clock = Design(DesignId(11), strawberryClock)
        val month = Design(DesignId(12), sampleWidgets.first { it.blocks?.widget == WidgetKind.MONTH })
        designs.setDesigns(listOf(fiveDesigns.first(), clock, month))

        val cardState = reel(opened = 1).state.value
        assertFalse(checkNotNull(cardState.shownDesign).showsAddToHomeScreen(cardState.widgetKinds))

        val clockState = reel(opened = 11).state.value
        assertTrue(checkNotNull(clockState.shownDesign).showsAddToHomeScreen(clockState.widgetKinds))

        homeScreen.kinds = setOf(WidgetKind.CLOCK, WidgetKind.DATE)
        val clockOnlyState = reel(opened = 11).state.value
        val hiddenMonthState = reel(opened = 12).state.value
        assertTrue(checkNotNull(clockOnlyState.shownDesign).showsAddToHomeScreen(clockOnlyState.widgetKinds))
        assertFalse(checkNotNull(hiddenMonthState.shownDesign).showsAddToHomeScreen(hiddenMonthState.widgetKinds))

        homeScreen.kinds = emptySet()
        val noWidgetsState = reel(opened = 11).state.value
        assertEquals(emptySet(), noWidgetsState.widgetKinds)
        assertFalse(checkNotNull(noWidgetsState.shownDesign).showsAddToHomeScreen(noWidgetsState.widgetKinds))
    }

    @Test
    fun `Add to home screen shows for every widget kind`() {
        val dateRecipe = Recipe(
            template = ARRANGED_TEMPLATE,
            title = "Olive Day",
            slots = emptyMap(),
            tokens = defaultTokens,
            tags = listOf("earthy"),
            blocks = checkNotNull(readWidget("art: 🌿", WidgetKind.DATE)),
        )
        val byKind = WidgetKind.entries.mapIndexed { index, kind ->
            val recipe = if (kind == WidgetKind.DATE) {
                dateRecipe
            } else {
                sampleWidgets.first { it.blocks?.widget == kind }
            }
            kind to Design(DesignId(20L + index), recipe)
        }
        designs.setDesigns(byKind.map { it.second })

        byKind.forEach { (kind, design) ->
            val state = reel(opened = design.id.value).state.value
            val shown = checkNotNull(state.shownDesign).showsAddToHomeScreen(state.widgetKinds)
            assertTrue(shown, "No button for $kind")
        }
    }

    @Test
    fun `two taps on Add to home screen ask the phone once`() = runTest {
        val clock = Design(DesignId(11), strawberryClock)
        designs.setDesigns(listOf(clock))
        painter = FakeWidgetPainter(
            onPaintPreview = { widget, area, day ->
                delay(100)
                WidgetPage(area, widget.pageKeyOn(day, "en-US"), emptyList(), byteArrayOf(1))
            },
        )
        val viewModel = reel(opened = 11)
        val effects = effectsOf(viewModel)

        repeat(2) { viewModel.onIntent(ReelIntent.AddToHomeScreen) }
        advanceUntilIdle()

        assertEquals(1, homeScreen.asked.size)
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `a second tap on Add to home screen while waiting for the phone does nothing`() = runTest {
        val clock = Design(DesignId(11), strawberryClock)
        designs.setDesigns(listOf(clock))
        val finishWaiting = CompletableDeferred<Unit>()
        homeScreen.acceptsPin = false
        homeScreen.onAsk = { _, _ -> finishWaiting.await() }
        val viewModel = reel(opened = 11)
        val effects = effectsOf(viewModel)

        repeat(2) { viewModel.onIntent(ReelIntent.AddToHomeScreen) }
        finishWaiting.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, homeScreen.asked.size)
        assertEquals(listOf<ReelEffect>(ReelEffect.Navigate(AddWidgetNavKey(clock.id))), effects)
    }

    @Test
    fun `by hand and countdown and weather open the AddWidget sheet and failure shows a message`() = runTest {
        val clock = Design(DesignId(11), strawberryClock)
        val countdown = Design(DesignId(12), sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN })
        val weather = Design(DesignId(13), sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER })
        designs.setDesigns(listOf(clock, countdown, weather))

        homeScreen.acceptsPin = false
        val clockViewModel = reel(opened = 11)
        val clockEffects = effectsOf(clockViewModel)
        clockViewModel.onIntent(ReelIntent.AddToHomeScreen)
        assertEquals(listOf<ReelEffect>(ReelEffect.Navigate(AddWidgetNavKey(clock.id))), clockEffects)

        homeScreen.acceptsPin = true
        val countdownViewModel = reel(opened = 12)
        val countdownEffects = effectsOf(countdownViewModel)
        countdownViewModel.onIntent(ReelIntent.AddToHomeScreen)
        assertEquals(listOf<ReelEffect>(ReelEffect.Navigate(AddWidgetNavKey(countdown.id))), countdownEffects)

        val askedBefore = homeScreen.asked.size
        val weatherViewModel = reel(opened = 13)
        val weatherEffects = effectsOf(weatherViewModel)
        weatherViewModel.onIntent(ReelIntent.AddToHomeScreen)
        assertEquals(listOf<ReelEffect>(ReelEffect.Navigate(AddWidgetNavKey(weather.id))), weatherEffects)
        assertEquals(askedBefore, homeScreen.asked.size)

        widgetRepository.canStore = false
        val failedViewModel = reel(opened = 11)
        val failedEffects = effectsOf(failedViewModel)
        failedViewModel.onIntent(ReelIntent.AddToHomeScreen)
        assertEquals(listOf<ReelEffect>(ReelEffect.ShowAddWidgetFailure), failedEffects)
    }

    private fun reel(opened: Long, list: DesignList = feed): ReelViewModel {
        val templates = FakeTemplateRepository()
        return ReelViewModel(
            designRepository = designs,
            templateRepository = templates,
            observeIdsOfList = ObserveIdsOfList(designs, collections),
            rateDesign = RateDesign(designs, collections, templates, FakeTasteRepository()),
            homeScreen = homeScreen,
            addWidget = AddWidget(widgetRepository, painter, homeScreen),
            key = ReelNavKey(DesignId(opened), list),
        )
    }

    private fun TestScope.effectsOf(viewModel: ReelViewModel): MutableList<ReelEffect> {
        val effects = mutableListOf<ReelEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.collect(effects::add) }
        return effects
    }

    private fun ReelViewModel.shownTitle(): String? = state.value.shownDesign?.design?.title

    private fun ReelViewModel.readDesigns(): List<Long> = state.value.designs.keys.map { it.value }

    private fun ReelUiState.idNumbers(): List<Long> = ids.map { it.value }
}
