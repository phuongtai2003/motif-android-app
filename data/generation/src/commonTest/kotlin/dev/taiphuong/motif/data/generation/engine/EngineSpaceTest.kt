package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import okio.FileSystem

private const val SPARE_BYTES = 100_000_000L

class EngineSpaceTest {
    private val cache = newTestFolder()
    private val files = ModelFiles(cacheFolder = { cache }, filesFolder = { cache })
    private val model = smallModel.copy(cacheBytes = 40)

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(cache)

    private fun writeCache(sizeBytes: Int) {
        (cache / "${model.fileName}_1797870533_10.xnnpack_cache").writeBytes(ByteArray(sizeBytes))
    }

    private fun spaceWith(freeBytes: Long) = EngineSpace(files) { freeBytes }

    @Test
    fun `without a cache exactly enough room passes`() {
        spaceWith(freeBytes = 40 + SPARE_BYTES).requireRoomForCache(model)
    }

    @Test
    fun `without a cache one byte less fails and names the missing size`() {
        val space = spaceWith(freeBytes = 39 + SPARE_BYTES)

        val failure = assertFailsWith<NoRoomForCache> { space.requireRoomForCache(model) }

        assertContains(failure.message.orEmpty(), " 1 MB")
    }

    @Test
    fun `the missing size counts the whole cache and the spare room`() {
        val space = spaceWith(freeBytes = 0)

        val failure = assertFailsWith<NoRoomForCache> {
            space.requireRoomForCache(model.copy(cacheBytes = 200_000_000))
        }

        assertContains(failure.message.orEmpty(), " 300 MB")
    }

    @Test
    fun `with a part of the cache only the rest needs room`() {
        writeCache(sizeBytes = 30)

        spaceWith(freeBytes = 10 + SPARE_BYTES).requireRoomForCache(model)
        assertFailsWith<NoRoomForCache> { spaceWith(freeBytes = 9 + SPARE_BYTES).requireRoomForCache(model) }
    }

    @Test
    fun `a whole cache needs no room`() {
        writeCache(sizeBytes = 40)

        spaceWith(freeBytes = 0).requireRoomForCache(model)
    }

    @Test
    fun `the cache of the GPU is not taken for the cache of the CPU`() {
        (cache / "${model.fileName}_1797870533_10_mldrift_weight_cache.bin").writeBytes(ByteArray(40))

        assertFailsWith<NoRoomForCache> { spaceWith(freeBytes = 0).requireRoomForCache(model) }
    }
}
