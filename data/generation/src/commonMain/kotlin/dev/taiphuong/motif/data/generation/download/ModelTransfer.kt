package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.storage.sizeInBytes
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import okio.Path

internal const val HUGGING_FACE_ADDRESS = "https://huggingface.co"
internal const val USER_AGENT = "Motif"
internal val READ_TIMEOUT = 60.seconds
internal val REPLY_TIMEOUT = 30.seconds
private const val HTTP_OK = 200
private const val HTTP_PARTIAL = 206
private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_FORBIDDEN = 403
private val PROGRESS_INTERVAL = 1.seconds

internal interface ModelTransfer {
    suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener): TransferResult
}

internal sealed interface TransferResult {
    data object Complete : TransferResult
    data object Interrupted : TransferResult
    data object NoNetwork : TransferResult
    data object Refused : TransferResult
    data object ServerError : TransferResult
}

internal fun interface TransferListener {
    suspend fun onProgress(savedBytes: Long)
    fun onReceived(newBytes: Int) = Unit
}

internal data class ReplyHead(
    val status: Int,
    val contentLength: Long,
    val contentRange: String?,
    val hasTransferEncoding: Boolean,
)

internal sealed interface ReplyStart {
    data class FromByte(val firstByte: Long) : ReplyStart
    data object Refused : ReplyStart
    data object ServerError : ReplyStart
}

internal fun ReplyHead.startFor(info: ModelInfo, savedBytes: Long): ReplyStart = when {
    sendsWholeFile(info.sizeBytes) -> ReplyStart.FromByte(0)
    sendsRange(savedBytes, info.sizeBytes - savedBytes) -> ReplyStart.FromByte(savedBytes)
    refusesAccess() -> ReplyStart.Refused
    else -> ReplyStart.ServerError
}

private fun ReplyHead.sendsWholeFile(fileBytes: Long) = status == HTTP_OK && sendsExactly(fileBytes)

private fun ReplyHead.sendsRange(firstByte: Long, rangeBytes: Long) =
    status == HTTP_PARTIAL &&
        sendsExactly(rangeBytes) &&
        contentRange.orEmpty().startsWith("bytes $firstByte-")

private fun ReplyHead.sendsExactly(bytes: Long) = contentLength == bytes && !hasTransferEncoding

private fun ReplyHead.refusesAccess() = status == HTTP_UNAUTHORIZED || status == HTTP_FORBIDDEN

internal class TransferProgress(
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

internal fun downloadAddressOf(info: ModelInfo, baseAddress: String) =
    "$baseAddress/${info.repository}/resolve/${info.revision}/${info.fileName}?download=true"

internal fun Path.hasAllBytesOf(info: ModelInfo) = sizeInBytes() >= info.sizeBytes
