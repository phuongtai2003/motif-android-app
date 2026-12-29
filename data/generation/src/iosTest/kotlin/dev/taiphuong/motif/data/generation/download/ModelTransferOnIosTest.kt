package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.readBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import platform.Foundation.NSError
import platform.Foundation.NSNumber
import platform.Foundation.NSURLErrorCannotConnectToHost
import platform.Foundation.NSURLErrorCannotFindHost
import platform.Foundation.NSURLErrorDataNotAllowed
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNetworkConnectionLost
import platform.Foundation.NSURLErrorNetworkUnavailableReasonCellular
import platform.Foundation.NSURLErrorNetworkUnavailableReasonKey
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorTimedOut
import platform.posix.RLIMIT_FSIZE
import platform.posix.SIGXFSZ
import platform.posix.SIG_IGN
import platform.posix.getrlimit
import platform.posix.rlimit
import platform.posix.setrlimit
import platform.posix.signal

private const val MODEL_BYTES = 300_000
private const val HALF_OF_THE_BYTES = MODEL_BYTES / 2

class ModelTransferOnIosTest {
    private val modelBytes = ByteArray(MODEL_BYTES) { it.toByte() }
    private val model = smallModel.copy(sizeBytes = MODEL_BYTES.toLong())
    private val folder = newTestFolder()
    private val partialFile = folder / "small.model.part"

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `the session refuses mobile and expensive networks and does not wait for a network`() {
        val configuration = wifiOnlyConfiguration()

        assertFalse(configuration.allowsCellularAccess)
        assertFalse(configuration.allowsExpensiveNetworkAccess)
        assertFalse(configuration.waitsForConnectivity)
    }

    @Test
    fun `a request does not name the languages of the device`() = runTest {
        TestFileServer(modelBytes).use { server ->
            UrlSessionModelTransfer(server.address).download(model, partialFile) {}

            assertEquals("en", server.requests.single().headers["Accept-Language"])
        }
    }

    @Test
    fun `an error that names a missing network is no network`() {
        assertEquals(TransferResult.NoNetwork, transferResultOf(urlError(NSURLErrorNotConnectedToInternet)))
        assertEquals(TransferResult.NoNetwork, transferResultOf(urlError(NSURLErrorDataNotAllowed)))
    }

    @Test
    fun `an error with a reason for the missing network is no network`() {
        val reason = mapOf<Any?, Any?>(
            NSURLErrorNetworkUnavailableReasonKey to NSNumber(long = NSURLErrorNetworkUnavailableReasonCellular),
        )

        assertEquals(TransferResult.NoNetwork, transferResultOf(urlError(NSURLErrorCannotConnectToHost, reason)))
    }

    @Test
    fun `an error of the server or of the connection is an interruption`() {
        assertEquals(TransferResult.Interrupted, transferResultOf(urlError(NSURLErrorCannotConnectToHost)))
        assertEquals(TransferResult.Interrupted, transferResultOf(urlError(NSURLErrorCannotFindHost)))
        assertEquals(TransferResult.Interrupted, transferResultOf(urlError(NSURLErrorNetworkConnectionLost)))
        assertEquals(TransferResult.Interrupted, transferResultOf(urlError(NSURLErrorTimedOut)))
    }

    @Test
    fun `a refused connection interrupts the download`() = runTest {
        val closedServer = TestFileServer(modelBytes).apply { close() }

        val result = UrlSessionModelTransfer(closedServer.address).download(model, partialFile) {}

        assertEquals(TransferResult.Interrupted, result)
    }

    @Test
    fun `a reply that does not start within the limit interrupts the download`() = runTest {
        TestFileServer(modelBytes, ServerAnswer.InterimRepliesWithoutEnd).use { server ->
            val transfer = UrlSessionModelTransfer(server.address, replyTimeout = 200.milliseconds)

            assertEquals(TransferResult.Interrupted, transfer.download(model, partialFile) {})
        }
    }

    @Test
    fun `a stop ends a reply that stands still and keeps the saved bytes`() = runTest {
        TestFileServer(modelBytes, ServerAnswer.StandStillAfter(HALF_OF_THE_BYTES)).use { server ->
            val transfer = UrlSessionModelTransfer(server.address, timeSource = clockWithASecondBetweenBlocks)
            val savedHalf = CompletableDeferred<Unit>()
            val download = launch {
                transfer.download(model, partialFile) { if (it == HALF_OF_THE_BYTES.toLong()) savedHalf.complete(Unit) }
            }
            savedHalf.await()

            download.cancelAndJoin()

            assertContentEquals(modelBytes.copyOf(HALF_OF_THE_BYTES), partialFile.readBytes())
        }
    }

    @Test
    fun `a file that can not grow interrupts the download`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val result = withLargestFile(HALF_OF_THE_BYTES) {
                UrlSessionModelTransfer(server.address).download(model, partialFile) {}
            }

            assertEquals(TransferResult.Interrupted, result)
            assertContentEquals(modelBytes.copyOf(HALF_OF_THE_BYTES), partialFile.readBytes())
        }
    }
}

private fun urlError(code: Long, userInfo: Map<Any?, *>? = null) = NSError(NSURLErrorDomain, code, userInfo)

@OptIn(ExperimentalForeignApi::class)
private suspend fun <T> withLargestFile(bytes: Int, block: suspend () -> T): T {
    signal(SIGXFSZ, SIG_IGN)
    val limitBefore = setLargestFile(bytes.toULong())
    try {
        return block()
    } finally {
        setLargestFile(limitBefore)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun setLargestFile(bytes: ULong): ULong = memScoped {
    val limit = alloc<rlimit>()
    getrlimit(RLIMIT_FSIZE, limit.ptr)
    val limitBefore = limit.rlim_cur
    limit.rlim_cur = bytes
    setrlimit(RLIMIT_FSIZE, limit.ptr)
    limitBefore
}
