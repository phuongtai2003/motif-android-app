package dev.taiphuong.motif.feature.benchmark.impl

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.testing.fake.FakeBenchmarkRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.repository.SaveResult
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipeBatch
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import dev.taiphuong.motif.domain.generation.usecase.ReadDesignRequest
import dev.taiphuong.motif.domain.generation.usecase.RunModelBenchmark
import dev.taiphuong.motif.domain.generation.usecase.RunSortingBenchmark
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class BenchmarkViewModelTest {
    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    private val engine = FakeModelEngine()
    private val models = FakeModelRepository()
    private val repository = FakeBenchmarkRepository()

    private fun TestScope.viewModel(): BenchmarkViewModel {
        val session = ModelSession(engine, models, backgroundScope)
        return BenchmarkViewModel(
            models,
            PickModel(models, session),
            RunModelBenchmark(
                session,
                GenerateRecipe(session),
                GenerateRecipeBatch(session),
                repository,
                FakeTemplateRepository(),
                testScheduler.timeSource,
            ),
            RunSortingBenchmark(
                session,
                ReadDesignRequest(session, FakeTemplateRepository()),
                testScheduler.timeSource,
            ),
        )
    }

    @Test
    fun `with no ready model Run is not allowed and then a model that became ready allows it`() = runTest {
        models.readyModels = emptyList()
        val viewModel = viewModel()

        assertTrue(viewModel.state.value.isModelMissing)
        assertFalse(viewModel.state.value.canRun)

        models.readyModels = listOf(smallModel)
        viewModel.onIntent(BenchmarkIntent.RefreshModels)

        assertEquals(smallModel, viewModel.state.value.pickedModel)
        assertTrue(viewModel.state.value.canRun)
    }

    @Test
    fun `run without a ready model does nothing`() = runTest {
        models.readyModels = emptyList()
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        assertEquals(RunPhase.IDLE, viewModel.state.value.phase)
        assertTrue(engine.loadedSettings.isEmpty())
    }

    @Test
    fun `a picked model is shown as the new pick`() = runTest {
        models.readyModels = listOf(smallModel, largeModel)
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.PickModel(largeModel.id))

        assertEquals(largeModel, viewModel.state.value.pickedModel)
    }

    @Test
    fun `a pick during a run is ignored`() = runTest {
        models.readyModels = listOf(smallModel, largeModel)
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        runCurrent()
        viewModel.onIntent(BenchmarkIntent.PickModel(largeModel.id))
        advanceUntilIdle()

        assertTrue(models.requestedPicks.isEmpty())
        assertEquals(smallModel, viewModel.state.value.pickedModel)
    }

    @Test
    fun `a pick of the model that is picked already is ignored`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.PickModel(smallModel.id))

        assertTrue(models.requestedPicks.isEmpty())
        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `a CPU load with a GPU error is shown`() = runTest {
        engine.loadMillis = 2_000
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = "no OpenCL")
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        assertEquals(RunPhase.LOADING_MODEL, viewModel.state.value.phase)
        advanceTimeBy(2_500)

        val state = viewModel.state.value
        assertEquals(RunPhase.RUNNING, state.phase)
        assertEquals(Backend.CPU, state.backend)
        assertEquals("no OpenCL", state.gpuError)
        assertEquals(2_000, state.loadMillis)
        assertFalse(state.wasModelAlreadyLoaded)
    }

    @Test
    fun `a finished run shows 10 rows and the summary and the saved path`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RunPhase.FINISHED, state.phase)
        assertEquals(10, state.rows.size)
        assertNotNull(state.summary)
        assertEquals(repository.result, state.save)
        assertTrue(state.canRun)
    }

    @Test
    fun `cancel after 3 rows keeps the rows and the loaded engine and says cancelled and saves nothing`() = runTest {
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        advanceTimeBy(3_500)
        runCurrent()
        viewModel.onIntent(BenchmarkIntent.Cancel)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RunPhase.CANCELLED, state.phase)
        assertEquals(3, state.rows.size)
        assertNull(state.summary)
        assertEquals(listOf("load"), engine.events.filter { it != "reply" })
        assertTrue(repository.savedReports.isEmpty())
    }

    @Test
    fun `a failed load shows the reason and Run is allowed again`() = runTest {
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RunPhase.FAILED, state.phase)
        assertEquals(FailureReason.OUT_OF_MEMORY, state.failureReason)
        assertEquals("no memory", state.failureDetail)
        assertTrue(state.canRun)
        assertTrue(repository.savedReports.isEmpty())
    }

    @Test
    fun `multi-token prediction and the reply format reach the engine settings and the report`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.SetMultiTokenPrediction(true))
        viewModel.onIntent(BenchmarkIntent.SetReplyFormat(ReplyFormat.JSON_SCHEMA))
        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        val settings = engine.loadedSettings.single()
        assertTrue(settings.multiTokenPrediction)
        assertEquals(ReplyFormat.JSON_SCHEMA, settings.replyFormat)
        assertEquals(ReplyFormat.JSON_SCHEMA, repository.savedReports.single().settings.replyFormat)
        assertTrue(engine.schemas.all { it != null })
    }

    @Test
    fun `run during a run starts nothing and a second run uses the loaded engine again`() = runTest {
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        runCurrent()
        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()
        assertEquals(10, engine.prompts.size)

        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        assertEquals(20, engine.prompts.size)
        assertTrue(viewModel.state.value.wasModelAlreadyLoaded)
        assertEquals(listOf("load"), engine.events.filter { it != "reply" })
    }

    @Test
    fun `run right after a cancel during a load waits for that load and uses it`() = runTest {
        engine.loadMillis = 12_000
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        advanceTimeBy(2_000)
        viewModel.onIntent(BenchmarkIntent.Cancel)
        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        assertEquals(listOf("load"), engine.events.filter { it != "reply" })
        assertEquals(10, engine.prompts.size)
        assertEquals(RunPhase.FINISHED, viewModel.state.value.phase)
        assertEquals(10, viewModel.state.value.rows.size)
    }

    @Test
    fun `sorting shows 20 rows and says finished and saves nothing`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.SortRequests)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RunPhase.FINISHED, state.phase)
        assertEquals(20, state.requestCount)
        assertEquals((1..20).toList(), state.sortingRows.map { it.number })
        assertTrue(repository.savedReports.isEmpty())
        assertTrue(state.canRun)
    }

    @Test
    fun `a second tap during sorting starts nothing`() = runTest {
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.SortRequests)
        runCurrent()
        viewModel.onIntent(BenchmarkIntent.SortRequests)
        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        assertEquals(20, engine.prompts.size)
        assertEquals(20, viewModel.state.value.sortingRows.size)
    }

    @Test
    fun `cancel after 3 sorted requests keeps their rows`() = runTest {
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.SortRequests)
        advanceTimeBy(3_500)
        viewModel.onIntent(BenchmarkIntent.Cancel)
        advanceUntilIdle()

        assertEquals(RunPhase.CANCELLED, viewModel.state.value.phase)
        assertEquals(3, viewModel.state.value.sortingRows.size)
    }

    @Test
    fun `a new run of either kind clears the rows and keeps the switches`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(BenchmarkIntent.SetMultiTokenPrediction(true))

        viewModel.onIntent(BenchmarkIntent.SortRequests)
        advanceUntilIdle()
        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()
        val afterRun = viewModel.state.value
        viewModel.onIntent(BenchmarkIntent.SortRequests)
        advanceUntilIdle()
        val afterSorting = viewModel.state.value

        assertEquals(10 to 0, afterRun.rows.size to afterRun.sortingRows.size)
        assertEquals(0 to 20, afterSorting.rows.size to afterSorting.sortingRows.size)
        assertNull(afterSorting.summary)
        assertTrue(afterSorting.multiTokenPrediction)
    }

    @Test
    fun `a failed save is shown`() = runTest {
        repository.result = SaveResult.Failed("disk full")
        val viewModel = viewModel()

        viewModel.onIntent(BenchmarkIntent.Run)
        advanceUntilIdle()

        assertEquals(SaveResult.Failed("disk full"), viewModel.state.value.save)
    }

    @Test
    fun `GoBack cancels a run and then asks to go back`() = runTest {
        engine.replyMillis = 1_000
        val viewModel = viewModel()
        val effects = mutableListOf<Pair<BenchmarkEffect, RunPhase>>()
        viewModel.viewModelScope.launch {
            viewModel.effects.map { it to viewModel.state.value.phase }.toList(effects)
        }
        viewModel.onIntent(BenchmarkIntent.Run)
        advanceTimeBy(3_500)

        viewModel.onIntent(BenchmarkIntent.GoBack)
        advanceUntilIdle()

        assertEquals(listOf<Pair<BenchmarkEffect, RunPhase>>(BenchmarkEffect.GoBack to RunPhase.CANCELLED), effects)
        assertEquals(RunPhase.CANCELLED, viewModel.state.value.phase)
        assertTrue(repository.savedReports.isEmpty())
    }
}
