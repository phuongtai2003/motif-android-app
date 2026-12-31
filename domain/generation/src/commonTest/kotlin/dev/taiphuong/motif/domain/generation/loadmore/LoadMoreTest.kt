package dev.taiphuong.motif.domain.generation.loadmore

import dev.taiphuong.motif.core.model.ComponentType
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
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext

private const val REPLY_MILLIS = 1_000L
private const val LONGER_THAN_A_PAGE_MILLIS = 100_000L

@OptIn(ExperimentalCoroutinesApi::class)
class LoadMoreTest {
    private val templates = listOf(musicCard03, ctaButton01)
    private val designs = FakeDesignRepository(
        listOf(sampleDesign(1, "Tidal Glass"), sampleDesign(2, "Lemon Press").withTemplate(ctaButton01.id)),
        templates,
    )
    private val engine = FakeModelEngine(replyMillis = REPLY_MILLIS)
    private val phoneCondition = FakePhoneCondition()
    private val pageDone = LoadMoreState.Done(mixedBecause = null)

    @Test
    fun `near the end twice gives one page of that type and near again after it gives the next one`() = runTest {
        val loadMore = loadMore()

        repeat(2) { loadMore.startByItself(ComponentType.BUTTON, lastDesign(ComponentType.BUTTON)) }
        runCurrent()
        assertEquals(LoadMoreState.Working(0), loadMore.state.value)
        loadMore.awaitPage()

        assertEquals(List(20) { listOf(ctaButton01.id) }, designs.addedPages.map { page -> page.map { it.template } })

        loadMore.startByItself(ComponentType.BUTTON, lastDesign(ComponentType.BUTTON))
        loadMore.awaitPage()
        assertEquals(40, designs.addedPages.size)
    }

    @Test
    fun `many starts at once from different threads give one page`() = runTest {
        val loadMore = loadMore()

        withContext(Dispatchers.Default) { repeat(100) { launch { loadMore.start(type = null) } } }
        loadMore.awaitPage()

        assertEquals(20, designs.addedPages.size)
    }

    @Test
    fun `after Cancel nothing starts until a page of a tap went well`() = runTest {
        val loadMore = loadMore()
        loadMore.startByItself(type = null, lastDesign(type = null))
        loadMore.state.first { it == LoadMoreState.Working(3) }

        loadMore.pause()
        assertNothingStartsByItself(loadMore, LoadMoreState.Paused)

        assertATapBringsTheNextPagesBack(loadMore)
    }

    @Test
    fun `Cancel right before the page starts keeps it away`() = runTest {
        val loadMore = loadMore()

        loadMore.pause()

        assertNothingStartsByItself(loadMore, LoadMoreState.Paused)
    }

    @Test
    fun `after a failure of the model nothing starts until a page of a tap went well`() = runTest {
        val loadMore = loadMore()

        FailureReason.entries.filter { it != FailureReason.INVALID_OUTPUT }.forEach { reason ->
            engine.queueReplies(EngineReply.Failed(reason, "no reply"))
            loadMore.startByItself(type = null, lastDesign(type = null))
            loadMore.state.first { it is LoadMoreState.Failed }

            assertNothingStartsByItself(loadMore, LoadMoreState.Failed(reason))
            assertATapBringsTheNextPagesBack(loadMore)
        }
    }

    @Test
    fun `after a full storage nothing starts until a page of a tap went well`() = runTest {
        val loadMore = loadMore()
        designs.failsWrites = true
        loadMore.startByItself(type = null, lastDesign(type = null))
        loadMore.state.first { it == LoadMoreState.NotStored }
        designs.failsWrites = false

        assertNothingStartsByItself(loadMore, LoadMoreState.NotStored)
        assertATapBringsTheNextPagesBack(loadMore)
    }

    @Test
    fun `after battery saver nothing starts until a page of a tap went well`() = runTest {
        val loadMore = loadMore()

        phoneCondition.reason = RestReason.BATTERY_SAVER
        loadMore.startByItself(type = null, lastDesign(type = null))
        loadMore.state.first { it == LoadMoreState.Done(RestReason.BATTERY_SAVER) }
        phoneCondition.reason = null

        assertNothingStartsByItself(loadMore, LoadMoreState.Done(RestReason.BATTERY_SAVER))
        assertATapBringsTheNextPagesBack(loadMore)
    }

    @Test
    fun `a stop ends the model and keeps the designs and is ready for the next type`() = runTest {
        val loadMore = loadMore()
        loadMore.startByItself(ComponentType.CARD, lastDesign(ComponentType.CARD))
        loadMore.state.first { it == LoadMoreState.Working(3) }

        loadMore.stop()
        loadMore.startByItself(ComponentType.BUTTON, lastDesign(ComponentType.BUTTON))
        loadMore.state.first { it == LoadMoreState.Working(2) }
        loadMore.stop()
        advanceTimeBy(LONGER_THAN_A_PAGE_MILLIS)

        assertEquals(LoadMoreState.Ready, loadMore.state.value)
        val templateOfEachDesign = designs.addedPages.map { it.single().template }
        assertEquals(List(3) { musicCard03.id } + List(2) { ctaButton01.id }, templateOfEachDesign)
    }

