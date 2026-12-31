package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.testing.asPagingSourceFactory
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MIX_TIMEOUT_MILLIS = 10_000L
private const val MILLIS_UNTIL_SEEN = 1_500L
private const val FRAMES_AFTER_A_TAP = 30
private const val REPLY_MILLIS = 100L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class FeedWithoutCellsTest {
    @get:Rule(order = AROUND_COMPOSE_RULE)
    val emptyMainThread = EmptyMainThread()

    @get:Rule
    val composeRule = createComposeRule()

    private val templates = listOf(musicCard03, ctaButton01)
    private val deletedTemplate = ctaButton01.copy(id = "deleted_01")
    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val lostButton = sampleDesign(2, "Lost Button").let { design ->
        design.copy(recipe = design.recipe.copy(template = deletedTemplate.id))
    }

    private val engine = FakeModelEngine(replyMillis = REPLY_MILLIS)
    private var isAway by mutableStateOf(false)
    private val longFeed = List(200) { sampleDesign(it + 1L, "Design ${it + 1}") } +
        sampleDesign(1000, "Lemon Press").let { it.copy(recipe = it.recipe.copy(template = ctaButton01.id)) }

    @Test
    fun `a type whose only design has no template shows the footer, and Quick mix and Retry work there`() {
        val repository = FakeDesignRepository(listOf(tidalGlass, lostButton), templates + deletedTemplate)
        val viewModel = show(repository)
        composeRule.onNodeWithText("Buttons").performClick()
        composeRule.onNodeWithText("Quick mix").assertIsDisplayed()

        repository.failsWrites = true
        composeRule.onNodeWithText("Quick mix").performClick()
        waitForText("Retry")
        repository.failsWrites = false
        composeRule.onNodeWithText("Retry").performClick()
        waitUntil { viewModel.state.value.mix == MixState.ADDED }

        val firstNewButton = repository.addedPages.single().first().title
        composeRule.onNodeWithContentDescription("$firstNewButton, button").assertIsDisplayed()
    }

    @Test
    fun `a quick mix that works after one that failed starts no page of the model`() {
        val repository = FakeDesignRepository(List(20) { sampleDesign(it + 1L, "Design ${it + 1}") }, templates)
        val pageDone = LoadMoreState.Done(mixedBecause = null)
        val viewModel = show(repository, FakeModelRepository())
        waitForText("Design 1")
        grid().performScrollToIndex(20)
        waitUntil { viewModel.state.value.loadMore == pageDone }
        val promptsOfFirstPage = engine.prompts.size

        repository.failsWrites = true
        composeRule.runOnIdle { viewModel.onIntent(FeedIntent.QuickMix) }
        waitUntil { viewModel.state.value.mix == MixState.FAILED }
        repository.failsWrites = false
        grid().performScrollToIndex(40)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Quick mix").performClick()
        waitUntil { viewModel.state.value.mix == MixState.ADDED }
        composeRule.waitForIdle()

        assertEquals(LoadMoreState.Paused, viewModel.state.value.loadMore)
        assertEquals(promptsOfFirstPage, engine.prompts.size)
    }

    @Test
    fun `an empty feed that fills itself shows no footer until its cells are there`() {
        val repository = FakeDesignRepository(templates = templates)
        val steps = HeldSteps(repository)
        val viewModel = show(steps)
        composeRule.waitForIdle()
        assertEquals(1, steps.pagesRead)
        assertNoFooter()

        steps.write.complete(Unit)
        waitUntil { viewModel.state.value.mix == MixState.ADDED }
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(1, steps.pagesRead)
        assertNoFooter()

        steps.newPages.complete(Unit)
        val firstDesign = repository.addedPages.single().first().title
        waitForText(firstDesign)
        composeRule.onNodeWithText(firstDesign).assertIsDisplayed()
    }

    @Test
    fun `a type that was read far down starts with its first designs when it is picked again`() {
        show(PagedFeed(longFeed, templates))
        grid().performScrollToIndex(150)
        cell("Design 151, card").assertIsDisplayed()

        composeRule.onNodeWithText("Buttons").performClick()
        cell("Lemon Press, button").assertIsDisplayed()
        composeRule.onNodeWithText("All").performClick()

        cell("Design 1, card").assertIsDisplayed()
    }

    @Test
    fun `the feed comes back at its place but at the top when a new day started while it was away`() = runTest {
        val feed = PagedFeed(longFeed, templates)
        show(feed)
        val placesBefore = scrollFarDown()
        leaveAndComeBack()
        assertEquals(placesBefore, placesOfCells())

        leaveAndComeBack { feed.startNewDay(emptyList()) }

        cell("Design 1, card").assertIsDisplayed()
    }

    @Test
    fun `the feed comes back at its place when its seen designs were written while it was away`() = runTest {
        val feed = PagedFeed(longFeed, templates)
        show(feed)
        val placesBefore = scrollFarDown()
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_SEEN)

        repeat(2) {
            feed.seenWrite = CompletableDeferred()
            leaveAndComeBack { feed.seenWrite.complete(Unit) }
            assertEquals(placesBefore, placesOfCells())
        }
    }

    @Test
    fun `the feed comes back at its place after its number was read late and after a new day`() = runTest {
        val feed = PagedFeed(longFeed, templates)
        feed.numberRead = CompletableDeferred()
        show(feed)
        composeRule.waitForIdle()
        feed.numberRead.complete(Unit)
        composeRule.waitForIdle()

        val placesOnFirstDay = scrollFarDown()
        leaveAndComeBack()
        assertEquals(placesOnFirstDay, placesOfCells())

        feed.startNewDay(emptyList())
        composeRule.waitForIdle()
        cell("Design 1, card").assertIsDisplayed()
        val placesOnNextDay = scrollFarDown()
        leaveAndComeBack()
        assertEquals(placesOnNextDay, placesOfCells())
    }

    @Test
    fun `no card shows under the buttons in any frame after a change of type`() {
        val viewModel = show(PagedFeed(longFeed, templates))
        cell("Design 1, card").assertIsDisplayed()
        composeRule.mainClock.autoAdvance = false

        composeRule.runOnIdle { viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON)) }
        val cellsInEachFrame = List(FRAMES_AFTER_A_TAP) {
            composeRule.mainClock.advanceTimeByFrame()
            val isButtonsPicked = composeRule.onAllNodes(
                hasText("Buttons") and isSelected(),
            ).fetchSemanticsNodes().any()
            val cards = composeRule.onAllNodes(hasContentDescription(", card", substring = true)).fetchSemanticsNodes()
            isButtonsPicked to cards.size
        }

        assertEquals(emptyList(), cellsInEachFrame.filter { (isButtonsPicked, cards) -> isButtonsPicked && cards > 0 })
        assertTrue(cellsInEachFrame.last().first)
        cell("Lemon Press, button").assertIsDisplayed()
    }

    @Test
    fun `a feed whose pages can't be read says so, and Retry reads them`() {
        val feed = PagedFeed(longFeed, templates)
        feed.isReadable = false
        show(feed)
        composeRule.onNodeWithText("Couldn't load your designs.").assertIsDisplayed()

        feed.isReadable = true
        composeRule.onNodeWithText("Retry").performClick()

        cell("Design 1, card").assertIsDisplayed()
    }

    @Test
    fun `a feed whose next page can't be read says so, and Retry shows its first designs`() {
        val feed = PagedFeed(longFeed, templates)
        show(feed)
        grid().performScrollToIndex(150)
        cell("Design 151, card").assertIsDisplayed()
        feed.isReadable = false
        grid().performScrollToIndex(172)
        composeRule.onNodeWithText("Couldn't load your designs.").assertIsDisplayed()

        feed.isReadable = true
        composeRule.onNodeWithText("Retry").performClick()

        cell("Design 1, card").assertIsDisplayed()
    }

    private fun scrollFarDown(): Map<String, Rect> {
        grid().performScrollToIndex(150)
        grid().performTouchInput { swipe(center, center.copy(y = center.y - 100), durationMillis = 1_000) }
        cell("Design 153, card").assertIsDisplayed()
        return placesOfCells()
    }

    private fun placesOfCells(): Map<String, Rect> =
        composeRule.onAllNodes(hasContentDescription(", card", substring = true)).fetchSemanticsNodes()
            .associate { it.config[SemanticsProperties.ContentDescription].first() to it.boundsInRoot }

    private suspend fun leaveAndComeBack(whileAway: suspend () -> Unit = {}) {
        isAway = true
        composeRule.waitForIdle()
        whileAway()
        isAway = false
        composeRule.waitForIdle()
    }

    private fun show(
        repository: DesignRepository,
        models: FakeModelRepository = FakeModelRepository(readyModels = emptyList()),
    ): FeedViewModel {
        val templateRepository = FakeTemplateRepository(templates)
        val tasteRepository = FakeTasteRepository()
        val tasteSettings = FakeTasteSettingsRepository()
        val readTastes = ReadTastes(tasteRepository, tasteSettings)
        val planFeedPage = PlanFeedPage(repository, templateRepository, readTastes)
        val addQuickMix = AddQuickMix(repository, planFeedPage)
        val startFeedAgain =
            StartFeedAgain(repository, planFeedPage, tasteSettings, OneTasteChangeAtATime())
        val rateDesign = RateDesign(repository, FakeCollectionRepository(), templateRepository, tasteRepository)
        val session = ModelSession(engine, models)
        val fillFeedPage =
            FillFeedPage(
                planFeedPage,
                templateRepository,
                repository,
                GenerateRecipe(session),
                FakePhoneCondition(),
                models,
                ArrangeDesign(session, templateRepository),
            )
        val viewModel = FeedViewModel(
            repository,
            templateRepository,
            tasteSettings,
            models,
            addQuickMix,
            LoadMore(fillFeedPage, repository),
            startFeedAgain,
            rateDesign,
        )
        composeRule.setContent {
            val savedStates = rememberSaveableStateHolder()
            if (!isAway) savedStates.SaveableStateProvider("feed") { Feed(viewModel) }
        }
        return viewModel
    }

    @Composable
    private fun Feed(viewModel: FeedViewModel) = MotifTheme {
        FeedScreen(
            viewModel = viewModel,
            openDesign = null,
            designToShow = null,
            isOnTop = true,
            onShowDetail = { _, _ -> },
            onNavigate = {},
            onModelBenchmarkClick = null,
        )
    }

    private fun grid() = composeRule.onNode(
        hasScrollToIndexAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange),
    )

    private fun cell(description: String) = composeRule.onNodeWithContentDescription(description)

    private fun assertNoFooter() = assertEquals(emptyList(), listOf("Quick mix", "Retry").filter(::isShown))

    private fun waitForText(text: String) = waitUntil { isShown(text) }

    private fun waitUntil(condition: () -> Boolean) = composeRule.waitUntil(MIX_TIMEOUT_MILLIS) {
        composeRule.waitForIdle()
        condition()
    }

    private fun isShown(text: String): Boolean =
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
}

