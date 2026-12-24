package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.core.testing.smallModel
import java.io.File
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import kotlin.time.TimeSource
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private const val MODEL_BYTES = 300_000
private const val SAVED_BYTES = 100_000

class ModelTransferTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val modelBytes = Random(seed = 1).nextBytes(MODEL_BYTES)
    private val model = smallModel.copy(sizeBytes = MODEL_BYTES.toLong())
    private val partialFile by lazy { File(folder.root, "small.model.part") }

    @Test
    fun `a new download asks for the whole file and saves it`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val result = ModelTransfer(server.address).download(model, partialFile) {}

            val request = server.requests.single()
            assertEquals(TransferResult.Complete, result)
            assertEquals("/motif/small/resolve/main/small.model?download=true", request.path)
            assertEquals("identity", request.headers["Accept-Encoding"])
            assertFalse("Range" in request.headers)
            assertContentEquals(modelBytes, partialFile.readBytes())
        }
    }

    @Test
    fun `a resumed download asks for the missing bytes and adds them`() = runTest {
        partialFile.writeBytes(modelBytes.copyOf(SAVED_BYTES))

        TestFileServer(modelBytes).use { server ->
            val result = ModelTransfer(server.address).download(model, partialFile) {}

            val request = server.requests.single()
            assertEquals(TransferResult.Complete, result)
            assertEquals("identity", request.headers["Accept-Encoding"])
            assertEquals("bytes=$SAVED_BYTES-", request.headers["Range"])
            assertContentEquals(modelBytes, partialFile.readBytes())
        }
    }

    @Test
    fun `a server that ignores the range replaces the saved bytes`() = runTest {
        partialFile.writeBytes(ByteArray(SAVED_BYTES))

        TestFileServer(modelBytes, ignoresRange = true).use { server ->
            val result = ModelTransfer(server.address).download(model, partialFile) {}

            assertEquals(TransferResult.Complete, result)
            assertContentEquals(modelBytes, partialFile.readBytes())
        }
    }

    @Test
    fun `progress of a resumed download grows from the saved bytes to the full size`() = runTest {
        partialFile.writeBytes(modelBytes.copyOf(SAVED_BYTES))

        val reports = progressReports(clockWithASecondBetweenBlocks)

        assertTrue(reports.first() in SAVED_BYTES + 1L..<MODEL_BYTES)
        assertEquals(reports.sorted(), reports)
        assertEquals(model.sizeBytes, reports.last())
    }

    @Test
    fun `progress is reported only at the end when less than a second passes`() = runTest {
        assertEquals(listOf(model.sizeBytes), progressReports(TestTimeSource()))
    }

    private suspend fun progressReports(timeSource: TimeSource): List<Long> {
        val reports = mutableListOf<Long>()
        TestFileServer(modelBytes).use { server ->
            ModelTransfer(server.address, timeSource).download(model, partialFile) { reports += it }
        }
        return reports
    }

    private val clockWithASecondBetweenBlocks = object : TimeSource {
        override fun markNow() = TimeSource.Monotonic.markNow() - 1.seconds
    }
}
