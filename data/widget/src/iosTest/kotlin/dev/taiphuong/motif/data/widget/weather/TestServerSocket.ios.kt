package dev.taiphuong.motif.data.widget.weather

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.refTo
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.value
import platform.posix.AF_INET
import platform.posix.SOCK_STREAM
import platform.posix.SOL_SOCKET
import platform.posix.SO_NOSIGPIPE
import platform.posix.accept
import platform.posix.bind
import platform.posix.close
import platform.posix.getsockname
import platform.posix.listen
import platform.posix.recv
import platform.posix.send
import platform.posix.setsockopt
import platform.posix.sockaddr_in
import platform.posix.socket
import platform.posix.socklen_tVar

private const val WAITING_CONNECTIONS = 1
private const val BLOCK_BYTES = 8 * 1024
private const val LOCALHOST_IN_NETWORK_ORDER = 0x0100007Fu

internal actual fun openTestServerSocket(): TestServerSocket = PosixServerSocket()

@OptIn(ExperimentalForeignApi::class)
private class PosixServerSocket : TestServerSocket {
    private val listeningSocket = socket(AF_INET, SOCK_STREAM, 0)

    override val port = listenOnAFreePort()

    override fun accept(): TestConnection? {
        val connection = accept(listeningSocket, null, null)
        return if (connection < 0) null else PosixConnection(connection)
    }

    override fun close() {
        close(listeningSocket)
    }

    private fun listenOnAFreePort(): Int = memScoped {
        val address = alloc<sockaddr_in>()
        val addressBytes = alloc<socklen_tVar>()
        addressBytes.value = sizeOf<sockaddr_in>().convert()
        address.sin_family = AF_INET.convert()
        address.sin_addr.s_addr = LOCALHOST_IN_NETWORK_ORDER
        check(bind(listeningSocket, address.ptr.reinterpret(), addressBytes.value) == 0)
        check(listen(listeningSocket, WAITING_CONNECTIONS) == 0)
        check(getsockname(listeningSocket, address.ptr.reinterpret(), addressBytes.ptr) == 0)
        address.sin_port.toInt().fromNetworkOrder()
    }
}

@OptIn(ExperimentalForeignApi::class)
private class PosixConnection(private val socket: Int) : TestConnection {
    init {
        memScoped {
            val on = alloc<IntVar>().apply { value = 1 }
            setsockopt(socket, SOL_SOCKET, SO_NOSIGPIPE, on.ptr, sizeOf<IntVar>().convert())
        }
    }

    override fun receive(): ByteArray? {
        val block = ByteArray(BLOCK_BYTES)
        val readBytes = recv(socket, block.refTo(0), block.size.convert(), 0).toInt()
        return if (readBytes > 0) block.copyOf(readBytes) else null
    }

    override fun send(bytes: ByteArray): Boolean {
        var sentBytes = 0
        while (sentBytes < bytes.size) {
            val newBytes = send(socket, bytes.refTo(sentBytes), (bytes.size - sentBytes).convert(), 0).toInt()
            if (newBytes <= 0) return false
            sentBytes += newBytes
        }
        return true
    }

    override fun close() {
        close(socket)
    }
}

private fun Int.fromNetworkOrder() = (this and 0xFF shl 8) or (this shr 8)