    @Test
    fun `a design that is still being written after a stop does not count for the next page`() = runTest {
        val loadMore = loadMore()
        engine.replyMillis = 0
        designs.writeMillis = REPLY_MILLIS
        loadMore.start(ComponentType.CARD)
        loadMore.state.first { it == LoadMoreState.Working(1) }
        runCurrent()

        loadMore.stop()
        engine.replyMillis = LONGER_THAN_A_PAGE_MILLIS
        loadMore.start(ComponentType.BUTTON)
        advanceTimeBy(REPLY_MILLIS + 1)

        assertEquals(2, designs.addedPages.size)
        assertEquals(LoadMoreState.Working(0), loadMore.state.value)
    }

    @Test
    fun `a stop keeps the reason of a failure`() = runTest {
        val loadMore = loadMore()
        engine.queueReplies(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))
        loadMore.startByItself(type = null, lastDesign(type = null))
        val failure = loadMore.state.first { it is LoadMoreState.Failed }

        loadMore.stop()

        assertNothingStartsByItself(loadMore, failure)
    }

    @Test
    fun `a list that ends earlier than the stored Feed starts nothing and one that ends where it ends starts a page`() =
        runTest {
            val loadMore = loadMore()
            loadMore.startByItself(ComponentType.BUTTON, lastDesign(ComponentType.BUTTON))
            loadMore.awaitPage()

            val storedIds = designs.observeFeedIds(ComponentType.BUTTON).first()
            storedIds.dropLast(1).forEach { loadMore.startByItself(ComponentType.BUTTON, it) }
            runCurrent()
            assertEquals(pageDone, loadMore.state.value)

            loadMore.startByItself(ComponentType.BUTTON, storedIds.last())
            loadMore.awaitPage()
            assertEquals(40, designs.addedPages.size)
        }

    @Test
    fun `a page that ran while the end of the Feed was read is the only one for that end`() = runTest {
        val endIsRead = CompletableDeferred<Unit>()
        val heldReads = object : DesignRepository by designs {
            override fun observeFeedIds(type: ComponentType?) =
                designs.observeFeedIds(type).onEach { endIsRead.await() }
        }
        val loadMore = loadMore(heldReads)
        val lastDesign = lastDesign(ComponentType.BUTTON)

        launch { loadMore.startByItself(ComponentType.BUTTON, lastDesign) }
        runCurrent()
        loadMore.start(ComponentType.BUTTON)
        loadMore.awaitPage()
        endIsRead.complete(Unit)
        runCurrent()

        assertEquals(pageDone, loadMore.state.value)
    }

    private fun Design.withTemplate(id: String) = copy(recipe = recipe.copy(template = id))

    private suspend fun lastDesign(type: ComponentType?) = designs.observeFeedIds(type).first().last()

    private suspend fun LoadMore.awaitPage() {
        state.first { it is LoadMoreState.Working }
        state.first { it == pageDone }
    }

    private suspend fun TestScope.assertNothingStartsByItself(loadMore: LoadMore, state: LoadMoreState) {
        runCurrent()
        val designsBefore = designs.addedPages.size
        loadMore.startByItself(type = null, lastDesign(type = null))
        advanceTimeBy(LONGER_THAN_A_PAGE_MILLIS)

        assertEquals(state, loadMore.state.value)
        assertEquals(designsBefore, designs.addedPages.size)
    }

    private suspend fun assertATapBringsTheNextPagesBack(loadMore: LoadMore) {
        val designsBefore = designs.addedPages.size
        loadMore.start(type = null)
        loadMore.awaitPage()

        loadMore.startByItself(type = null, lastDesign(type = null))
        loadMore.awaitPage()
        assertEquals(designsBefore + 40, designs.addedPages.size)
    }

    private fun TestScope.loadMore(repository: DesignRepository = designs): LoadMore {
        val templateRepository = FakeTemplateRepository(templates)
        val readTastes = ReadTastes(FakeTasteRepository(), FakeTasteSettingsRepository())
        val models = FakeModelRepository()
        val session = ModelSession(engine, models, backgroundScope)
        val planFeedPage = PlanFeedPage(designs, templateRepository, readTastes)
        val fillFeedPage = FillFeedPage(
            planFeedPage,
            templateRepository,
            designs,
            GenerateRecipe(session),
            phoneCondition,
            models,
            ArrangeDesign(session, templateRepository),
        )
        return LoadMore(fillFeedPage, repository, backgroundScope)
    }
}
