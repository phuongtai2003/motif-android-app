package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.core.testing.fixture.smallModel
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLStreamHandler
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okio.Path.Companion.toOkioPath
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val MODEL_BYTES = 300_000
private const val HALF_OF_THE_BYTES = MODEL_BYTES / 2
private const val ANDROID_HTTP = "android-http"
private const val BROKEN_BY_DISCONNECT = "broken-by-disconnect"
private const val BROKEN_BY_DISCONNECT_ADDRESS = "$BROKEN_BY_DISCONNECT://127.0.0.1"
private val FAR_BELOW_THE_READ_TIMEOUT = 5.seconds

@RunWith(RobolectricTestRunner::class)
class ModelTransferOnAndroidTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val model = smallModel.copy(sizeBytes = MODEL_BYTES.toLong())
    private val partialFile by lazy { File(folder.root, "small.model.part") }

    @Test
    fun `a stop ends a reply that never starts`() = runTest {
        serverWith(ServerAnswer.InterimRepliesWithoutEnd).use { server ->
            assertStopEndsDownload(server.androidAddress) { server.requests.isNotEmpty() }
        }
    }

    @Test
    fun `a stop ends a reply that stands still and keeps the saved bytes`() = runTest {
        serverWith(ServerAnswer.StandStillAfter(HALF_OF_THE_BYTES)).use { server ->
            assertStopEndsDownload(server.androidAddress) { partialFile.length() == HALF_OF_THE_BYTES.toLong() }

            assertEquals(HALF_OF_THE_BYTES.toLong(), partialFile.length())
        }
    }

    @Test
    fun `a reply that does not start within the limit interrupts the download`() = runTest {
        serverWith(ServerAnswer.InterimRepliesWithoutEnd).use { server ->
            val transfer = HttpModelTransfer(server.androidAddress, replyTimeout = 200.milliseconds)
            val download = async { transfer.download(model, partialFile.toOkioPath()) {} }

            assertTrue(download.endsSoon())
            assertEquals(TransferResult.Interrupted, download.await())
        }
    }

    @Test
    fun `a stop is a stop when the disconnect breaks the wait for the reply`() = runTest {
        assertStopEndsDownload(BROKEN_BY_DISCONNECT_ADDRESS) { BrokenByDisconnectHandler.waitingReads.get() == 1 }
    }

    @Test
    fun `the reply limit interrupts the download when the disconnect breaks the wait for the reply`() = runTest {
        val transfer = HttpModelTransfer(BROKEN_BY_DISCONNECT_ADDRESS, replyTimeout = 200.milliseconds)

        val result = transfer.download(model, partialFile.toOkioPath()) {}

        assertEquals(TransferResult.Interrupted, result)
    }

    @Test
    fun `a cut connection keeps every byte that was sent`() = runTest {
        serverWith(ServerAnswer.CutAfter(HALF_OF_THE_BYTES)).use { server ->
            HttpModelTransfer(server.androidAddress).download(model, partialFile.toOkioPath()) {}

            assertEquals(HALF_OF_THE_BYTES.toLong(), partialFile.length())
        }
    }

    private fun serverWith(answer: ServerAnswer) = TestFileServer(ByteArray(MODEL_BYTES), answer)

    private suspend fun CoroutineScope.assertStopEndsDownload(address: String, isWaiting: () -> Boolean) {
        val download = launch { HttpModelTransfer(address).download(model, partialFile.toOkioPath()) {} }
        withContext(Dispatchers.Default) { while (!isWaiting()) delay(10.milliseconds) }

        download.cancel()

        assertTrue(download.endsSoon())
    }

    private suspend fun Job.endsSoon(): Boolean =
        withContext(Dispatchers.Default) { withTimeoutOrNull(FAR_BELOW_THE_READ_TIMEOUT) { join() } != null }

    private val TestFileServer.androidAddress get() = address.replaceFirst("http", ANDROID_HTTP)

    companion object {
        @BeforeClass
        @JvmStatic
        fun registerTestProtocols() = URL.setURLStreamHandlerFactory { protocol ->
            when (protocol) {
                ANDROID_HTTP -> AndroidHttpHandler()
                BROKEN_BY_DISCONNECT -> BrokenByDisconnectHandler
                else -> null
            }
        }
    }
}

private class AndroidHttpHandler : URLStreamHandler() {
    private val handler =
        Class.forName("com.android.okhttp.HttpHandler").getDeclaredConstructor().newInstance() as URLStreamHandler

    override fun openConnection(address: URL) =
        URL(null, address.toString().replaceFirst(ANDROID_HTTP, "http"), handler).openConnection()
}

private object BrokenByDisconnectHandler : URLStreamHandler() {
    val waitingReads = AtomicInteger()

    override fun openConnection(address: URL) = object : HttpURLConnection(address) {
        private val disconnected = CountDownLatch(1)

        override fun getResponseCode(): Int {
            waitingReads.incrementAndGet()
            disconnected.await()
            waitingReads.decrementAndGet()
            throw IllegalStateException("The connection is gone")
        }

        override fun disconnect() = disconnected.countDown()

        override fun connect() = Unit

        override fun usingProxy() = false
    }
}
