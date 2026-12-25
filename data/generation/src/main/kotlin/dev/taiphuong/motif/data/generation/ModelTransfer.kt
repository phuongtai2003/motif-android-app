package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URI
import javax.inject.Inject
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

private const val HUGGING_FACE_ADDRESS = "https://huggingface.co"
private const val USER_AGENT = "Motif"
private const val BLOCK_BYTES = 64 * 1024
private val CONNECT_TIMEOUT = 30.seconds
private val READ_TIMEOUT = 60.seconds
private val REPLY_TIMEOUT = 30.seconds
private val DISCONNECT_INTERVAL = 100.milliseconds
private val PROGRESS_INTERVAL = 1.seconds

internal sealed interface TransferResult {
    data object Complete : TransferResult
    data object Interrupted : TransferResult
    data object Refused : TransferResult
    data object ServerError : TransferResult
}

internal fun interface TransferListener {
    suspend fun onProgress(savedBytes: Long)
    fun onReceived(newBytes: Int) = Unit
}

internal class ModelTransfer(
    private val baseAddress: String,
    private val connectTimeout: Duration = CONNECT_TIMEOUT,
    private val readTimeout: Duration = READ_TIMEOUT,
    private val replyTimeout: Duration = REPLY_TIMEOUT,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) {
    @Inject
    constructor() : this(HUGGING_FACE_ADDRESS)

    suspend fun download(
        info: ModelInfo,
        partialFile: File,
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
        partialFile: File,
        listener: TransferListener,
    ): TransferResult {
        val savedBytes = partialFile.length()
        val missingBytes = info.sizeBytes - savedBytes
        val connection = openConnection(info, savedBytes)
        try {
            connection.awaitReply() ?: return TransferResult.Interrupted
            val firstByte = when {
                connection.sendsWholeFile(info.sizeBytes) -> 0
                connection.sendsRange(savedBytes, missingBytes) -> savedBytes
                connection.refusesAccess() -> return TransferResult.Refused
                else -> return TransferResult.ServerError
            }
            currentCoroutineContext().ensureActive()
            val output = FileOutputStream(partialFile, firstByte > 0)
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
        val connection = URI(addressOf(info)).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = connectTimeout.inWholeMilliseconds.toInt()
        connection.readTimeout = readTimeout.inWholeMilliseconds.toInt()
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Accept-Encoding", "identity")
        if (savedBytes > 0) connection.setRequestProperty("Range", "bytes=$savedBytes-")
        return connection
    }

    private fun addressOf(info: ModelInfo) =
        "$baseAddress/${info.repository}/resolve/${info.revision}/${info.fileName}?download=true"
}

private class TransferProgress(
    private var savedBytes: Long,
    private val timeSource: TimeSource,
    private val listener: TransferListener,
) {
    private var lastReport = timeSource.markNow()

    fun receive(newBytes: Int) = listener.onReceived(newBytes)

    suspend fun add(newBytes: Int) {
        savedBytes += newBytes
        if (lastReport.elapsedNow() >= PROGRESS_INTERVAL) report()
    }

    suspend fun report() {
        listener.onProgress(savedBytes)
        lastReport = timeSource.markNow()
    }
}

private suspend fun <T> HttpURLConnection.disconnectOnCancel(read: suspend HttpURLConnection.() -> T): T =
    coroutineScope {
        val reading = async { read() }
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

private fun HttpURLConnection.sendsWholeFile(fileBytes: Long) =
    responseCode == HttpURLConnection.HTTP_OK && sendsExactly(fileBytes)

private fun HttpURLConnection.sendsRange(firstByte: Long, rangeBytes: Long) =
    responseCode == HttpURLConnection.HTTP_PARTIAL &&
        sendsExactly(rangeBytes) &&
        getHeaderField("Content-Range").orEmpty().startsWith("bytes $firstByte-")

private fun HttpURLConnection.sendsExactly(bytes: Long) =
    contentLengthLong == bytes && getHeaderField("Transfer-Encoding") == null

private fun HttpURLConnection.refusesAccess() =
    responseCode == HttpURLConnection.HTTP_UNAUTHORIZED || responseCode == HttpURLConnection.HTTP_FORBIDDEN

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

private fun File.hasAllBytesOf(info: ModelInfo) = length() >= info.sizeBytes
