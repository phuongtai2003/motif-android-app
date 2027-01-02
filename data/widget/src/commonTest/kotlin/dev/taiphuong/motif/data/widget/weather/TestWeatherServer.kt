package dev.taiphuong.motif.data.widget.weather

import dev.taiphuong.motif.data.widget.ioDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val END_OF_HEAD = "\r\n\r\n"

internal data class TestRequest(val path: String, val headers: Map<String, String>)

internal class TestWeatherServer(
    private val answer: suspend TestConnection.(TestRequest) -> Unit,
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
            connection.use { answerRequest(it) }
        }
    }

    private suspend fun answerRequest(connection: TestConnection) {
        val request = connection.readRequest() ?: return
        receivedRequests.update { it + request }
        connection.answer(request)
    }

    private fun TestConnection.readRequest(): TestRequest? {
        var head = ""
        while (!head.endsWith(END_OF_HEAD)) head += receive()?.decodeToString() ?: return null
        val lines = head.removeSuffix(END_OF_HEAD).split("\r\n")
        val headers = lines.drop(1).associate { it.substringBefore(": ") to it.substringAfter(": ") }
        return TestRequest(path = lines.first().split(" ")[1], headers = headers)
    }
}

internal fun TestConnection.sendHead(status: String, vararg headers: String) {
    val head = listOf("HTTP/1.1 $status", "Connection: close", *headers)
    send(head.joinToString(separator = "\r\n", postfix = END_OF_HEAD).encodeToByteArray())
}

internal fun TestConnection.sendAnswer(body: String, status: String = "200 OK", vararg headers: String) {
    val bytes = body.encodeToByteArray()
    sendHead(status, "Content-Length: ${bytes.size}", *headers)
    send(bytes)
}
