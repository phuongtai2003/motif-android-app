package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.repository.ModelState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class IsModelChoicePendingTest {
    private val models = FakeModelRepository(readyModels = emptyList())
    private val isModelChoicePending = IsModelChoicePending(models)

    @Test
    fun `without an answer and a ready model the choice is pending`() = runTest {
        assertTrue(isModelChoicePending())
    }

    @Test
    fun `without an answer a model that only downloads leaves the choice pending`() = runTest {
        models.show(smallModel, ModelState.Downloading(savedBytes = 1))

        assertTrue(isModelChoicePending())
    }

    @Test
    fun `with an answer the choice is not pending without a ready model`() = runTest {
        models.answerModelChoice()

        assertFalse(isModelChoicePending())
    }

    @Test
    fun `with a ready model the choice is not pending without an answer`() = runTest {
        models.show(smallModel, ModelState.Ready)

        assertFalse(isModelChoicePending())
    }
}
