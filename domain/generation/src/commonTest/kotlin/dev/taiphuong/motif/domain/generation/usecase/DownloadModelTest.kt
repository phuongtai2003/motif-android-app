package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.repository.ModelDownloadResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class DownloadModelTest {
    private val models = FakeModelRepository(readyModels = emptyList())
    private val downloadModel = DownloadModel(models)

    @Test
    fun `a download that starts answers the model choice`() = runTest {
        val result = downloadModel(smallModel.id)

        assertEquals(ModelDownloadResult.Started, result)
        assertEquals(listOf(smallModel.id), models.requestedDownloads)
        assertTrue(models.isModelChoiceAnswered.first())
    }

    @Test
    fun `a download that does not start leaves the model choice open`() = runTest {
        val resultsWithoutStart = listOf(
            ModelDownloadResult.NoSpace,
            ModelDownloadResult.OtherDownloadActive,
            ModelDownloadResult.NotNeeded,
        )

        resultsWithoutStart.forEach { expected ->
            models.downloadResult = expected

            assertEquals(expected, downloadModel(smallModel.id))
            assertFalse(models.isModelChoiceAnswered.first(), "$expected")
        }
    }
}
