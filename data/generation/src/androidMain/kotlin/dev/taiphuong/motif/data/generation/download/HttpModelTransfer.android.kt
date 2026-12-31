package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.storage.sizeInBytes
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URI
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okio.Path

private const val BLOCK_BYTES = 64 * 1024
private val CONNECT_TIMEOUT = 30.seconds
private val DISCONNECT_INTERVAL = 100.milliseconds

internal class HttpModelTransfer(
    private val baseAddress: String,
    private val connectTimeout: Duration = CONNECT_TIMEOUT,
    private val readTimeout: Duration = READ_TIMEOUT,
    private val replyTimeout: Duration = REPLY_TIMEOUT,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ModelTransfer {
    constructor() : this(HUGGING_FACE_ADDRESS)

    override suspend fun download(
        info: ModelInfo,
        partialFile: Path,
        listener: TransferListener,
    ): TransferResult = withContext(Dispatchers.IO) {
        if (partialFile.hasAllBytesOf(info)) return@withContext TransferResult.Complete
        try {
            loadMissingBytes(info, partialFile, listener)
        } catch (_: IOException) {
            TransferResult.Interrupted
        }
    }

    private suspend fun loadMissingBytes(
        info: ModelInfo,
        partialFile: Path,
        listener: TransferListener,
    ): TransferResult {
        val savedBytes = partialFile.sizeInBytes()
        val connection = openConnection(info, savedBytes)
        try {
            connection.awaitReply() ?: return TransferResult.Interrupted
            val firstByte = when (val start = connection.replyHead().startFor(info, savedBytes)) {
                is ReplyStart.FromByte -> start.firstByte
                ReplyStart.Refused -> return TransferResult.Refused
                ReplyStart.ServerError -> return TransferResult.ServerError
            }
            currentCoroutineContext().ensureActive()
            val output = FileOutputStream(partialFile.toFile(), firstByte > 0)
            val progress = TransferProgress(firstByte, timeSource, listener)
            connection.disconnectOnCancel { saveTo(output, info.sizeBytes - firstByte, progress) }
            return if (partialFile.hasAllBytesOf(info)) TransferResult.Complete else TransferResult.Interrupted
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun HttpURLConnection.awaitReply(): Int? =
        withTimeoutOrNull(replyTimeout) { disconnectOnCancel { responseCode } }

    private fun openConnection(info: ModelInfo, savedBytes: Long): HttpURLConnection {
        val connection = URI(downloadAddressOf(info, baseAddress)).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = connectTimeout.inWholeMilliseconds.toInt()
        connection.readTimeout = readTimeout.inWholeMilliseconds.toInt()
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Accept-Encoding", "identity")
        if (savedBytes > 0) connection.setRequestProperty("Range", "bytes=$savedBytes-")
        return connection
    }
}

private suspend fun <T> HttpURLConnection.disconnectOnCancel(read: suspend HttpURLConnection.() -> T): T =
    coroutineScope {
        val reading = async {
            try {
                read()
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                throw e
            }
        }
        try {
            reading.await()
        } finally {
            withContext(NonCancellable) { disconnectUntilEnded(reading) }
        }
    }

private suspend fun HttpURLConnection.disconnectUntilEnded(reading: Job) {
    while (!reading.isCompleted) {
        disconnect()
        withTimeoutOrNull(DISCONNECT_INTERVAL) { reading.join() }
    }
}

private fun HttpURLConnection.replyHead() = ReplyHead(
    status = responseCode,
    contentLength = contentLengthLong,
    contentRange = getHeaderField("Content-Range"),
    hasTransferEncoding = getHeaderField("Transfer-Encoding") != null,
)

private suspend fun HttpURLConnection.saveTo(output: OutputStream, missingBytes: Long, progress: TransferProgress) {
    output.use { file ->
        inputStream.use { reply -> reply.copyBlocksTo(file, missingBytes, progress) }
    }
    progress.report()
}

private suspend fun InputStream.copyBlocksTo(output: OutputStream, missingBytes: Long, progress: TransferProgress) {
    val block = ByteArray(BLOCK_BYTES)
    var remainingBytes = missingBytes
    while (remainingBytes > 0) {
        val readBytes = read(block, 0, minOf(remainingBytes, BLOCK_BYTES.toLong()).toInt())
        if (readBytes < 0) return
        progress.receive(readBytes)
        currentCoroutineContext().ensureActive()
        output.write(block, 0, readBytes)
        progress.add(readBytes)
        remainingBytes -= readBytes
    }
}
