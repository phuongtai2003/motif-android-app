package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.ioDispatcher
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MOVED_PATH = "/moved"
private const val END_OF_HEAD = "\r\n\r\n"
private val TIME_BETWEEN_INTERIM_REPLIES = 10.milliseconds

internal data class TestRequest(val path: String, val headers: Map<String, String>)

internal sealed interface ServerAnswer {
    data object RequestedBytes : ServerAnswer
    data class RequestedBytesCutAfter(val sentBytes: Int) : ServerAnswer
    data class RequestedBytesInTwoParts(val firstPart: Int, val beforeSecondPart: suspend () -> Unit) : ServerAnswer
    data object RequestedBytesInAChunk : ServerAnswer
    data object RequestedBytesAfterARedirect : ServerAnswer
    data class RedirectTo(val address: String) : ServerAnswer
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
) : AutoCloseable {
    private val receivedRequests = MutableStateFlow(emptyList<TestRequest>())
    private val serverSocket = openTestServerSocket()
    private val scope = CoroutineScope(ioDispatcher)

    val address = "http://127.0.0.1:${serverSocket.port}"
    val requests: List<TestRequest> get() = receivedRequests.value

    init {
        scope.launch { answerUntilClosed() }
    }

    override fun close() {
        scope.cancel()
        serverSocket.close()
    }

    private suspend fun answerUntilClosed() {
        while (true) {
            val connection = serverSocket.accept() ?: return
            connection.use { answer(it) }
        }
    }

    private suspend fun answer(connection: TestConnection) {
        val request = connection.readRequest() ?: return
        receivedRequests.update { it + request }
        connection.send(answer, request)
    }

    private suspend fun TestConnection.send(answer: ServerAnswer, request: TestRequest) = when (answer) {
        ServerAnswer.RequestedBytes -> sendRequestedBytes(request.firstByte())

        is ServerAnswer.RequestedBytesCutAfter -> sendRequestedBytes(request.firstByte(), answer.sentBytes)

        is ServerAnswer.RequestedBytesInTwoParts -> {
            sendRequestedBytes(request.firstByte(), answer.firstPart)
            answer.beforeSecondPart()
            send(bytes.copyOfRange((request.firstByte() ?: 0) + answer.firstPart, bytes.size))
        }

        ServerAnswer.RequestedBytesInAChunk -> sendRequestedBytesInAChunk(request.firstByte() ?: 0)

        ServerAnswer.RequestedBytesAfterARedirect ->
            if (request.path == MOVED_PATH) sendRequestedBytes(request.firstByte()) else sendRedirect(MOVED_PATH)

        is ServerAnswer.RedirectTo -> sendRedirect(answer.address)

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
            awaitCancellation()
        }

        is ServerAnswer.TooManyBytes -> sendFileAndMore(answer.extraBytes)

        is ServerAnswer.Status -> sendHead("${answer.code} Status", bodySize = 0)
    }

    private fun TestConnection.readRequest(): TestRequest? {
        var head = ""
        while (!head.endsWith(END_OF_HEAD)) head += receive()?.decodeToString() ?: return null
        val lines = head.removeSuffix(END_OF_HEAD).split("\r\n")
        val headers = lines.drop(1).associate { it.substringBefore(": ") to it.substringAfter(": ") }
        return TestRequest(path = lines.first().split(" ")[1], headers = headers)
    }

    private fun TestRequest.firstByte(): Int? = headers["Range"]?.removeSurrounding("bytes=", "-")?.toInt()

    private fun TestConnection.sendRequestedBytes(firstByte: Int?) =
        if (firstByte == null) sendStartOfFile(bytes.size) else sendRange(firstByte, bytes.size - firstByte)

    private fun TestConnection.sendRequestedBytes(firstByte: Int?, sentBytes: Int) =
        if (firstByte == null) sendStartOfFile(sentBytes) else sendRange(firstByte, bytes.size - firstByte, sentBytes)

    private fun TestConnection.sendStartOfFile(sentBytes: Int) {
        sendHead("200 OK", bodySize = bytes.size)
        send(bytes.copyOf(sentBytes))
    }

    private fun TestConnection.sendErrorPage(pageBytes: Int) {
        sendHead("200 OK", bodySize = pageBytes)
        send(ByteArray(pageBytes))
    }

    private fun TestConnection.sendFileAndMore(extraBytes: Int) {
        sendHead("200 OK", bodySize = bytes.size + extraBytes)
        send(bytes + ByteArray(extraBytes))
    }

    private fun TestConnection.sendRange(firstByte: Int, rangeBytes: Int, sentBytes: Int = rangeBytes) {
        val range = "Content-Range: bytes $firstByte-${firstByte + rangeBytes - 1}/${bytes.size}"
        sendHead("206 Partial Content", bodySize = rangeBytes, range)
        send(bytes.copyOfRange(firstByte, firstByte + sentBytes))
    }

    private fun TestConnection.sendRequestedBytesInAChunk(firstByte: Int) {
        val chunk = bytes.copyOfRange(firstByte, bytes.size)
        val status = if (firstByte == 0) "200 OK" else "206 Partial Content"
        val range = "Content-Range: bytes $firstByte-${bytes.lastIndex}/${bytes.size}"
        sendHead(status, bodySize = chunk.size, range, "Transfer-Encoding: chunked")
        send("${chunk.size.toString(radix = 16)};padding\r\n".encodeToByteArray() + chunk)
        send("\r\n0\r\n\r\n".encodeToByteArray())
    }

    private fun TestConnection.sendRedirect(address: String) =
        sendHead("302 Found", bodySize = 0, "Location: $address")

    private suspend fun TestConnection.sendInterimReplies() {
        while (true) {
            delay(TIME_BETWEEN_INTERIM_REPLIES)
            send("HTTP/1.1 100 Continue\r\n\r\n".encodeToByteArray())
        }
    }

    private fun TestConnection.sendHead(status: String, bodySize: Int, vararg extraHeaders: String) {
        val head = listOf("HTTP/1.1 $status", "Content-Length: $bodySize", "Connection: close", *extraHeaders)
        send(head.joinToString(separator = "\r\n", postfix = END_OF_HEAD).encodeToByteArray())
    }
}
