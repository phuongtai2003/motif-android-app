package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.FakeModelRepository
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.ModelEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class DeleteModelTest {
    private val engine = FakeModelEngine()
    private val models = FakeModelRepository(readyModels = listOf(smallModel, largeModel), pickedModel = smallModel)

    @Test
    fun `the engine is closed before the picked model is deleted`() = runTest {
        val deletesAtClose = mutableListOf<Int>()
        val recordingEngine = object : ModelEngine by engine {
            override suspend fun close() {
                deletesAtClose += models.requestedDeletes.size
            }
        }

        DeleteModel(models, recordingEngine)(smallModel.id)

        assertEquals(listOf(0), deletesAtClose)
        assertEquals(listOf(smallModel.id), models.requestedDeletes)
    }

    @Test
    fun `another model is deleted and the engine stays open`() = runTest {
        DeleteModel(models, engine)(largeModel.id)

        assertTrue(engine.events.isEmpty())
        assertEquals(listOf(largeModel.id), models.requestedDeletes)
    }
}
