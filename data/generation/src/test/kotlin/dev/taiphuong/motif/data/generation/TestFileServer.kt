package dev.taiphuong.motif.data.generation

import java.io.Closeable
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

private const val ANY_FREE_PORT = 0
private const val WAITING_CONNECTIONS = 1

internal data class TestRequest(val path: String, val headers: Map<String, String>)

internal class TestFileServer(private val bytes: ByteArray, private val ignoresRange: Boolean = false) : Closeable {
    private val receivedRequests = CopyOnWriteArrayList<TestRequest>()
    private val serverSocket =
        ServerSocket(ANY_FREE_PORT, WAITING_CONNECTIONS, InetAddress.getByName("127.0.0.1"))

    val address = "http://127.0.0.1:${serverSocket.localPort}"
    val requests: List<TestRequest> get() = receivedRequests

    init {
        thread(isDaemon = true) { answerUntilClosed() }
    }

    override fun close() = serverSocket.close()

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
        val firstByte = request.firstByte().takeUnless { ignoresRange }
        val output = connection.getOutputStream()
        if (firstByte == null) output.sendWholeFile() else output.sendRangeFrom(firstByte)
    }

    private fun Socket.readRequest(): TestRequest {
        val reader = getInputStream().bufferedReader()
        val path = reader.readLine().split(" ")[1]
        val headerLines = generateSequence { reader.readLine() }.takeWhile { it.isNotEmpty() }
        return TestRequest(path, headerLines.associate { it.substringBefore(": ") to it.substringAfter(": ") })
    }

    private fun TestRequest.firstByte(): Int? = headers["Range"]?.removeSurrounding("bytes=", "-")?.toInt()

    private fun OutputStream.sendWholeFile() = send("200 OK", bytes)

    private fun OutputStream.sendRangeFrom(firstByte: Int) = send(
        "206 Partial Content",
        bytes.copyOfRange(firstByte, bytes.size),
        "Content-Range: bytes $firstByte-${bytes.lastIndex}/${bytes.size}",
    )

    private fun OutputStream.send(status: String, body: ByteArray, vararg extraHeaders: String) {
        val head = listOf("HTTP/1.1 $status", "Content-Length: ${body.size}", "Connection: close", *extraHeaders)
        write(head.joinToString(separator = "\r\n", postfix = "\r\n\r\n").toByteArray())
        write(body)
        flush()
    }
}
