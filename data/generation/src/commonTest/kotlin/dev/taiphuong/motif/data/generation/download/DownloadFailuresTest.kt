package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadFailuresTest {
    private val failures = DownloadFailures()

    @Test
    fun `a reported failure is there for its model only`() {
        failures.report(smallModel.id, DownloadFailure.CheckFailed)

        assertEquals(
            mapOf<ModelId, DownloadFailure>(smallModel.id to DownloadFailure.CheckFailed),
            failures.byModel.value,
        )
    }

    @Test
    fun `a forgotten failure is gone`() {
        failures.report(smallModel.id, DownloadFailure.CheckFailed)

        failures.forget(smallModel.id)

        assertEquals(emptyMap(), failures.byModel.value)
    }
}