private class HeldSteps(private val repository: DesignRepository) : DesignRepository by repository {
    val write = CompletableDeferred<Unit>()
    val newPages = CompletableDeferred<Unit>()
    var pagesRead = 0
        private set

    override suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult {
        write.await()
        return repository.addToFeed(recipes, source)
    }

    override fun feed(type: ComponentType?): Flow<PagingData<Design>> = repository.feed(type).onEach {
        if (pagesRead > 0) newPages.await()
        pagesRead++
    }
}

private class PagedFeed(
    private val designs: List<Design>,
    private val templates: List<TemplateManifest>,
    private val repository: DesignRepository = FakeDesignRepository(designs, templates),
) : DesignRepository by repository {
    var isReadable = true
    var numberRead = CompletableDeferred(Unit)
    var seenWrite = CompletableDeferred(Unit)
    private val openPages = mutableListOf<PagingSource<Int, Design>>()
    private val paging = PagingConfig(
        pageSize = 20,
        prefetchDistance = 10,
        enablePlaceholders = true,
        initialLoadSize = 40,
        maxSize = 120,
        jumpThreshold = 60,
    )

    override fun feed(type: ComponentType?): Flow<PagingData<Design>> {
        val sources = designs.filter { type == null || typeOf(it) == type }.asPagingSourceFactory()
        return Pager(paging) { SuspendingPages(sources()) { isReadable }.also(openPages::add) }.flow
    }

    override fun observeFeedNumber(): Flow<Long?> = repository.observeFeedNumber().onStart { numberRead.await() }

    override suspend fun markSeen(ids: Set<DesignId>) {
        seenWrite.await()
        openPages.toList().forEach { it.invalidate() }
    }

    private fun typeOf(design: Design): ComponentType = templates.first { it.id == design.recipe.template }.type
}

private class SuspendingPages(private val pages: PagingSource<Int, Design>, private val isReadable: () -> Boolean) :
    PagingSource<Int, Design>() {
    override val jumpingSupported: Boolean get() = pages.jumpingSupported

    override fun getRefreshKey(state: PagingState<Int, Design>): Int? = pages.getRefreshKey(state)

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Design> {
        yield()
        return if (isReadable()) pages.load(params) else LoadResult.Error(IllegalStateException())
    }
}
