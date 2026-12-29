package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path

private const val MODEL_TEXT = "motif model"
private const val MODEL_TEXT_SHA_256 = "9b7f725c81a44759c9a20aaccc598712fab21b2f4ee652cb794efea9ae37a7f1"

class ModelFileCheckTest {
    private val folder = newTestFolder()
    private val model = smallModel.copy(sizeBytes = MODEL_TEXT.length.toLong(), sha256 = MODEL_TEXT_SHA_256)

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a file with the size and the SHA-256 of the list is intact`() = runTest {
        assertTrue(fileOf(MODEL_TEXT).isIntactFileOf(model))
    }

    @Test
    fun `a file that is one byte short is not intact`() = runTest {
        assertFalse(fileOf(MODEL_TEXT.dropLast(1)).isIntactFileOf(model))
    }

    @Test
    fun `a file with the right size and one changed byte is not intact`() = runTest {
        assertFalse(fileOf(MODEL_TEXT.replaceFirst('m', 'n')).isIntactFileOf(model))
    }

    private fun fileOf(text: String): Path = (folder / "small.model").apply { writeBytes(text.encodeToByteArray()) }
}
