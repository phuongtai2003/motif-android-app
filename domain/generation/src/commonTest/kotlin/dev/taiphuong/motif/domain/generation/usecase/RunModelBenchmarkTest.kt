package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeBenchmarkRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.SHORT_RECIPE_JSON
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.model.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.model.BenchmarkRow
import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.repository.SaveResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class RunModelBenchmarkTest {
    private val engine = FakeModelEngine()
    private val repository = FakeBenchmarkRepository()

    private fun TestScope.runBenchmark(
        templates: FakeTemplateRepository = FakeTemplateRepository(),
        models: FakeModelRepository = FakeModelRepository(),
    ): RunModelBenchmark {
        val session = ModelSession(engine, models, backgroundScope)
        return RunModelBenchmark(
            session,
            GenerateRecipe(session),
            GenerateRecipeBatch(session),
            repository,
            templates,
            testScheduler.timeSource,
        )
    }

    private fun List<BenchmarkProgress>.rows(): List<BenchmarkRow> =
        filterIsInstance<BenchmarkProgress.RowFinished>().map { it.row }

    private fun List<BenchmarkProgress>.modelLoaded(): BenchmarkProgress.ModelLoaded =
        filterIsInstance<BenchmarkProgress.ModelLoaded>().single()

    @Test
    fun `loading emits LoadingModel and then ModelLoaded with the load time and the backend`() = runTest {
        engine.loadMillis = 3_000
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = "no OpenCL")

        val progress = runBenchmark()(EngineSettings()).toList()

        assertEquals(BenchmarkProgress.LoadingModel, progress[0])
        assertEquals(
            BenchmarkProgress.ModelLoaded(3_000, Backend.CPU, "no OpenCL", wasAlreadyLoaded = false),
            progress[1],
        )
    }

    @Test
    fun `10 first prompts for music_card_03 are sent one at a time and each row before the next prompt`() = runTest {
        engine.replyMillis = 100

        runBenchmark()(EngineSettings()).collect { if (it is BenchmarkProgress.RowFinished) engine.events += "row" }

        assertEquals(10, engine.prompts.size)
        assertTrue(engine.prompts.all { "Goal: a music player card" in it })
        assertEquals(1, engine.mostRepliesAtOnce)
        assertEquals(listOf("load") + List(10) { listOf("reply", "row") }.flatten(), engine.events)
        assertEquals<List<Int?>>((1..10).toList(), engine.seeds)
    }

    @Test
    fun `the titles of valid recipes so far are passed on as titles to avoid`() = runTest {
        runBenchmark()(EngineSettings()).toList()

        assertTrue("Do not reuse" !in engine.prompts[0])
        assertTrue("Do not reuse these names: \"Tidal Glass\"" in engine.prompts[1])
    }

    @Test
    fun `a row's time covers the retry`() = runTest {
        engine.replyMillis = 2_000
        engine.queueReplies(EngineReply.Text("not json", null), EngineReply.Text(SHORT_RECIPE_JSON, null))

        val row = runBenchmark()(EngineSettings()).toList().rows().first()

        assertEquals(4_000, row.millis)
        assertTrue(row.valid)
        assertTrue(row.usedRetry)
    }

    @Test
    fun `an engine failure during a request makes that row invalid and the run goes on`() = runTest {
        engine.queueReplies(EngineReply.Failed(FailureReason.UNKNOWN, "decode failed"))

        val rows = runBenchmark()(EngineSettings()).toList().rows()

        assertEquals(10, rows.size)
        assertEquals("decode failed", rows[0].error)
        assertEquals(9, rows.count { it.valid })
    }

    @Test
    fun `after the 10th row the report is saved once and Finished carries the path`() = runTest {
        val progress = runBenchmark()(EngineSettings()).toList()

        val finished = assertIs<BenchmarkProgress.Finished>(progress.last())
        assertEquals(1, repository.savedReports.size)
        assertEquals(repository.savedReports.single(), finished.report)
        assertEquals(10, finished.report.rows.size)
        assertEquals(10, finished.report.summary.validCount)
        assertEquals(repository.result, finished.save)
    }

    @Test
    fun `a failed save is reported in Finished`() = runTest {
        repository.result = SaveResult.Failed("disk full")

        val finished = assertIs<BenchmarkProgress.Finished>(runBenchmark()(EngineSettings()).toList().last())

        assertEquals(SaveResult.Failed("disk full"), finished.save)
    }

    @Test
    fun `a run cancelled after 3 rows saves nothing and leaves the engine loaded for 60 seconds`() = runTest {
        val rows = mutableListOf<BenchmarkRow>()
        engine.replyMillis = 1_000

        launch {
            runBenchmark()(EngineSettings()).collect {
                if (it is BenchmarkProgress.RowFinished) {
                    rows += it.row
                    if (rows.size == 3) cancel()
                }
            }
        }.join()

        advanceTimeBy(59.seconds)
        runCurrent()
        val eventsBefore = engine.events.filter { it != "reply" }
        advanceTimeBy(1.seconds)
        runCurrent()

        assertEquals(3, rows.size)
        assertTrue(repository.savedReports.isEmpty())
        assertEquals(listOf("load"), eventsBefore)
        assertEquals(listOf("load", "close"), engine.events.filter { it != "reply" })
    }

    @Test
    fun `a failed load is reported and nothing is saved`() = runTest {
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")

        val progress = runBenchmark()(EngineSettings()).toList()

        assertEquals(BenchmarkProgress.Failed(FailureReason.OUT_OF_MEMORY, "no memory"), progress.last())
        assertTrue(engine.prompts.isEmpty())
        assertEquals(listOf("load"), engine.events)
        assertTrue(repository.savedReports.isEmpty())
    }

    @Test
    fun `the report holds the file of the picked model`() = runTest {
        val models = FakeModelRepository(readyModels = listOf(largeModel))

        val finished =
            assertIs<BenchmarkProgress.Finished>(runBenchmark(models = models)(EngineSettings()).toList().last())

        assertEquals(ModelFile(largeModel, path = "/models/large.model"), finished.report.modelFile)
    }

    @Test
    fun `the engine loads the file of the picked model`() = runTest {
        val models = FakeModelRepository(readyModels = listOf(smallModel, largeModel), pickedModel = largeModel)

        runBenchmark(models = models)(EngineSettings()).toList()

        assertEquals(listOf(ModelFile(largeModel, path = "/models/large.model")), engine.loadedFiles)
    }

    @Test
    fun `no ready model fails without loading`() = runTest {
        val models = FakeModelRepository(readyModels = emptyList())

        val progress = runBenchmark(models = models)(EngineSettings()).toList()

        val modelMissing = BenchmarkProgress.Failed(FailureReason.MODEL_MISSING, "No model is ready.")
        assertEquals(listOf(BenchmarkProgress.LoadingModel, modelMissing), progress)
        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `a missing music_card_03 template fails without loading the model`() = runTest {
        val templates = FakeTemplateRepository(listOf(musicCard03.copy(id = "sampler_01")))

        val progress = runBenchmark(templates)(EngineSettings()).toList()

        val failed = assertIs<BenchmarkProgress.Failed>(progress.single())
        assertEquals(FailureReason.UNKNOWN, failed.reason)
        assertTrue("music_card_03" in failed.detail)
        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `among several templates the benchmark uses music_card_03`() = runTest {
        val other = musicCard03.copy(id = "sampler_01", component = "sample card")

        runBenchmark(
            FakeTemplateRepository(listOf(other, musicCard03)),
        )(EngineSettings(replyFormat = ReplyFormat.JSON_SCHEMA))
            .toList()

        assertTrue(engine.schemas.all { it != null && "music_card_03" in it && "sampler_01" !in it })
    }

    @Test
    fun `the settings reach the engine and the report`() = runTest {
        val settings = EngineSettings(multiTokenPrediction = true, replyFormat = ReplyFormat.JSON_SCHEMA)

        val finished = assertIs<BenchmarkProgress.Finished>(runBenchmark()(settings).toList().last())

        assertEquals(listOf(settings), engine.loadedSettings)
        assertEquals(settings, finished.report.settings)
        assertTrue(engine.schemas.all { it != null && "music_card_03" in it })
    }

    @Test
    fun `a batch run asks for 5 recipes per reply and shares the reply time between its rows`() = runTest {
        engine.replyMillis = 20_000
        val batch = List(5) { SHORT_RECIPE_JSON }.joinToString("\n")
        engine.queueReplies(EngineReply.Text(batch, null), EngineReply.Text(batch, null))

        val rows = runBenchmark()(EngineSettings(ReplyFormat.SHORT_BATCH)).toList().rows()

        assertEquals(2, engine.prompts.size)
        assertEquals((1..10).toList(), rows.map { it.number })
        assertTrue(rows.all { it.valid && it.millis == 4_000L })
        assertTrue("Do not reuse these names: \"Tidal Glass\"" in engine.prompts[1])
    }

    @Test
    fun `with JSON format off no request carries a schema`() = runTest {
        runBenchmark()(EngineSettings()).toList()

        assertTrue(engine.schemas.all { it == null })
    }

    @Test
    fun `reply stats are kept in the row and a reply without stats is still valid`() = runTest {
        val stats = ReplyStats(outputTokens = 90, tokensPerSecond = 30.0, firstTokenMillis = 400)
        engine.queueReplies(EngineReply.Text(SHORT_RECIPE_JSON, stats))

        val rows = runBenchmark()(EngineSettings()).toList().rows()

        assertEquals(stats, rows[0].stats)
        assertNull(rows[1].stats)
        assertTrue(rows[1].valid)
    }

    @Test
    fun `two runs in a row load once with no close between them`() = runTest {
        val runBenchmark = runBenchmark()

        runBenchmark(EngineSettings()).toList()
        runBenchmark(EngineSettings()).toList()

        assertEquals(20, engine.prompts.size)
        assertEquals(listOf("load"), engine.events.filter { it != "reply" })
    }

    @Test
    fun `only the second of two runs says that the model was already loaded`() = runTest {
        val runBenchmark = runBenchmark()

        val firstRun = runBenchmark(EngineSettings()).toList()
        val secondRun = runBenchmark(EngineSettings()).toList()

        assertEquals(listOf(false, true), listOf(firstRun, secondRun).map { it.modelLoaded().wasAlreadyLoaded })
        assertEquals(listOf(false, true), repository.savedReports.map { it.wasModelAlreadyLoaded })
    }

    @Test
    fun `a second run with other settings loads again`() = runTest {
        val runBenchmark = runBenchmark()
        val otherSettings = EngineSettings(multiTokenPrediction = true)

        runBenchmark(EngineSettings()).toList()
        runBenchmark(otherSettings).toList()

        assertEquals(listOf(EngineSettings(), otherSettings), engine.loadedSettings)
        assertEquals(listOf("load", "close", "load"), engine.events.filter { it != "reply" })
        assertEquals(0, engine.loadsWhileOpen)
    }
}
