package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.exists
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.readBytes
import dev.taiphuong.motif.data.generation.writeBytes
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource
import kotlin.time.TimeSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import okio.FileSystem

private const val MODEL_BYTES = 300_000
private const val SAVED_BYTES = 100_000
private const val HALF_OF_THE_BYTES = MODEL_BYTES / 2
private const val EXTRA_BYTES = 1_000
private const val ERROR_PAGE_BYTES = 5
private const val MISSING_BYTES = MODEL_BYTES - SAVED_BYTES
private const val WRONG_FIRST_BYTE = SAVED_BYTES / 2

class ModelTransferTest {
    private val modelBytes = Random(seed = 1).nextBytes(MODEL_BYTES)
    private val model = smallModel.copy(sizeBytes = MODEL_BYTES.toLong())
    private val folder = newTestFolder()
    private val partialFile = folder / "small.model.part"

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a new download asks for the whole file and saves it`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val result = modelTransfer(server.address).download(model, partialFile) {}

            val request = server.requests.single()
            assertEquals(TransferResult.Complete, result)
            assertEquals("/motif/small/resolve/${model.revision}/small.model?download=true", request.path)
            assertEquals("identity", request.headers["Accept-Encoding"])
            assertEquals("Motif", request.headers["User-Agent"])
            assertFalse("Range" in request.headers)
            assertContentEquals(modelBytes, partialFile.readBytes())
        }
    }

    @Test
    fun `a resumed download asks for the missing bytes and adds them`() = runTest {
        partialFile.writeBytes(modelBytes.copyOf(SAVED_BYTES))

        TestFileServer(modelBytes).use { server ->
            val result = modelTransfer(server.address).download(model, partialFile) {}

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

        TestFileServer(modelBytes, ServerAnswer.WholeFile).use { server ->
            val result = modelTransfer(server.address).download(model, partialFile) {}

            assertEquals(TransferResult.Complete, result)
            assertContentEquals(modelBytes, partialFile.readBytes())
        }
    }

    @Test
    fun `progress of a resumed download grows from the saved bytes to the full size`() = runTest {
        partialFile.writeBytes(modelBytes.copyOf(SAVED_BYTES))
        val firstReport = CompletableDeferred<Unit>()
        val answer = ServerAnswer.RequestedBytesInTwoParts(MISSING_BYTES / 2) { firstReport.await() }

        val reports = progressReports(clockWithASecondBetweenBlocks, answer) { firstReport.complete(Unit) }

        assertTrue(reports.first() in SAVED_BYTES + 1L..<MODEL_BYTES)
        assertEquals(reports.sorted(), reports)
        assertEquals(model.sizeBytes, reports.last())
    }

    @Test
    fun `progress is reported only at the end when less than a second passes`() = runTest {
        assertEquals(listOf(model.sizeBytes), progressReports(TestTimeSource()))
    }

    @Test
    fun `a cut connection keeps the start of the file and the next run completes it`() = runTest {
        val cutResult = downloadFrom(ServerAnswer.CutAfter(HALF_OF_THE_BYTES))
        val bytesAfterCut = partialFile.readBytes()
        val nextResult = downloadFrom(ServerAnswer.RequestedBytes)

        assertEquals(TransferResult.Interrupted, cutResult)
        assertContentEquals(modelBytes.copyOf(bytesAfterCut.size), bytesAfterCut)
        assertEquals(TransferResult.Complete, nextResult)
        assertContentEquals(modelBytes, partialFile.readBytes())
    }

    @Test
    fun `a server that stands still interrupts the download after the read timeout`() = runTest {
        TestFileServer(modelBytes, ServerAnswer.StandStillAfter(HALF_OF_THE_BYTES)).use { server ->
            val transfer = modelTransfer(server.address, readTimeout = 200.milliseconds)

            val result = transfer.download(model, partialFile) {}

            assertEquals(TransferResult.Interrupted, result)
            assertContentEquals(modelBytes.copyOf(HALF_OF_THE_BYTES), partialFile.readBytes())
        }
    }

    @Test
    fun `a reply 401 is refused and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.Refused, ServerAnswer.Status(401))
    }

    @Test
    fun `a reply 403 is refused and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.Refused, ServerAnswer.Status(403))
    }

    @Test
    fun `a reply 500 is a server error and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.ServerError, ServerAnswer.Status(500))
    }

    @Test
    fun `a range from another byte is a server error and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.ServerError, ServerAnswer.RangeOf(WRONG_FIRST_BYTE, MISSING_BYTES))
    }

    @Test
    fun `a reply 200 of another length is a server error and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.ServerError, ServerAnswer.ErrorPage(ERROR_PAGE_BYTES))
    }

    @Test
    fun `a reply 206 of another length is a server error and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.ServerError, ServerAnswer.RangeOf(SAVED_BYTES, MISSING_BYTES - 1))
    }

    @Test
    fun `a stopped download leaves the saved bytes alone when the reply comes late`() = runTest {
        val savedBytes = modelBytes.copyOf(SAVED_BYTES)
        partialFile.writeBytes(savedBytes)
        lateinit var download: Job

        TestFileServer(modelBytes, ServerAnswer.WholeFileAfter { download.cancel() }).use { server ->
            download = launch { modelTransfer(server.address).download(model, partialFile) {} }
            download.join()

            assertEquals(1, server.requests.size)
            assertContentEquals(savedBytes, partialFile.readBytes())
        }
    }

    @Test
    fun `a server that announces too many bytes is a server error and writes nothing`() = runTest {
        val result = downloadFrom(ServerAnswer.TooManyBytes(EXTRA_BYTES))

        assertEquals(TransferResult.ServerError, result)
        assertFalse(partialFile.exists())
    }

    @Test
    fun `a reply with a transfer encoding is a server error and writes nothing`() = runTest {
        val result = downloadFrom(ServerAnswer.RequestedBytesInAChunk)

        assertEquals(TransferResult.ServerError, result)
        assertFalse(partialFile.exists())
    }

    @Test
    fun `a resumed reply with a transfer encoding is a server error and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.ServerError, ServerAnswer.RequestedBytesInAChunk)
    }

    @Test
    fun `a resumed download follows a redirect and adds the missing bytes`() = runTest {
        partialFile.writeBytes(modelBytes.copyOf(SAVED_BYTES))

        val result = downloadFrom(ServerAnswer.RequestedBytesAfterARedirect)

        assertEquals(TransferResult.Complete, result)
        assertContentEquals(modelBytes, partialFile.readBytes())
    }

    @Test
    fun `a redirect to another protocol is not followed and keeps the saved bytes`() = runTest {
        assertFailsWithSavedBytesKept(TransferResult.ServerError, ServerAnswer.RedirectTo("https://127.0.0.1/moved"))
    }

    @Test
    fun `a partial file with all bytes is complete without a request`() = runTest {
        partialFile.writeBytes(modelBytes)

        TestFileServer(modelBytes).use { server ->
            val result = modelTransfer(server.address).download(model, partialFile) {}

            assertEquals(TransferResult.Complete, result)
            assertTrue(server.requests.isEmpty())
        }
    }

    private suspend fun assertFailsWithSavedBytesKept(expected: TransferResult, answer: ServerAnswer) {
        val savedBytes = modelBytes.copyOf(SAVED_BYTES)
        partialFile.writeBytes(savedBytes)

        val result = downloadFrom(answer)

        assertEquals(expected, result)
        assertContentEquals(savedBytes, partialFile.readBytes())
    }

    private suspend fun downloadFrom(answer: ServerAnswer): TransferResult =
        TestFileServer(modelBytes, answer).use { server ->
            modelTransfer(server.address).download(model, partialFile) {}
        }

    private suspend fun progressReports(
        timeSource: TimeSource,
        answer: ServerAnswer = ServerAnswer.RequestedBytes,
        onReport: () -> Unit = {},
    ): List<Long> {
        val reports = mutableListOf<Long>()
        TestFileServer(modelBytes, answer).use { server ->
            modelTransfer(server.address, timeSource = timeSource).download(model, partialFile) {
                reports += it
                onReport()
            }
        }
        return reports
    }
}
