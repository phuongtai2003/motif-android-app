package dev.taiphuong.motif.data.generation.download

internal interface TestServerSocket : AutoCloseable {
    val port: Int

    fun accept(): TestConnection?
}

internal interface TestConnection : AutoCloseable {
    fun receive(): ByteArray?

    fun send(bytes: ByteArray)
}

internal expect fun openTestServerSocket(): TestServerSocket
