package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlin.test.Test
import kotlin.test.assertEquals

private const val MARGIN_BYTES = 500_000_000L

class DownloadSpaceTest {
    private val model = smallModel.copy(sizeBytes = 100)

    @Test
    fun `nothing is missing when the rest of the file and the margin fit exactly`() {
        val space = DownloadSpace { 60 + MARGIN_BYTES }

        assertEquals(0, space.missingBytes(model, savedBytes = 40))
    }

    @Test
    fun `1 byte is missing when the free space is one byte less`() {
        val space = DownloadSpace { 59 + MARGIN_BYTES }

        assertEquals(1, space.missingBytes(model, savedBytes = 40))
    }

    @Test
    fun `nothing is missing when the file and a cache of its size and the margin fit exactly`() {
        val space = DownloadSpace(cacheBytes = ModelInfo::sizeBytes) { 160 + MARGIN_BYTES }

        assertEquals(0, space.missingBytes(model, savedBytes = 40))
    }

    @Test
    fun `1 byte is missing when the free space is one byte less than with the cache`() {
        val space = DownloadSpace(cacheBytes = ModelInfo::sizeBytes) { 159 + MARGIN_BYTES }

        assertEquals(1, space.missingBytes(model, savedBytes = 40))
    }
}
