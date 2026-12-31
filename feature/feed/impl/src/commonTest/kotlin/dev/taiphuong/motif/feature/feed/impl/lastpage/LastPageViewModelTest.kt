package dev.taiphuong.motif.feature.feed.impl.lastpage

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.feature.feed.impl.MixState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private const val REPLY_MILLIS = 1_000L
private const val MILLIS_OF_SOME_REPLIES = 5_500L

@OptIn(ExperimentalCoroutinesApi::class)
class LastPageViewModelTest {
    private val templates = FakeTemplateRepository(listOf(musicCard03, ctaButton01))
    private val designs = FakeDesignRepository(
        listOf(sampleDesign(1, "Tidal Glass").let { it.copy(recipe = it.recipe.copy(template = ctaButton01.id)) }),
        templates = listOf(musicCard03, ctaButton01),
    )
    private val engine = FakeModelEngine(
        replyMillis = REPLY_MILLIS,
        defaultReply = EngineReply.Text("no recipe", stats = null),
    )

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `near the end one page of the type of the list starts and after it the next one`() = runTest {
        val viewModel = viewModel()

        repeat(2) { viewModel.onIntent(LastPageIntent.NearEnd(lastDesign())) }
        runCurrent()
        assertEquals(LoadMoreState.Working(0), viewModel.state.value.loadMore)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))
        runCurrent()
        assertEquals(List(20) { listOf(ctaButton01.id) }, templatesOfAddedPages())

        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        runCurrent()
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))
        assertEquals(40, designs.addedPages.size)
    }

    @Test
    fun `the state follows whether the picked model can arrange`() = runTest {
        val readyModels = listOf(smallModel, arrangingModel)
        val models = FakeModelRepository(readyModels, allModels = readyModels)
        val viewModel = viewModel(models)
        assertFalse(viewModel.state.value.canArrange)

        models.pick(arrangingModel.id)
        runCurrent()

        assertTrue(viewModel.state.value.canArrange)
    }

    @Test
    fun `after Cancel only a tap starts a page`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        advanceTimeBy(MILLIS_OF_SOME_REPLIES)

        viewModel.onIntent(LastPageIntent.CancelLoadMore)
        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        runCurrent()
        assertEquals(LoadMoreState.Paused, viewModel.state.value.loadMore)
        assertFalse(viewModel.state.value.isMoreOnTheWay)

        viewModel.onIntent(LastPageIntent.LoadMore)
        runCurrent()
        assertEquals(LoadMoreState.Working(0), viewModel.state.value.loadMore)
        assertTrue(viewModel.state.value.isMoreOnTheWay)
    }

    @Test
    fun `after a problem of the model only a tap starts a page`() = runTest {
        engine.defaultReply = EngineReply.Failed(FailureReason.OUT_OF_MEMORY, detail = "")
        val viewModel = viewModel()
        val failure = LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY)
        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        viewModel.awaitLoadMore(failure)

        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        runCurrent()
        assertEquals(failure, viewModel.state.value.loadMore)
        assertFalse(viewModel.state.value.isMoreOnTheWay)

        engine.defaultReply = EngineReply.Text("no recipe", stats = null)
        viewModel.onIntent(LastPageIntent.LoadMore)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))
        assertEquals(20, designs.addedPages.size)
    }

    @Test
    fun `without a model no page starts and Quick mix adds 20 designs of the type`() = runTest {
        val viewModel = viewModel(FakeModelRepository(readyModels = emptyList()))

        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        runCurrent()
        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
        assertFalse(viewModel.state.value.isMoreOnTheWay)

        viewModel.onIntent(LastPageIntent.QuickMix)
        viewModel.awaitMix(MixState.ADDED)
        assertEquals(listOf(List(20) { ctaButton01.id }), templatesOfAddedPages())
        assertEquals(emptyList(), engine.prompts)
    }

    @Test
    fun `no page starts while a quick mix works and a second tap mixes nothing`() = runTest {
        designs.writeMillis = 100
        val viewModel = viewModel()

        repeat(2) { viewModel.onIntent(LastPageIntent.QuickMix) }
        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
        viewModel.awaitMix(MixState.ADDED)

        assertEquals(listOf(20), designs.addedPages.map { it.size })
    }

    @Test
    fun `after a quick mix that failed only a tap starts a page`() = runTest {
        designs.failsWrites = true
        val viewModel = viewModel()

        viewModel.onIntent(LastPageIntent.QuickMix)
        viewModel.awaitMix(MixState.FAILED)
        viewModel.onIntent(LastPageIntent.NearEnd(lastDesign()))
        runCurrent()
        assertEquals(MixState.FAILED, viewModel.state.value.mix)
        assertEquals(LoadMoreState.Paused, viewModel.state.value.loadMore)

        designs.failsWrites = false
        viewModel.onIntent(LastPageIntent.LoadMore)
        assertEquals(MixState.READY, viewModel.state.value.mix)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))
    }

    private suspend fun lastDesign() = designs.observeFeedIds(ComponentType.BUTTON).first().last()

    private fun templatesOfAddedPages(): List<List<String>> =
        designs.addedPages.map { page -> page.map { it.template } }

    private suspend fun LastPageViewModel.awaitMix(mix: MixState) = state.first { it.mix == mix }

    private suspend fun LastPageViewModel.awaitLoadMore(loadMore: LoadMoreState) =
        state.first { it.loadMore == loadMore }

    private fun TestScope.viewModel(models: FakeModelRepository = FakeModelRepository()): LastPageViewModel {
        val planFeedPage =
            PlanFeedPage(designs, templates, ReadTastes(FakeTasteRepository(), FakeTasteSettingsRepository()))
        val session = ModelSession(engine, models, backgroundScope)
        val fillFeedPage = FillFeedPage(
            planFeedPage,
            templates,
            designs,
            GenerateRecipe(session),
            FakePhoneCondition(),
            models,
            ArrangeDesign(session, templates),
        )
        return LastPageViewModel(
            loadMore = LoadMore(fillFeedPage, designs, backgroundScope),
            addQuickMix = AddQuickMix(designs, planFeedPage),
            modelRepository = models,
            list = DesignList.Feed(ComponentType.BUTTON),
        ).also { runCurrent() }
    }
}
