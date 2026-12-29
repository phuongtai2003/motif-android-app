package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private const val SEED = 7

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteModelTest {
    private val engine = FakeModelEngine()
    private val repository = FakeModelRepository(readyModels = listOf(smallModel, largeModel), pickedModel = smallModel)
    private val recordingRepository = object : ModelRepository by repository {
        override suspend fun delete(id: ModelId) {
            engine.events += "delete"
            repository.delete(id)
        }
    }

    private fun TestScope.modelSession() = ModelSession(engine, repository, backgroundScope)

    @Test
    fun `the loaded model is deleted after the reply in progress ended and the engine closed`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val reply = async { session.reply(EngineSettings(), "a prompt", SEED) }
        runCurrent()

        DeleteModel(recordingRepository, session)(smallModel.id)

        assertEquals(engine.defaultReply, reply.await())
        assertEquals(listOf("load", "reply", "close", "delete"), engine.events)
        assertEquals(0, engine.closesDuringReply)
        assertEquals(listOf(smallModel.id), repository.requestedDeletes)
    }

    @Test
    fun `a delete that waits for a reply goes on when its caller is cancelled`() = runTest {
        val session = modelSession()
        engine.replyMillis = 1_000
        val reply = async { session.reply(EngineSettings(), "a prompt", SEED) }
        runCurrent()
        val delete = launch { DeleteModel(recordingRepository, session)(smallModel.id) }
        runCurrent()

        delete.cancelAndJoin()

        assertEquals(engine.defaultReply, reply.await())
        assertEquals(listOf("load", "reply", "close", "delete"), engine.events)
        assertEquals(listOf(smallModel.id), repository.requestedDeletes)
    }

    @Test
    fun `a model that is not loaded is deleted and the engine stays open`() = runTest {
        val session = modelSession()
        session.load(EngineSettings())

        DeleteModel(recordingRepository, session)(largeModel.id)

        assertEquals(listOf("load", "delete"), engine.events)
        assertEquals(listOf(largeModel.id), repository.requestedDeletes)
    }
}
