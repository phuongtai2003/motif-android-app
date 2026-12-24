package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.FakeModelRepository
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ModelPickResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class PickModelTest {
    private val engine = FakeModelEngine()
    private val models = FakeModelRepository(readyModels = listOf(smallModel, largeModel))

    @Test
    fun `a pick is stored before the engine is closed`() = runTest {
        val pickedModelsAtClose = mutableListOf<ModelInfo?>()
        val recordingEngine = object : ModelEngine by engine {
            override suspend fun close() {
                pickedModelsAtClose += models.pickedFile()?.info
            }
        }

        val result = PickModel(models, recordingEngine)(largeModel.id)

        assertEquals(ModelPickResult.Picked, result)
        assertEquals(listOf<ModelInfo?>(largeModel), pickedModelsAtClose)
    }

    @Test
    fun `a model that is not ready leaves the engine open`() = runTest {
        models.pickResult = ModelPickResult.NotReady

        val result = PickModel(models, engine)(largeModel.id)

        assertEquals(ModelPickResult.NotReady, result)
        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `a pick that could not be saved leaves the engine open`() = runTest {
        models.pickResult = ModelPickResult.NotSaved

        val result = PickModel(models, engine)(largeModel.id)

        assertEquals(ModelPickResult.NotSaved, result)
        assertTrue(engine.events.isEmpty())
    }
}
