package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignStorage
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import dev.taiphuong.motif.domain.taste.usecase.StartNewDay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

private val today = LocalDate(2026, 12, 31)
private val farApartLevels = listOf("00", "80", "FF")

@OptIn(ExperimentalCoroutinesApi::class)
class MakeNightlyDesignsTest {
    private val clock = TestCoroutineScheduler()
    private val night = CoroutineScope(StandardTestDispatcher(clock) + SupervisorJob())
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val templateRepository = FakeTemplateRepository(templates, presets = variedPresets)
    private val designStorage = FakeDesignStorage()
    private val designs = FakeDesignRepository(templates = templates)
    private val tasteSettings = FakeTasteSettingsRepository(OnboardingStep.DONE)
    private val models = FakeModelRepository()
    private val engine = FakeModelEngine()
    private val planFeedPage =
        PlanFeedPage(designs, templateRepository, ReadTastes(FakeTasteRepository(), tasteSettings))
    private val oneAtATime = OneTasteChangeAtATime()
    private val startNewDay = StartNewDay(designs, planFeedPage, tasteSettings, oneAtATime, today = { today })
    private val toldNumbers = mutableListOf<Int>()

    @Test
    fun `a night fills up to 20 unseen night designs and tells how many wait`() = runTest {
        val madeByUnseen = mapOf(0 to 20, 13 to 7, 20 to 0)
        madeByUnseen.forEach { (unseen, made) ->
            designs.setDesigns(emptyList())
            designs.addToFeed(nightDesigns(unseen), DesignSource.DAILY)
            designs.addedPages.clear()
            toldNumbers.clear()
            engine.events.clear()

            passNight()

            assertEquals(made, designs.addedPages.size)
            assertEquals(20, designs.unseenNightlyDesigns())
            assertEquals(if (made == 0) emptyList() else listOf(20), toldNumbers)
            assertEquals(if (made == 0) null else "close", engine.events.lastOrNull())
        }
    }

    @Test
    fun `five nights without an opening leave 20 designs`() = runTest {
        repeat(5) { passNight() }

        assertEquals(20, designs.unseenNightlyDesigns())
        assertEquals(listOf(20), toldNumbers)
    }

    @Test
    fun `a night that is stopped after 3 designs keeps and tells them and closes the model`() = runTest {
        tasteSettings.setFeedDay(today)
        engine.replyMillis = 10_000
        queueGoodReplies(count = 4)
        val job = startNight()
        job.passUntil { engine.prompts.isNotEmpty() }
        clock.advanceTimeBy(35_000.milliseconds)

        job.cancel()
        job.passUntil { job.isCompleted }

        assertEnded(designsMade = 3)
    }

    @Test
    fun `a night that still writes after 9 minutes keeps and tells its designs and closes the model`() = runTest {
        tasteSettings.setFeedDay(today)
        engine.replyMillis = 50_000
        queueGoodReplies(count = 11)
        val job = startNight()
        job.passUntil { engine.prompts.isNotEmpty() }

        clock.advanceTimeBy(9.minutes)
        job.passUntil { job.isCompleted }

        assertFalse(job.isCancelled)
        assertEnded(designsMade = 10)
    }

    @Test
    fun `a night that is stopped while it stores its first design keeps and tells it`() = runTest {
        tasteSettings.setFeedDay(today)
        designs.writeMillis = 1_000
        val job = startNight()
        job.passUntil { engine.prompts.isNotEmpty() }

        job.cancel()
        clock.advanceTimeBy(1_001.milliseconds)
        job.passUntil { job.isCompleted }

        assertEnded(designsMade = 1)
    }

    @Test
    fun `a model that fails at the first design ends the night without a word`() = runTest {
        tasteSettings.setFeedDay(today)
        engine.defaultReply = EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory")

        passNight()

        assertEquals(listOf("load", "reply", "close"), engine.events)
        assertEquals(emptyList(), toldNumbers)
        assertEquals(today, tasteSettings.feedDay())
    }

