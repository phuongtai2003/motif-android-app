package dev.taiphuong.motif.feature.benchmark.impl

import dev.taiphuong.motif.core.testing.FOUND_MODEL_FILE
import dev.taiphuong.motif.core.testing.FakeBenchmarkRepository
import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.EngineLoadResult
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.ModelFileStatus
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.SaveResult
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipeBatch
import dev.taiphuong.motif.domain.generation.usecase.RunModelBenchmark
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class BenchmarkViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val engine = FakeModelEngine()
    private val repository = FakeBenchmarkRepository()

    private fun TestScope.viewModel() = BenchmarkViewModel(
        engine,
        RunModelBenchmark(
            engine,
            GenerateRecipe(engine),
            GenerateRecipeBatch(engine),
            repository,
            FakeTemplateRepository(),
            testScheduler.timeSource,
        ),
    )

    @Test
    fun `a missing model file shows the expected path and Run is not allowed, then a found file allows it`() = runTest {
        engine.modelFileStatus = ModelFileStatus.Missing("/expected/models/gemma-4-E2B-it.litertlm")
        val viewModel = viewModel()

        assertEquals(
            ModelFileStatus.Missing("/expected/models/gemma-4-E2B-it.litertlm"),
            viewModel.state.value.modelFile,
        )
        assertFalse(viewModel.state.value.canRun)

        engine.modelFileStatus = FOUND_MODEL_FILE
        viewModel.refreshModelFile()

        assertTrue(viewModel.state.value.canRun)
    }

    @Test
    fun `run without a model file does nothing`() = runTest {
        engine.modelFileStatus = ModelFileStatus.Missing("/x")
        val viewModel = viewModel()

        viewModel.run()
        advanceUntilIdle()

        assertEquals(RunPhase.IDLE, viewModel.state.value.phase)
        assertTrue(engine.loadedSettings.isEmpty())
    }

    @Test
    fun `a CPU load with a GPU error is shown`() = runTest {
        engine.loadMillis = 2_000
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = "no OpenCL")
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.run()
        assertEquals(RunPhase.LOADING_MODEL, viewModel.state.value.phase)
        advanceTimeBy(2_500)

        val state = viewModel.state.value
        assertEquals(RunPhase.RUNNING, state.phase)
        assertEquals(Backend.CPU, state.backend)
        assertEquals("no OpenCL", state.gpuError)
        assertEquals(2_000, state.loadMillis)
    }

    @Test
    fun `a finished run shows 10 rows, the summary and the saved path`() = runTest {
        val viewModel = viewModel()

        viewModel.run()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RunPhase.FINISHED, state.phase)
        assertEquals(10, state.rows.size)
        assertNotNull(state.summary)
        assertEquals(repository.result, state.save)
        assertTrue(state.canRun)
    }

    @Test
    fun `cancel after 3 rows keeps the rows, says cancelled, closes the engine and saves nothing`() = runTest {
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.run()
        advanceTimeBy(3_500)
        runCurrent()
        viewModel.cancel()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(RunPhase.CANCELLED, state.phase)
        assertEquals(3, state.rows.size)
        assertNull(state.summary)
        assertEquals(1, engine.events.count { it == "close" })
        assertTrue(repository.savedReports.isEmpty())
    }

    @Test
    fun `a failed load shows the reason and Run is allowed again`() = runTest {
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")
        val viewModel = viewModel()

        viewModel.run()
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

        viewModel.setMultiTokenPrediction(true)
        viewModel.setReplyFormat(ReplyFormat.JSON_SCHEMA)
        viewModel.run()
        advanceUntilIdle()

        val settings = engine.loadedSettings.single()
        assertTrue(settings.multiTokenPrediction)
        assertEquals(ReplyFormat.JSON_SCHEMA, settings.replyFormat)
        assertEquals(ReplyFormat.JSON_SCHEMA, repository.savedReports.single().settings.replyFormat)
        assertTrue(engine.schemas.all { it != null })
    }

    @Test
    fun `run during a run starts nothing, and a second run loads a new engine after the first closed`() = runTest {
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.run()
        runCurrent()
        viewModel.run()
        advanceUntilIdle()
        assertEquals(1, engine.loadedSettings.size)

        viewModel.run()
        advanceUntilIdle()

        assertEquals(listOf("load", "close", "load", "close"), engine.events.filter { it != "reply" })
    }

    @Test
    fun `run right after a cancel during a load waits for the old engine to close before loading again`() = runTest {
        engine.loadMillis = 12_000
        engine.loadIgnoresCancellation = true
        engine.replyMillis = 1_000
        val viewModel = viewModel()

        viewModel.run()
        advanceTimeBy(2_000)
        viewModel.cancel()
        viewModel.run()
        advanceUntilIdle()

        val lifecycle = engine.events.filter { it != "reply" }
        assertEquals(listOf("load", "close", "load", "close"), lifecycle)
        assertEquals(RunPhase.FINISHED, viewModel.state.value.phase)
        assertEquals(10, viewModel.state.value.rows.size)
    }

    @Test
    fun `a failed save is shown`() = runTest {
        repository.result = SaveResult.Failed("disk full")
        val viewModel = viewModel()

        viewModel.run()
        advanceUntilIdle()

        assertEquals(SaveResult.Failed("disk full"), viewModel.state.value.save)
    }
}
