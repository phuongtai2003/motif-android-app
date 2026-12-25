package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ModelFilesTest {
    @get:Rule
    val externalFiles = TemporaryFolder()

    @get:Rule
    val cache = TemporaryFolder()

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

    private val files = ModelFiles(cacheFolder = { cache.root }, externalFilesFolder = { externalFiles.root })

    private fun writeModelFile(sizeBytes: Int): File =
        File(externalFiles.newFolder("models"), model.fileName).apply { writeBytes(ByteArray(sizeBytes)) }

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
    fun `no model is ready without the external files folder`() {
        assertNull(ModelFiles { null }.readyFile(model))
    }

    @Test
    fun `a folder with the name and the size of the model file is not ready`() {
        val folder = externalFiles.newFolder("models", model.fileName)

        assertNull(files.readyFile(model.copy(sizeBytes = folder.length())))
    }

    @Test
    fun `a model with no partial file has 0 saved bytes`() {
        assertEquals(0, files.partialBytes(model))
    }

    @Test
    fun `the models folder is made when the partial file is asked for`() {
        val modelsFolder = File(externalFiles.root, "models")

        val partialFile = files.partialFile(model)

        assertEquals(File(modelsFolder, "small.litertlm.part"), partialFile)
        assertTrue(modelsFolder.isDirectory)
    }

    @Test
    fun `the saved bytes are the size of the partial file`() {
        files.partialFile(model)!!.writeBytes(ByteArray(7))

        assertEquals(7, files.partialBytes(model))
    }

    @Test
    fun `an installed partial file replaces the file with the final name`() {
        val oldFile = writeModelFile(sizeBytes = 9)
        val partialFile = files.partialFile(model)!!.apply { writeBytes(ByteArray(10)) }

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
        val partialFile = files.partialFile(model)!!.apply { writeBytes(ByteArray(7)) }

        files.deletePartial(model)

        assertFalse(partialFile.exists())
        assertEquals(file, files.readyFile(model))
    }

    @Test
    fun `a deleted model has no file with the final name and no partial file`() {
        val file = writeModelFile(sizeBytes = 10)
        val partialFile = files.partialFile(model)!!.apply { writeBytes(ByteArray(7)) }

        files.delete(model)

        assertFalse(file.exists())
        assertFalse(partialFile.exists())
    }

    @Test
    fun `a deleted model has no engine cache and everything else in the cache folder stays`() {
        cache.newFile("small.litertlm_1797870533_10.xnnpack_cache")
        cache.newFile("small.litertlm_1797870533_10_mldrift_weight_cache.bin")
        val otherCache = cache.newFile("large.litertlm_1797870533_20.xnnpack_cache")
        val folderWithMatchingName = cache.newFolder("small.litertlm_folder")

        files.delete(model)

        assertEquals(setOf(otherCache, folderWithMatchingName), cache.root.listFiles().orEmpty().toSet())
    }
}
