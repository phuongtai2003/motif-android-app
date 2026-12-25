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
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private const val HUGGING_FACE_ADDRESS = "https://huggingface.co"
private const val BLOCK_BYTES = 64 * 1024
private val CONNECT_TIMEOUT = 30.seconds
private val READ_TIMEOUT = 60.seconds
private val PROGRESS_INTERVAL = 1.seconds

internal sealed interface TransferResult {
    data object Complete : TransferResult
    data object Interrupted : TransferResult
    data object Refused : TransferResult
    data object ServerError : TransferResult
}

internal class ModelTransfer(
    private val baseAddress: String,
    private val connectTimeout: Duration = CONNECT_TIMEOUT,
    private val readTimeout: Duration = READ_TIMEOUT,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) {
    @Inject
    constructor() : this(HUGGING_FACE_ADDRESS)

    suspend fun download(
        info: ModelInfo,
        partialFile: File,
        onProgress: suspend (savedBytes: Long) -> Unit,
    ): TransferResult = withContext(Dispatchers.IO) {
        if (partialFile.hasAllBytesOf(info)) return@withContext TransferResult.Complete
        try {
            loadMissingBytes(info, partialFile, onProgress)
        } catch (_: IOException) {
            TransferResult.Interrupted
        }
    }

    private suspend fun loadMissingBytes(
        info: ModelInfo,
        partialFile: File,
        onProgress: suspend (savedBytes: Long) -> Unit,
    ): TransferResult {
        val savedBytes = partialFile.length()
        val connection = openConnection(info, savedBytes)
        try {
            when {
                connection.sendsWholeFile() ->
                    connection.saveTo(partialFile.outputStream(), TransferProgress(0, timeSource, onProgress))

                connection.sendsRangeFrom(savedBytes) ->
                    connection.saveTo(partialFile.appendStream(), TransferProgress(savedBytes, timeSource, onProgress))

                connection.refusesAccess() -> return TransferResult.Refused

                else -> return TransferResult.ServerError
            }
            return if (partialFile.hasAllBytesOf(info)) TransferResult.Complete else TransferResult.Interrupted
        } finally {
            connection.disconnect()
        }
    }

    private fun openConnection(info: ModelInfo, savedBytes: Long): HttpURLConnection {
        val connection = URI(addressOf(info)).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = connectTimeout.inWholeMilliseconds.toInt()
        connection.readTimeout = readTimeout.inWholeMilliseconds.toInt()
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
    private val onProgress: suspend (savedBytes: Long) -> Unit,
) {
    private var lastReport = timeSource.markNow()

    suspend fun add(newBytes: Int) {
        savedBytes += newBytes
        if (lastReport.elapsedNow() >= PROGRESS_INTERVAL) report()
    }

    suspend fun report() {
        onProgress(savedBytes)
        lastReport = timeSource.markNow()
    }
}

private fun HttpURLConnection.sendsWholeFile() = responseCode == HttpURLConnection.HTTP_OK

private fun HttpURLConnection.sendsRangeFrom(firstByte: Long) = responseCode == HttpURLConnection.HTTP_PARTIAL &&
    getHeaderField("Content-Range").orEmpty().startsWith("bytes $firstByte-")

private fun HttpURLConnection.refusesAccess() =
    responseCode == HttpURLConnection.HTTP_UNAUTHORIZED || responseCode == HttpURLConnection.HTTP_FORBIDDEN

private suspend fun HttpURLConnection.saveTo(output: OutputStream, progress: TransferProgress) {
    output.use { file ->
        inputStream.use { reply -> reply.copyBlocksTo(file, progress) }
    }
    progress.report()
}

private suspend fun InputStream.copyBlocksTo(output: OutputStream, progress: TransferProgress) {
    val block = ByteArray(BLOCK_BYTES)
    var readBytes = read(block)
    while (readBytes >= 0) {
        currentCoroutineContext().ensureActive()
        output.write(block, 0, readBytes)
        progress.add(readBytes)
        readBytes = read(block)
    }
}

private fun File.appendStream() = FileOutputStream(this, true)

private fun File.hasAllBytesOf(info: ModelInfo) = length() >= info.sizeBytes