    @Test
    fun `nothing is written or told without the database or a count or a model or before the end of onboarding`() =
        runTest {
            val obstacles = listOf<suspend (isThere: Boolean) -> Unit>(
                { designStorage.state = if (it) DesignStorageState.Unreadable else DesignStorageState.Ready },
                { designs.failsReads = it },
                { models.readyModels = if (it) emptyList() else FakeModelRepository().readyModels },
                { tasteSettings.setStep(if (it) OnboardingStep.TONES else OnboardingStep.DONE) },
            )
            obstacles.forEachIndexed { index, setObstacle ->
                val needsCount = index == 1
                tasteSettings.setWantsFreshFeed(!needsCount)
                setObstacle(true)

                passNight()

                setObstacle(false)
                assertEquals(emptyList(), designs.addedPages + designs.freshPages)
                assertEquals(emptyList(), toldNumbers)
                assertEquals(emptyList(), engine.events)
            }
        }

    @Test
    fun `changed tastes start Feed again before the night and the next opening keeps its designs`() = runTest {
        designs.addToFeed(nightDesigns(count = 20), DesignSource.DAILY)
        tasteSettings.setWantsFreshFeed(true)

        passNight()

        assertEquals(1, designs.freshPages.size)
        assertFalse(tasteSettings.wantsFreshFeed())
        assertEquals(listOf(20), toldNumbers)

        assertEquals(FeedWriteResult.Written, startNewDay())
        assertEquals(20, designs.unseenNightlyDesigns())
        val first = designs.observeFirstOfFeed(type = null).first()
        assertEquals(designs.addedPages[1].single(), first?.let { designs.design(it) }?.recipe)
    }

    @Test
    fun `changed tastes that can't start Feed again end the night before the model is asked`() = runTest {
        tasteSettings.setWantsFreshFeed(true)
        designs.failsWrites = true

        passNight()

        assertEquals(emptyList(), engine.events)
        assertEquals(emptyList(), toldNumbers)
    }

    private fun nightDesigns(count: Int): List<Recipe> =
        List(count) { sampleDesign(it + 1L, title = "Earlier night $it").recipe }

    private fun queueGoodReplies(count: Int) = repeat(count) { index ->
        val texts = templates.flatMap { it.slots.keys }.distinct().joinToString { "\"$it\":\"Text $index\"" }
        val color = "#" + farApartLevels[index % 3] + farApartLevels[index / 3 % 3] + farApartLevels[index / 9 % 3]
        val shapes = listOf("bg", "surface", "primary", "accent").joinToString { "\"$it\":\"$color\"" }
        val reply = """{"name":"Design $index",$texts,$shapes,"text":"#FFFFFF","tags":["calm"]}"""
        engine.queueReplies(EngineReply.Text(reply, stats = null))
    }

    private suspend fun assertEnded(designsMade: Int) {
        assertEquals(designsMade, designs.addedPages.size)
        assertEquals(listOf(designsMade), toldNumbers)
        assertEquals("close", engine.events.last())
        assertNull(tasteSettings.feedDay())
    }

    private suspend fun passNight() {
        val job = startNight()
        job.passUntil { job.isCompleted }
    }

    private fun startNight(): Job {
        val session = ModelSession(engine, models, night)
        val makeNightlyDesigns = MakeNightlyDesigns(
            designStorage,
            designs,
            tasteSettings,
            models,
            StartFeedAgain(designs, planFeedPage, tasteSettings, oneAtATime, today = { today }),
            FillFeedPage(
                planFeedPage,
                templateRepository,
                designs,
                GenerateRecipe(session),
                FakePhoneCondition(),
                models,
                ArrangeDesign(session, templateRepository),
            ),
            session,
        )
        return night.launch { makeNightlyDesigns { toldNumbers += it } }
    }

    private suspend fun Job.passUntil(isReached: () -> Boolean) {
        while (!isReached()) {
            check(!isCompleted) { "The night ended too early" }
            clock.runCurrent()
            withContext(Dispatchers.Default) { delay(1.milliseconds) }
        }
    }
}
