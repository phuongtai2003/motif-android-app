package dev.taiphuong.motif.data.generation

import java.io.Closeable
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

private const val ANY_FREE_PORT = 0
private const val WAITING_CONNECTIONS = 1
private const val MOVED_PATH = "/moved"
private const val MILLIS_BETWEEN_INTERIM_REPLIES = 10L

internal data class TestRequest(val path: String, val headers: Map<String, String>)

internal sealed interface ServerAnswer {
    data object RequestedBytes : ServerAnswer
    data class RequestedBytesCutAfter(val sentBytes: Int) : ServerAnswer
    data object RequestedBytesInAChunk : ServerAnswer
    data object RequestedBytesAfterARedirect : ServerAnswer
    data object InterimRepliesWithoutEnd : ServerAnswer
    data object WholeFile : ServerAnswer
    data class WholeFileAfter(val beforeReply: () -> Unit) : ServerAnswer
    data class ErrorPage(val pageBytes: Int) : ServerAnswer
    data class RangeOf(val firstByte: Int, val rangeBytes: Int) : ServerAnswer
    data class CutAfter(val sentBytes: Int) : ServerAnswer
    data class StandStillAfter(val sentBytes: Int) : ServerAnswer
    data class TooManyBytes(val extraBytes: Int) : ServerAnswer
    data class Status(val code: Int) : ServerAnswer
}

internal class TestFileServer(
    private val bytes: ByteArray,
    private val answer: ServerAnswer = ServerAnswer.RequestedBytes,
) : Closeable {
    private val closed = CountDownLatch(1)
    private val receivedRequests = CopyOnWriteArrayList<TestRequest>()
    private val serverSocket =
        ServerSocket(ANY_FREE_PORT, WAITING_CONNECTIONS, InetAddress.getByName("127.0.0.1"))

    val address = "http://127.0.0.1:${serverSocket.localPort}"
    val requests: List<TestRequest> get() = receivedRequests

    init {
        thread(isDaemon = true) { answerUntilClosed() }
    }

    override fun close() {
        closed.countDown()
        serverSocket.close()
    }

    private fun answerUntilClosed() {
        while (!serverSocket.isClosed) {
            nextConnection()?.use(::answer)
        }
    }

    private fun nextConnection(): Socket? = try {
        serverSocket.accept()
    } catch (_: SocketException) {
        null
    }

    private fun answer(connection: Socket) {
        val request = connection.readRequest()
        receivedRequests += request
        connection.getOutputStream().send(answer, request)
    }

    private fun OutputStream.send(answer: ServerAnswer, request: TestRequest) = when (answer) {
        ServerAnswer.RequestedBytes -> sendRequestedBytes(request.firstByte())

        is ServerAnswer.RequestedBytesCutAfter -> sendRequestedBytes(request.firstByte(), answer.sentBytes)

        ServerAnswer.RequestedBytesInAChunk -> sendRequestedBytesInAChunk(request.firstByte() ?: 0)

        ServerAnswer.RequestedBytesAfterARedirect ->
            if (request.path == MOVED_PATH) sendRequestedBytes(request.firstByte()) else sendRedirect()

        ServerAnswer.InterimRepliesWithoutEnd -> sendInterimReplies()

        ServerAnswer.WholeFile -> sendStartOfFile(bytes.size)

        is ServerAnswer.WholeFileAfter -> {
            answer.beforeReply()
            sendStartOfFile(bytes.size)
        }

        is ServerAnswer.ErrorPage -> sendErrorPage(answer.pageBytes)

        is ServerAnswer.RangeOf -> sendRange(answer.firstByte, answer.rangeBytes)

        is ServerAnswer.CutAfter -> sendStartOfFile(answer.sentBytes)

        is ServerAnswer.StandStillAfter -> {
            sendStartOfFile(answer.sentBytes)
            closed.await()
        }

        is ServerAnswer.TooManyBytes -> sendFileAndMore(answer.extraBytes)

        is ServerAnswer.Status -> sendHead("${answer.code} Status", bodySize = 0)
    }

    private fun Socket.readRequest(): TestRequest {
        val reader = getInputStream().bufferedReader()
        val path = reader.readLine().split(" ")[1]
        val headerLines = generateSequence { reader.readLine() }.takeWhile { it.isNotEmpty() }
        return TestRequest(path, headerLines.associate { it.substringBefore(": ") to it.substringAfter(": ") })
    }

    private fun TestRequest.firstByte(): Int? = headers["Range"]?.removeSurrounding("bytes=", "-")?.toInt()

    private fun OutputStream.sendRequestedBytes(firstByte: Int?) =
        if (firstByte == null) sendStartOfFile(bytes.size) else sendRange(firstByte, bytes.size - firstByte)

    private fun OutputStream.sendRequestedBytes(firstByte: Int?, sentBytes: Int) =
        if (firstByte == null) sendStartOfFile(sentBytes) else sendRange(firstByte, bytes.size - firstByte, sentBytes)

    private fun OutputStream.sendStartOfFile(sentBytes: Int) {
        sendHead("200 OK", bodySize = bytes.size)
        write(bytes, 0, sentBytes)
    }

    private fun OutputStream.sendErrorPage(pageBytes: Int) {
        sendHead("200 OK", bodySize = pageBytes)
        write(ByteArray(pageBytes))
    }

    private fun OutputStream.sendFileAndMore(extraBytes: Int) {
        sendHead("200 OK", bodySize = bytes.size + extraBytes)
        write(bytes + ByteArray(extraBytes))
    }

    private fun OutputStream.sendRange(firstByte: Int, rangeBytes: Int, sentBytes: Int = rangeBytes) {
        val range = "Content-Range: bytes $firstByte-${firstByte + rangeBytes - 1}/${bytes.size}"
        sendHead("206 Partial Content", bodySize = rangeBytes, range)
        write(bytes, firstByte, sentBytes)
    }

    private fun OutputStream.sendRequestedBytesInAChunk(firstByte: Int) {
        val chunk = bytes.copyOfRange(firstByte, bytes.size)
        val status = if (firstByte == 0) "200 OK" else "206 Partial Content"
        val range = "Content-Range: bytes $firstByte-${bytes.lastIndex}/${bytes.size}"
        sendHead(status, bodySize = chunk.size, range, "Transfer-Encoding: chunked")
        write("${chunk.size.toString(radix = 16)};padding\r\n".toByteArray() + chunk + "\r\n0\r\n\r\n".toByteArray())
    }

    private fun OutputStream.sendRedirect() = sendHead("302 Found", bodySize = 0, "Location: $MOVED_PATH")

    private fun OutputStream.sendInterimReplies() = try {
        while (!closed.await(MILLIS_BETWEEN_INTERIM_REPLIES, TimeUnit.MILLISECONDS)) {
            write("HTTP/1.1 100 Continue\r\n\r\n".toByteArray())
        }
    } catch (_: SocketException) {
        Unit
    }

    private fun OutputStream.sendHead(status: String, bodySize: Int, vararg extraHeaders: String) {
        val head = listOf("HTTP/1.1 $status", "Content-Length: $bodySize", "Connection: close", *extraHeaders)
        write(head.joinToString(separator = "\r\n", postfix = "\r\n\r\n").toByteArray())
    }
}
