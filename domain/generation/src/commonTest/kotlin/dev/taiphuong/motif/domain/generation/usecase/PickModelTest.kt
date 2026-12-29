package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private const val SEED = 7

@OptIn(ExperimentalCoroutinesApi::class)
class PickModelTest {
    private val engine = FakeModelEngine()
    private val models = FakeModelRepository(readyModels = listOf(smallModel, largeModel))

    private fun TestScope.modelSession() = ModelSession(engine, models, backgroundScope)

    @Test
    fun `a pick during a reply is stored at once and closes the engine after the reply`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val reply = async { session.reply(EngineSettings(), "a prompt", SEED) }
        runCurrent()

        val pick = async { PickModel(models, session)(largeModel.id) }
        runCurrent()
        val pickedDuringReply = models.pickedFile()?.info
        val eventsDuringReply = engine.events.toList()

        assertEquals(ModelPickResult.Picked, pick.await())
        assertEquals(engine.defaultReply, reply.await())
        assertEquals(largeModel, pickedDuringReply)
        assertEquals(listOf("load", "reply"), eventsDuringReply)
        assertEquals(listOf("load", "reply", "close"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }

    @Test
    fun `the next request after a pick during a reply loads the new model`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val reply = async { session.reply(EngineSettings(), "first", SEED) }
        runCurrent()
        PickModel(models, session)(largeModel.id)
        reply.await()

        session.reply(EngineSettings(), "second", SEED)

        assertEquals(listOf("load", "reply", "close", "load", "reply"), engine.events)
        assertEquals(listOf(smallModel, largeModel), engine.loadedFiles.map { it.info })
        assertEquals(0, engine.loadsWhileOpen)
        assertEquals(0, engine.closesDuringReply)
    }

    @Test
    fun `a model that is not ready leaves the engine open`() = runTest {
        val session = modelSession()
        session.load(EngineSettings())
        models.pickResult = ModelPickResult.NotReady

        val result = PickModel(models, session)(largeModel.id)

        assertEquals(ModelPickResult.NotReady, result)
        assertEquals(listOf("load"), engine.events)
    }

    @Test
    fun `a pick that could not be saved leaves the engine open`() = runTest {
        val session = modelSession()
        session.load(EngineSettings())
        models.pickResult = ModelPickResult.NotSaved

        val result = PickModel(models, session)(largeModel.id)

        assertEquals(ModelPickResult.NotSaved, result)
        assertEquals(listOf("load"), engine.events)
    }
}
