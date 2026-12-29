package dev.taiphuong.motif.data.generation.download

import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException

private const val ANY_FREE_PORT = 0
private const val WAITING_CONNECTIONS = 1
private const val BLOCK_BYTES = 8 * 1024

internal actual fun openTestServerSocket(): TestServerSocket = JavaServerSocket()

private class JavaServerSocket : TestServerSocket {
    private val serverSocket =
        ServerSocket(ANY_FREE_PORT, WAITING_CONNECTIONS, InetAddress.getByName("127.0.0.1"))

    override val port = serverSocket.localPort

    override fun accept(): TestConnection? = try {
        JavaConnection(serverSocket.accept())
    } catch (_: SocketException) {
        null
    }

    override fun close() = serverSocket.close()
}

private class JavaConnection(private val socket: Socket) : TestConnection {
    override fun receive(): ByteArray? {
        val block = ByteArray(BLOCK_BYTES)
        val readBytes = socket.getInputStream().read(block)
        return if (readBytes > 0) block.copyOf(readBytes) else null
    }

    override fun send(bytes: ByteArray) = try {
        socket.getOutputStream().write(bytes)
    } catch (_: SocketException) {
        Unit
    }

    override fun close() = socket.close()
}
