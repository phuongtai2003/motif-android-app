package dev.taiphuong.motif.domain.generation.loadmore

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
    private val designs = FakeDesignRepository(templates = templates)
    private val engine = FakeModelEngine(replyMillis = REPLY_MILLIS)
    private val phoneCondition = FakePhoneCondition()
    private val pageDone = LoadMoreState.Done(mixedBecause = null)

    @Test
    fun `near the end twice gives one page of that type and near again after it gives the next one`() = runTest {
        val loadMore = loadMore()

        repeat(2) { loadMore.startByItself(ComponentType.BUTTON, lastDesign()) }
        runCurrent()
        assertEquals(LoadMoreState.Working(0), loadMore.state.value)
        loadMore.awaitPage()

        assertEquals(List(20) { listOf(ctaButton01.id) }, designs.addedPages.map { page -> page.map { it.template } })

        loadMore.startByItself(ComponentType.BUTTON, lastDesign())
        loadMore.awaitPage()
        assertEquals(40, designs.addedPages.size)
    }

    @Test
    fun `many starts at once from different threads give one page`() = runTest {
        val loadMore = loadMore()

        withContext(Dispatchers.Default) { repeat(100) { launch { loadMore.start(type = null, lastDesign()) } } }
        loadMore.awaitPage()

        assertEquals(20, designs.addedPages.size)
    }

    @Test
    fun `after Cancel nothing starts until a page of a tap went well`() = runTest {
        val loadMore = loadMore()
        loadMore.startByItself(type = null, lastDesign())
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
            loadMore.startByItself(type = null, lastDesign())
            loadMore.state.first { it is LoadMoreState.Failed }

            assertNothingStartsByItself(loadMore, LoadMoreState.Failed(reason))
            assertATapBringsTheNextPagesBack(loadMore)
        }
    }

    @Test
    fun `after a full storage nothing starts until a page of a tap went well`() = runTest {
        val loadMore = loadMore()
        designs.failsWrites = true
        loadMore.startByItself(type = null, lastDesign())
        loadMore.state.first { it == LoadMoreState.NotStored }
        designs.failsWrites = false

        assertNothingStartsByItself(loadMore, LoadMoreState.NotStored)
        assertATapBringsTheNextPagesBack(loadMore)
    }

    @Test
    fun `after battery saver nothing starts until a page of a tap went well`() = runTest {
        val loadMore = loadMore()

        phoneCondition.reason = RestReason.BATTERY_SAVER
        loadMore.startByItself(type = null, lastDesign())
        loadMore.state.first { it == LoadMoreState.Done(RestReason.BATTERY_SAVER) }
        phoneCondition.reason = null

        assertNothingStartsByItself(loadMore, LoadMoreState.Done(RestReason.BATTERY_SAVER))
        assertATapBringsTheNextPagesBack(loadMore)
    }

    @Test
    fun `a stop ends the model and keeps the designs and is ready for the next type`() = runTest {
        val loadMore = loadMore()
        loadMore.startByItself(ComponentType.CARD, lastDesign())
        loadMore.state.first { it == LoadMoreState.Working(3) }

        loadMore.stop()
        loadMore.startByItself(ComponentType.BUTTON, lastDesign())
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
        loadMore.start(ComponentType.CARD, lastDesign())
        loadMore.state.first { it == LoadMoreState.Working(1) }
        runCurrent()

        loadMore.stop()
        engine.replyMillis = LONGER_THAN_A_PAGE_MILLIS
        loadMore.start(ComponentType.BUTTON, lastDesign())
        advanceTimeBy(REPLY_MILLIS + 1)

        assertEquals(2, designs.addedPages.size)
        assertEquals(LoadMoreState.Working(0), loadMore.state.value)
    }

    @Test
    fun `a stop keeps the reason of a failure`() = runTest {
        val loadMore = loadMore()
        engine.queueReplies(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))
        loadMore.startByItself(type = null, lastDesign())
        val failure = loadMore.state.first { it is LoadMoreState.Failed }

        loadMore.stop()

        assertNothingStartsByItself(loadMore, failure)
    }

    @Test
    fun `after a page the same last design starts nothing and another one starts the next page`() = runTest {
        val loadMore = loadMore()
        loadMore.startByItself(ComponentType.BUTTON, DesignId(1))
        loadMore.awaitPage()

        loadMore.startByItself(ComponentType.BUTTON, DesignId(1))
        advanceTimeBy(LONGER_THAN_A_PAGE_MILLIS)
        assertEquals(20, designs.addedPages.size)

        loadMore.startByItself(ComponentType.BUTTON, DesignId(2))
        loadMore.awaitPage()
        assertEquals(40, designs.addedPages.size)
    }

    @Test
    fun `after a page of a tap its last design starts nothing until a stop`() = runTest {
        val loadMore = loadMore()
        loadMore.start(ComponentType.BUTTON, DesignId(1))
        loadMore.awaitPage()

        loadMore.startByItself(ComponentType.BUTTON, DesignId(1))
        advanceTimeBy(LONGER_THAN_A_PAGE_MILLIS)
        assertEquals(20, designs.addedPages.size)

        loadMore.stop()
        loadMore.startByItself(ComponentType.CARD, DesignId(1))
        loadMore.awaitPage()
        assertEquals(40, designs.addedPages.size)
    }

    private fun lastDesign() = DesignId(designs.addedPages.size + 1L)

    private suspend fun LoadMore.awaitPage() {
        state.first { it is LoadMoreState.Working }
        state.first { it == pageDone }
    }

    private fun TestScope.assertNothingStartsByItself(loadMore: LoadMore, state: LoadMoreState) {
        runCurrent()
        val designsBefore = designs.addedPages.size
        loadMore.startByItself(type = null, lastDesign())
        advanceTimeBy(LONGER_THAN_A_PAGE_MILLIS)

        assertEquals(state, loadMore.state.value)
        assertEquals(designsBefore, designs.addedPages.size)
    }

    private suspend fun assertATapBringsTheNextPagesBack(loadMore: LoadMore) {
        val designsBefore = designs.addedPages.size
        loadMore.start(type = null, lastDesign())
        loadMore.awaitPage()

        loadMore.startByItself(type = null, lastDesign())
        loadMore.awaitPage()
        assertEquals(designsBefore + 40, designs.addedPages.size)
    }

    private fun TestScope.loadMore(): LoadMore {
        val templateRepository = FakeTemplateRepository(templates)
        val readTastes = ReadTastes(FakeTasteRepository(), FakeTasteSettingsRepository())
        val generateRecipe = GenerateRecipe(ModelSession(engine, FakeModelRepository(), backgroundScope))
        val planFeedPage = PlanFeedPage(designs, templateRepository, readTastes)
        val fillFeedPage = FillFeedPage(planFeedPage, templateRepository, designs, generateRecipe, phoneCondition)
        return LoadMore(fillFeedPage, backgroundScope)
    }
}
