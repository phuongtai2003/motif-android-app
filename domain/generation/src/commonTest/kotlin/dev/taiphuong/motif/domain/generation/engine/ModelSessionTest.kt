package dev.taiphuong.motif.domain.generation.engine

import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.smallModelFile
import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.repository.ModelState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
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

    private fun TestScope.modelSession() = ModelSession(engine, models, backgroundScope)

    private suspend fun ModelSession.replyTo(prompt: String, settings: EngineSettings = EngineSettings()) =
        reply(settings, prompt, SEED)

    private suspend fun ModelSession.replyToFeed(prompt: String) =
        reply(settings, prompt, SEED, requestedBy = RequestedBy.FEED)

    private suspend fun ModelSession.replyToNight(prompt: String) =
        reply(settings, prompt, SEED, requestedBy = RequestedBy.NIGHT)

    private fun hangEngine(replyMillis: Long = 600_000) {
        engine.ignoresCancel = true
        engine.replyMillis = replyMillis
    }

    private fun EngineReply.failureReason() = assertIs<EngineReply.Failed>(this).reason

    @Test
    fun `the first request loads the picked model with its settings and returns the reply of the engine`() = runTest {
        val session = modelSession()
        val jsonSettings = EngineSettings(ReplyFormat.JSON_SCHEMA)
        engine.defaultReply = EngineReply.Text("hello", stats = null)

        val reply = session.reply(jsonSettings, "a prompt", SEED, jsonSchema = "a schema")

        assertEquals(EngineReply.Text("hello", stats = null), reply)
        assertEquals(listOf(smallModelFile), engine.loadedFiles)
        assertEquals(listOf(jsonSettings), engine.loadedSettings)
        assertEquals(listOf("a prompt"), engine.prompts)
        assertEquals<List<Int?>>(listOf(SEED), engine.seeds)
        assertEquals(listOf<String?>("a schema"), engine.schemas)
    }

    @Test
    fun `a second request with the same settings uses the loaded engine again`() = runTest {
        val session = modelSession()
        session.replyTo("first")
        session.replyTo("second")

        assertEquals(listOf("load", "reply", "reply"), engine.events)
    }

    @Test
    fun `a request of Feed asks for the CPU first`() = runTest {
        modelSession().replyToFeed("page")

        assertEquals(listOf(Backend.CPU), engine.firstBackends)
    }

    @Test
    fun `a request of the user and one of the night and a load ask for the GPU first`() = runTest {
        val session = modelSession()
        session.replyTo("user")
        session.close()
        session.replyToNight("night")
        session.close()
        session.load(settings)

        assertEquals(listOf(Backend.GPU, Backend.GPU, Backend.GPU), engine.firstBackends)
    }

    @Test
    fun `a request of the user uses the engine that Feed loaded`() = runTest {
        val session = modelSession()
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = null)
        session.replyToFeed("page")
        session.replyTo("user")

        assertEquals(listOf("load", "reply", "reply"), engine.events)
        assertEquals(listOf(Backend.CPU), engine.firstBackends)
    }

    @Test
    fun `a request of Feed uses the engine that the user loaded`() = runTest {
        val session = modelSession()
        session.replyTo("user")
        session.replyToFeed("page")

        assertEquals(listOf("load", "reply", "reply"), engine.events)
        assertEquals(listOf(Backend.GPU), engine.firstBackends)
    }

    @Test
    fun `a request after another pick closes the engine and loads the new model`() = runTest {
        val session = modelSession()
        session.replyTo("first")
        models.pick(largeModel.id)

        session.replyTo("second")

        assertEquals(listOf("load", "reply", "close", "load", "reply"), engine.events)
        assertEquals(listOf(smallModelFile, largeModelFile), engine.loadedFiles)
        assertEquals(0, engine.loadsWhileOpen)
    }

    @Test
    fun `a request with other settings closes the engine and loads again`() = runTest {
        val session = modelSession()
        val otherSettings = EngineSettings(multiTokenPrediction = true)
        session.replyTo("first", settings)

        session.replyTo("second", otherSettings)

        assertEquals(listOf("load", "reply", "close", "load", "reply"), engine.events)
        assertEquals(listOf(settings, otherSettings), engine.loadedSettings)
        assertEquals(0, engine.loadsWhileOpen)
    }

    @Test
    fun `a request with no ready model fails and never calls the engine`() = runTest {
        val session = modelSession()
        models.show(smallModel, ModelState.NotInstalled())

        val reply = session.replyTo("a prompt")

        assertEquals(modelMissing, reply)
        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `a request closes the loaded engine when its model is gone`() = runTest {
        val session = modelSession()
        session.replyTo("first")
        models.show(smallModel, ModelState.NotInstalled())

        val reply = session.replyTo("second")

        assertEquals(modelMissing, reply)
        assertEquals(listOf("load", "reply", "close"), engine.events)
    }

    @Test
    fun `a failed load fails the request with its reason and the next request loads again`() = runTest {
        val session = modelSession()
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")
        val failedReply = session.replyTo("first")
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = null)

        val nextReply = session.replyTo("second")

        assertEquals(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"), failedReply)
        assertEquals(engine.defaultReply, nextReply)
        assertEquals(listOf("load", "load", "reply"), engine.events)
    }

    @Test
    fun `load tells the model file and the backend and the GPU error`() = runTest {
        val session = modelSession()
        engine.loadResult = EngineLoadResult.Loaded(Backend.CPU, gpuError = "no OpenCL")

        val result = session.load(settings)

        assertEquals(
            SessionLoadResult.Loaded(smallModelFile, Backend.CPU, "no OpenCL", wasAlreadyLoaded = false),
            result,
        )
    }

    @Test
    fun `a second load tells that the model was already loaded`() = runTest {
        val session = modelSession()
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
        val session = modelSession()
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
        val session = modelSession()
        session.close()
        session.load(settings)
        session.close()
        session.close()

        assertEquals(listOf("load", "close"), engine.events)
    }

    @Test
    fun `a load goes on when its caller is cancelled and the next request uses it`() = runTest {
        val session = modelSession()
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
        val session = modelSession()
        engine.loadMillis = 3_000
        engine.replyMillis = 1_000

        launch { session.replyTo("first") }
        launch { session.replyTo("second") }
        advanceUntilIdle()

        assertEquals(listOf("load", "reply", "reply"), engine.events)
        assertEquals(1, engine.mostRepliesAtOnce)
        assertEquals(5_000, currentTime)
    }

    @Test
    fun `the engine closes 60 seconds after the end of a reply and not before`() = runTest {
        val session = modelSession()
        engine.replyMillis = 5_000
        session.replyTo("a prompt")

        advanceTimeBy(59.seconds)
        runCurrent()
        val eventsBefore = engine.events.toList()
        advanceTimeBy(1.seconds)
        runCurrent()

        assertEquals(listOf("load", "reply"), eventsBefore)
        assertEquals(listOf("load", "reply", "close"), engine.events)
    }

    @Test
    fun `a new request starts the 60 seconds again`() = runTest {
        val session = modelSession()
        session.replyTo("first")
        advanceTimeBy(59.seconds)
        session.replyTo("second")

        advanceTimeBy(59.seconds)
        runCurrent()
        val eventsBefore = engine.events.toList()
        advanceTimeBy(1.seconds)
        runCurrent()

        assertEquals(listOf("load", "reply", "reply"), eventsBefore)
        assertEquals(listOf("load", "reply", "reply", "close"), engine.events)
    }

    @Test
    fun `a reply of 50 seconds does not close its own engine`() = runTest {
        val session = modelSession()
        session.replyTo("first")
        advanceTimeBy(30.seconds)
        engine.replyMillis = 50_000

        session.replyTo("second")
        runCurrent()

        assertEquals(listOf("load", "reply", "reply"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }

    @Test
    fun `no close follows a request with no ready model`() = runTest {
        val session = modelSession()
        models.show(smallModel, ModelState.NotInstalled())
        session.replyTo("a prompt")

        advanceTimeBy(61.seconds)

        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `no close follows a failed load`() = runTest {
        val session = modelSession()
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")
        session.replyTo("a prompt")

        advanceTimeBy(61.seconds)

        assertEquals(listOf("load"), engine.events)
    }

    @Test
    fun `the engine closes 60 seconds after a cancelled reply`() = runTest {
        val session = modelSession()
        engine.replyMillis = 5_000
        val request = launch { session.replyTo("a prompt") }
        runCurrent()
        request.cancelAndJoin()
        val eventsBefore = engine.events.toList()

        advanceTimeBy(60.seconds)
        runCurrent()

        assertEquals(listOf("load", "reply"), eventsBefore)
        assertEquals(listOf("load", "reply", "close"), engine.events)
    }

    @Test
    fun `leaveApp returns at once and closes after the reply in progress`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val request = launch { session.replyTo("a prompt") }
        runCurrent()

        session.leaveApp()
        val timeOfReturn = currentTime
        request.join()
        runCurrent()

        assertEquals(0, timeOfReturn)
        assertEquals(1_000, currentTime)
        assertEquals(listOf("load", "reply", "close"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }

    @Test
    fun `a request of the user goes before one of Feed that waited longer`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        launch { session.replyToFeed("page 1") }
        runCurrent()
        launch { session.replyToFeed("page 2") }
        runCurrent()
        launch { session.replyTo("user") }
        advanceUntilIdle()

        assertEquals(listOf("page 1", "user", "page 2"), engine.prompts)
        assertEquals(1, engine.mostRepliesAtOnce)
    }

    @Test
    fun `a request of Feed gives way to a load of the user that came while the model was closed`() = runTest {
        val session = modelSession()
        launch { session.withModelClosed(smallModel.id) { delay(1.seconds) } }
        runCurrent()
        launch { session.replyToFeed("page") }
        runCurrent()
        engine.loadMillis = 1_000
        val load = launch { session.load(settings) }

        load.join()

        assertEquals(listOf("load"), engine.events)
        advanceUntilIdle()
        assertEquals(listOf("load", "reply"), engine.events)
    }

    @Test
    fun `after leaving the reply for Feed arrives and the next one waits for the return`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val first = async { session.replyToFeed("page 1") }
        runCurrent()

        session.leaveApp()
        val reply = first.await()
        val next = async { session.replyToFeed("page 2") }
        advanceTimeBy(300.seconds)
        val eventsWhileAway = engine.events.toList()
        session.enterApp()

        assertEquals(engine.defaultReply, reply)
        assertEquals(listOf("load", "reply", "close"), eventsWhileAway)
        assertEquals(engine.defaultReply, next.await())
        assertEquals(listOf("load", "reply", "close", "load", "reply"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }

    @Test
    fun `a reply for Feed that fails after leaving is asked for again after the return`() = runTest {
        val session = modelSession()
        engine.replyMillis = 61_000
        val reply = async { session.replyToFeed("page") }
        runCurrent()

        session.leaveApp()
        advanceTimeBy(300.seconds)
        val promptsWhileAway = engine.prompts.toList()
        engine.replyMillis = 0
        session.enterApp()

        assertEquals(engine.defaultReply, reply.await())
        assertEquals(listOf("page"), promptsWhileAway)
        assertEquals(listOf("page", "page"), engine.prompts)
    }

    @Test
    fun `a reply for Feed that fails after leaving and coming back is asked for once more`() = runTest {
        val session = modelSession()
        val failure = EngineReply.Failed(FailureReason.UNKNOWN, "no reply")
        engine.defaultReply = failure
        engine.replyMillis = 1_000
        val reply = async { session.replyToFeed("page") }
        runCurrent()

        session.leaveApp()
        session.enterApp()

        assertEquals(failure, reply.await())
        assertEquals(2, engine.prompts.size)
    }

    @Test
    fun `a reply for Feed that fails without leaving fails`() = runTest {
        val session = modelSession()
        session.leaveApp()
        session.enterApp()
        val failure = EngineReply.Failed(FailureReason.UNKNOWN, "no reply")
        engine.queueReplies(failure)

        assertEquals(failure, session.replyToFeed("page"))
        assertEquals(1, engine.prompts.size)
    }

    @Test
    fun `the model stays open when the user is back before the reply ends`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val request = launch { session.replyToFeed("page") }
        runCurrent()

        session.leaveApp()
        session.enterApp()
        request.join()
        runCurrent()

        assertEquals(listOf("load", "reply"), engine.events)
    }

    @Test
    fun `a request of the user is answered while the app is in the background`() = runTest {
        val session = modelSession()
        session.leaveApp()

        assertEquals(engine.defaultReply, session.replyTo("a prompt"))
    }

    @Test
    fun `a request of the night is answered while the app is in the background`() = runTest {
        val session = modelSession()
        session.leaveApp()

        assertEquals(engine.defaultReply, session.replyToNight("a prompt"))
    }

    @Test
    fun `a request of the user goes before one of the night that waited longer`() = runTest {
        val session = modelSession()
        session.leaveApp()
        engine.replyMillis = 1_000
        launch { session.replyToNight("night 1") }
        runCurrent()
        launch { session.replyToNight("night 2") }
        runCurrent()
        launch { session.replyTo("user") }
        advanceUntilIdle()

        assertEquals(listOf("night 1", "user", "night 2"), engine.prompts)
        assertEquals(1, engine.mostRepliesAtOnce)
    }

    @Test
    fun `a cancelled request of the user no longer holds Feed back`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val request = launch { session.replyTo("cancelled") }
        runCurrent()
        request.cancelAndJoin()

        assertEquals(engine.defaultReply, session.replyToFeed("page"))
    }

    @Test
    fun `withModelClosed closes the loaded model before its action and returns the result`() = runTest {
        val session = modelSession()
        session.replyTo("a prompt")

        val result = session.withModelClosed(smallModel.id) {
            engine.events += "action"
            "done"
        }

        assertEquals("done", result)
        assertEquals(listOf("load", "reply", "close", "action"), engine.events)
    }

    @Test
    fun `a request during the action of withModelClosed starts after it`() = runTest {
        val session = modelSession()
        launch {
            session.withModelClosed(smallModel.id) {
                delay(1.seconds)
                engine.events += "action ended"
            }
        }
        runCurrent()

        session.replyTo("a prompt")

        assertEquals(listOf("action ended", "load", "reply"), engine.events)
    }

    @Test
    fun `withModelClosed leaves another loaded model open`() = runTest {
        val session = modelSession()
        session.replyTo("first")

        session.withModelClosed(largeModel.id) { engine.events += "action" }
        session.replyTo("second")

        assertEquals(listOf("load", "reply", "action", "reply"), engine.events)
    }

    @Test
    fun `a reply of 61 seconds fails after 60 and the next request gets a reply from the same engine`() = runTest {
        val session = modelSession()
        engine.replyMillis = 61_000

        val slowReply = session.replyTo("slow")
        val timeOfReturn = currentTime
        engine.replyMillis = 0
        val nextReply = session.replyTo("next")

        assertEquals(FailureReason.TIMED_OUT, slowReply.failureReason())
        assertEquals(60_000, timeOfReturn)
        assertEquals(engine.defaultReply, nextReply)
        assertEquals(listOf("load", "reply", "reply"), engine.events)
    }

    @Test
    fun `a reply of 59 seconds returns its text`() = runTest {
        val session = modelSession()
        engine.replyMillis = 59_000

        val reply = session.replyTo("a prompt")

        assertEquals(engine.defaultReply, reply)
    }

    @Test
    fun `an engine that ignores the cancel fails the request after 70 seconds and later ones at once`() = runTest {
        val session = modelSession()
        hangEngine()

        val first = session.replyTo("first")
        val timeOfFirstReturn = currentTime
        val second = session.replyTo("second")

        assertEquals(FailureReason.ENGINE_HUNG, first.failureReason())
        assertEquals(70_000, timeOfFirstReturn)
        assertEquals(FailureReason.ENGINE_HUNG, second.failureReason())
        assertEquals(70_000, currentTime)
        assertEquals(listOf("load", "reply"), engine.events)
    }

    @Test
    fun `close and withModelClosed return at once while the engine hangs`() = runTest {
        val session = modelSession()
        hangEngine()
        session.replyTo("a prompt")
        val timeBefore = currentTime

        session.close()
        session.withModelClosed(smallModel.id) { engine.events += "action" }

        assertEquals(timeBefore, currentTime)
        assertEquals(listOf("load", "reply", "action"), engine.events)
    }

    @Test
    fun `a cancelled caller is free after 10 seconds and the engine closes when the reply ends`() = runTest {
        val session = modelSession()
        hangEngine(replyMillis = 100_000)
        val request = launch { session.replyTo("cancelled") }
        runCurrent()

        request.cancelAndJoin()
        val timeOfReturn = currentTime
        val eventsBefore = engine.events.toList()
        advanceTimeBy(90.seconds)
        runCurrent()
        val eventsAfter = engine.events.toList()
        engine.replyMillis = 0
        val nextReply = session.replyTo("next")

        assertEquals(10_000, timeOfReturn)
        assertEquals(listOf("load", "reply"), eventsBefore)
        assertEquals(listOf("load", "reply", "close"), eventsAfter)
        assertEquals(engine.defaultReply, nextReply)
        assertEquals(listOf("load", "reply", "close", "load", "reply"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }
}
