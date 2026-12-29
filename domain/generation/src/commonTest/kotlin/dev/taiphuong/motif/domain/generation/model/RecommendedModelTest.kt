package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RecommendedModelTest {
    private val modelFor8Gb = smallModel.copy(name = "Model for 8 GB", memoryGb = 8)
    private val neverRecommended = largeModel.copy(name = "Model for 12 GB", memoryGb = 12)
    private val modelFor6Gb = smallModel.copy(name = "Model for 6 GB", memoryGb = 6)
    private val modelFor4Gb = smallModel.copy(name = "Model for 4 GB", memoryGb = 4)
    private val models = listOf(modelFor8Gb, neverRecommended, modelFor6Gb, modelFor4Gb)

    @Test
    fun `a phone with 12 or 8 GB gets the model for 8 GB`() {
        assertEquals(modelFor8Gb, models.recommendedFor(phoneMemoryGb = 12))
        assertEquals(modelFor8Gb, models.recommendedFor(phoneMemoryGb = 8))
    }

    @Test
    fun `a phone with 6 or 4 GB gets the model for its memory`() {
        assertEquals(modelFor6Gb, models.recommendedFor(phoneMemoryGb = 6))
        assertEquals(modelFor4Gb, models.recommendedFor(phoneMemoryGb = 4))
    }

    @Test
    fun `a phone with 3 GB gets no recommended model`() {
        assertNull(models.recommendedFor(phoneMemoryGb = 3))
    }
}
