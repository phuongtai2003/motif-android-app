package dev.taiphuong.motif.data.generation.storage

import dev.taiphuong.motif.data.generation.exists
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.writeBytes
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import okio.FileSystem
import okio.Path

class ModelFilesTest {
    private val filesFolder = newTestFolder()
    private val cache = newTestFolder()

    private val model = ModelInfo(
        name = "Small model",
        description = "For tests",
        repository = "motif/small",
        revision = "c".repeat(40),
        fileName = "small.litertlm",
        sizeBytes = 10,
        sha256 = "a".repeat(64),
        memoryGb = 8,
    )

    private val files = ModelFiles(cacheFolder = { cache }, filesFolder = { filesFolder })

    @AfterTest
    fun deleteFolders() = listOf(filesFolder, cache).forEach { FileSystem.SYSTEM.deleteRecursively(it) }

    private fun writeModelFile(sizeBytes: Int): Path {
        val modelsFolder = filesFolder / "models"
        FileSystem.SYSTEM.createDirectory(modelsFolder)
        return (modelsFolder / model.fileName).apply { writeBytes(ByteArray(sizeBytes)) }
    }

    @Test
    fun `a file with the exact size is ready`() {
        val file = writeModelFile(sizeBytes = 10)

        assertEquals(file, files.readyFile(model))
    }

    @Test
    fun `a file that is one byte short is not ready`() {
        writeModelFile(sizeBytes = 9)

        assertNull(files.readyFile(model))
    }

    @Test
    fun `a folder with the name and the size of the model file is not ready`() {
        val folder = filesFolder / "models" / model.fileName
        FileSystem.SYSTEM.createDirectories(folder)

        assertNull(files.readyFile(model.copy(sizeBytes = folder.sizeInBytes())))
    }

    @Test
    fun `a model with no partial file has 0 saved bytes`() {
        assertEquals(0, files.partialBytes(model))
    }

    @Test
    fun `the models folder is made when the partial file is asked for`() {
        val modelsFolder = filesFolder / "models"

        val partialFile = files.partialFile(model)

        assertEquals(modelsFolder / "small.litertlm.part", partialFile)
        assertTrue(FileSystem.SYSTEM.metadata(modelsFolder).isDirectory)
    }

    @Test
    fun `the saved bytes are the size of the partial file`() {
        files.partialFile(model).writeBytes(ByteArray(7))

        assertEquals(7, files.partialBytes(model))
    }

    @Test
    fun `an installed partial file replaces the file with the final name`() {
        val oldFile = writeModelFile(sizeBytes = 9)
        val partialFile = files.partialFile(model).apply { writeBytes(ByteArray(10)) }

        assertTrue(files.install(model))

        assertEquals(oldFile, files.readyFile(model))
        assertFalse(partialFile.exists())
    }

    @Test
    fun `a partial file that does not exist cannot be installed`() {
        assertFalse(files.install(model))
    }

    @Test
    fun `a deleted partial file is gone and the file with the final name stays`() {
        val file = writeModelFile(sizeBytes = 10)
        val partialFile = files.partialFile(model).apply { writeBytes(ByteArray(7)) }

        files.deletePartial(model)

        assertFalse(partialFile.exists())
        assertEquals(file, files.readyFile(model))
    }

    @Test
    fun `a deleted model has no file with the final name and no partial file`() {
        val file = writeModelFile(sizeBytes = 10)
        val partialFile = files.partialFile(model).apply { writeBytes(ByteArray(7)) }

        files.delete(model)

        assertFalse(file.exists())
        assertFalse(partialFile.exists())
    }

    @Test
    fun `a deleted model has no engine cache and everything else in the cache folder stays`() {
        (cache / "small.litertlm_1797870533_10.xnnpack_cache").writeBytes(ByteArray(1))
        (cache / "small.litertlm_1797870533_10_mldrift_weight_cache.bin").writeBytes(ByteArray(1))
        val otherCache = (cache / "large.litertlm_1797870533_20.xnnpack_cache").apply { writeBytes(ByteArray(1)) }
        val folderWithMatchingName = (cache / "small.litertlm_folder").also(FileSystem.SYSTEM::createDirectory)

        files.delete(model)

        assertEquals(setOf(otherCache, folderWithMatchingName), FileSystem.SYSTEM.list(cache).toSet())
    }

    @Test
    fun `the bytes of the engine cache count only the files of the model`() {
        (cache / "small.litertlm_1797870533_10.xnnpack_cache").writeBytes(ByteArray(3))
        (cache / "small.litertlm_1797870533_10_mldrift_weight_cache.bin").writeBytes(ByteArray(4))
        (cache / "large.litertlm_1797870533_20.xnnpack_cache").writeBytes(ByteArray(20))
        FileSystem.SYSTEM.createDirectory(cache / "small.litertlm_folder")

        assertEquals(7, files.engineCacheBytes(model))
    }
}
