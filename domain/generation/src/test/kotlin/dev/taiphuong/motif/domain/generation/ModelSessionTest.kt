package dev.taiphuong.motif.domain.generation

import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.FakeModelRepository
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.core.testing.smallModelFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private const val SEED = 7
private val settings = EngineSettings()
private val largeModelFile = ModelFile(largeModel, path = "/models/large.model")
private val modelMissing = EngineReply.Failed(FailureReason.MODEL_MISSING, "No model is ready.")

@OptIn(ExperimentalCoroutinesApi::class)
class ModelSessionTest {
    private val engine = FakeModelEngine()
    private val models = FakeModelRepository(readyModels = listOf(smallModel, largeModel))
    private val session = modelSession()

    private fun modelSession() = ModelSession(engine, models)

    private suspend fun ModelSession.replyTo(prompt: String, settings: EngineSettings = EngineSettings()) =
        reply(settings, prompt, SEED)

    @Test
    fun `the first request loads the picked model with its settings and returns the reply of the engine`() = runTest {
        val jsonSettings = EngineSettings(ReplyFormat.JSON_SCHEMA)
        engine.defaultReply = EngineReply.Text("hello", stats = null)

        val reply = session.reply(jsonSettings, "a prompt", SEED, jsonSchema = "a schema")

        assertEquals(EngineReply.Text("hello", stats = null), reply)
        assertEquals(listOf(smallModelFile), engine.loadedFiles)
        assertEquals(listOf(jsonSettings), engine.loadedSettings)
        assertEquals(listOf("a prompt"), engine.prompts)
        assertEquals(listOf(SEED), engine.seeds)
        assertEquals(listOf<String?>("a schema"), engine.schemas)
    }

    @Test
    fun `a second request with the same settings uses the loaded engine again`() = runTest {
        session.replyTo("first")
        session.replyTo("second")

        assertEquals(listOf("load", "reply", "reply"), engine.events)
    }

    @Test
    fun `a request after another pick closes the engine and loads the new model`() = runTest {
        session.replyTo("first")
        models.pick(largeModel.id)

        session.replyTo("second")

        assertEquals(listOf("load", "reply", "close", "load", "reply"), engine.events)
        assertEquals(listOf(smallModelFile, largeModelFile), engine.loadedFiles)
        assertEquals(0, engine.loadsWhileOpen)
    }

    @Test
    fun `a request with other settings closes the engine and loads again`() = runTest {
        val otherSettings = EngineSettings(multiTokenPrediction = true)
        session.replyTo("first", settings)

        session.replyTo("second", otherSettings)

        assertEquals(listOf("load", "reply", "close", "load", "reply"), engine.events)
        assertEquals(listOf(settings, otherSettings), engine.loadedSettings)
        assertEquals(0, engine.loadsWhileOpen)
    }

    @Test
    fun `a request with no ready model fails and never calls the engine`() = runTest {
        models.show(smallModel, ModelState.NotInstalled())

        val reply = session.replyTo("a prompt")

        assertEquals(modelMissing, reply)
        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `a request closes the loaded engine when its model is gone`() = runTest {
        session.replyTo("first")
        models.show(smallModel, ModelState.NotInstalled())

        val reply = session.replyTo("second")

        assertEquals(modelMissing, reply)
        assertEquals(listOf("load", "reply", "close"), engine.events)
    }

    @Test
    fun `a failed load fails the request with its reason, and the next request loads again`() = runTest {
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")
        val failedReply = session.replyTo("first")
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = null)

        val nextReply = session.replyTo("second")

        assertEquals(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"), failedReply)
        assertEquals(engine.defaultReply, nextReply)
        assertEquals(listOf("load", "load", "reply"), engine.events)
    }

    @Test
    fun `load tells the model file, the backend and the GPU error`() = runTest {
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = "no OpenCL")

        val result = session.load(settings)

        assertEquals(
            SessionLoadResult.Loaded(smallModelFile, Backend.CPU, "no OpenCL", wasAlreadyLoaded = false),
            result,
        )
    }

    @Test
    fun `a second load tells that the model was already loaded`() = runTest {
        session.load(settings)

        val result = session.load(settings)

        assertEquals(
            SessionLoadResult.Loaded(smallModelFile, Backend.GPU, gpuError = null, wasAlreadyLoaded = true),
            result,
        )
        assertEquals(listOf("load"), engine.events)
    }

    @Test
    fun `close waits for the reply in progress`() = runTest {
        engine.replyMillis = 1_000
        launch { session.replyTo("a prompt") }
        runCurrent()

        session.close()

        assertEquals(1_000, currentTime)
        assertEquals(listOf("load", "reply", "close"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }

    @Test
    fun `close with nothing loaded does not call the engine`() = runTest {
        session.close()
        session.load(settings)
        session.close()
        session.close()

        assertEquals(listOf("load", "close"), engine.events)
    }

    @Test
    fun `a load goes on when its caller is cancelled, and the next request uses it`() = runTest {
        engine.loadMillis = 3_000
        val cancelledRequest = launch { session.replyTo("cancelled") }
        runCurrent()
        cancelledRequest.cancelAndJoin()

        val reply = session.replyTo("next")

        assertEquals(engine.defaultReply, reply)
        assertEquals(3_000, currentTime)
        assertEquals(1, engine.events.count { it == "load" })
    }

    @Test
    fun `two requests at once load once and reply one at a time`() = runTest {
        engine.loadMillis = 3_000
        engine.replyMillis = 1_000

        launch { session.replyTo("first") }
        launch { session.replyTo("second") }
        advanceUntilIdle()

        assertEquals(listOf("load", "reply", "reply"), engine.events)
        assertEquals(1, engine.mostRepliesAtOnce)
        assertEquals(5_000, currentTime)
    }
}
