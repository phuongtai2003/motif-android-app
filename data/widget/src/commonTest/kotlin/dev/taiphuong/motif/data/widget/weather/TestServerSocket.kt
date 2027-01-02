package dev.taiphuong.motif.data.widget.weather

internal interface TestServerSocket : AutoCloseable {
    val port: Int

    fun accept(): TestConnection?
}

internal interface TestConnection : AutoCloseable {
    fun receive(): ByteArray?

    fun send(bytes: ByteArray): Boolean
}

internal expect fun openTestServerSocket(): TestServerSocket
