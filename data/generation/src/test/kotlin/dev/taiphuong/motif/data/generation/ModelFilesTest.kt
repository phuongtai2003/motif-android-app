package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ModelFilesTest {
    @get:Rule
    val externalFiles = TemporaryFolder()

    private val model = ModelInfo(
        name = "Small model",
        description = "For tests",
        repository = "motif/small",
        revision = "main",
        fileName = "small.litertlm",
        sizeBytes = 10,
        sha256 = "a".repeat(64),
        memoryGb = 8,
    )

    private val files = ModelFiles { externalFiles.root }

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
}
