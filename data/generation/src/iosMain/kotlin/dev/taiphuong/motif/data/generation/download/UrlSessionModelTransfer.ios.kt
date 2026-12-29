package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.data.generation.storage.sizeInBytes
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.DurationUnit
import kotlin.time.TimeSource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okio.Buffer
import okio.ByteString
import okio.ByteString.Companion.toByteString
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.Sink
import okio.use
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSURL
import platform.Foundation.NSURLErrorCallIsActive
import platform.Foundation.NSURLErrorDataNotAllowed
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorInternationalRoamingOff
import platform.Foundation.NSURLErrorNetworkUnavailableReasonKey
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLRequest
import platform.Foundation.NSURLResponse
import platform.Foundation.NSURLSession
import platform.Foundation.NSURLSessionConfiguration
import platform.Foundation.NSURLSessionDataDelegateProtocol
import platform.Foundation.NSURLSessionDataTask
import platform.Foundation.NSURLSessionResponseAllow
import platform.Foundation.NSURLSessionResponseDisposition
import platform.Foundation.NSURLSessionTask
import platform.Foundation.setValue
import platform.darwin.NSObject

private const val ACCEPTED_LANGUAGE = "en"
private val LONGER_THAN_OUR_TIMEOUTS = 1.hours
private val NO_NETWORK_ERRORS = setOf(
    NSURLErrorNotConnectedToInternet,
    NSURLErrorDataNotAllowed,
    NSURLErrorInternationalRoamingOff,
    NSURLErrorCallIsActive,
)

internal class UrlSessionModelTransfer(
    private val baseAddress: String = HUGGING_FACE_ADDRESS,
    private val readTimeout: Duration = READ_TIMEOUT,
    private val replyTimeout: Duration = REPLY_TIMEOUT,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : ModelTransfer {
    override suspend fun download(
        info: ModelInfo,
        partialFile: Path,
        listener: TransferListener,
    ): TransferResult = withContext(ioDispatcher) {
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
        val events = Channel<SessionEvent>()
        val session = NSURLSession.sessionWithConfiguration(
            configuration = wifiOnlyConfiguration(),
            delegate = SessionDelegate(events),
            delegateQueue = null,
        )
        try {
            session.dataTaskWithRequest(requestFor(info, savedBytes)).resume()
            val reply = when (val event = events.nextEvent(replyTimeout)) {
                is SessionEvent.Reply -> event.head
                is SessionEvent.Block -> return TransferResult.Interrupted
                is SessionEvent.End -> return event.result
            }
            val firstByte = when (val start = reply.startFor(info, savedBytes)) {
                is ReplyStart.FromByte -> start.firstByte
                ReplyStart.Refused -> return TransferResult.Refused
                ReplyStart.ServerError -> return TransferResult.ServerError
            }
            currentCoroutineContext().ensureActive()
            val progress = TransferProgress(firstByte, timeSource, listener)
            val result = partialFile.openAt(firstByte).use { file ->
                events.saveBlocksTo(file, info.sizeBytes - firstByte, progress)
            }
            progress.report()
            return result
        } finally {
            session.invalidateAndCancel()
            events.cancel()
        }
    }

    private suspend fun ReceiveChannel<SessionEvent>.saveBlocksTo(
        file: Sink,
        missingBytes: Long,
        progress: TransferProgress,
    ): TransferResult {
        var remainingBytes = missingBytes
        while (remainingBytes > 0) {
            val block = when (val event = nextEvent(readTimeout)) {
                is SessionEvent.Block -> event.bytes
                is SessionEvent.Reply -> return TransferResult.Interrupted
                is SessionEvent.End -> return event.result
            }
            val newBytes = minOf(remainingBytes, block.size.toLong()).toInt()
            progress.receive(newBytes)
            currentCoroutineContext().ensureActive()
            file.write(Buffer().write(block, 0, newBytes), newBytes.toLong())
            progress.add(newBytes)
            remainingBytes -= newBytes
        }
        return TransferResult.Complete
    }

    private fun requestFor(info: ModelInfo, savedBytes: Long): NSURLRequest {
        val request = NSMutableURLRequest(uRL = NSURL(string = downloadAddressOf(info, baseAddress)))
        request.setValue(USER_AGENT, forHTTPHeaderField = "User-Agent")
        request.setValue("identity", forHTTPHeaderField = "Accept-Encoding")
        request.setValue(ACCEPTED_LANGUAGE, forHTTPHeaderField = "Accept-Language")
        if (savedBytes > 0) request.setValue("bytes=$savedBytes-", forHTTPHeaderField = "Range")
        return request
    }
}

internal fun wifiOnlyConfiguration(): NSURLSessionConfiguration =
    NSURLSessionConfiguration.ephemeralSessionConfiguration.apply {
        allowsCellularAccess = false
        allowsExpensiveNetworkAccess = false
        waitsForConnectivity = false
        timeoutIntervalForRequest = LONGER_THAN_OUR_TIMEOUTS.toDouble(DurationUnit.SECONDS)
        HTTPCookieStorage = null
        URLCache = null
    }

internal fun transferResultOf(error: NSError?): TransferResult =
    if (error != null && error.saysNoNetwork()) TransferResult.NoNetwork else TransferResult.Interrupted

private fun NSError.saysNoNetwork() =
    domain == NSURLErrorDomain && (code in NO_NETWORK_ERRORS || NSURLErrorNetworkUnavailableReasonKey in userInfo)

private sealed interface SessionEvent {
    data class Reply(val head: ReplyHead) : SessionEvent
    data class Block(val bytes: ByteString) : SessionEvent
    data class End(val result: TransferResult) : SessionEvent
}

private class SessionDelegate(private val events: Channel<SessionEvent>) :
    NSObject(),
    NSURLSessionDataDelegateProtocol {
    override fun URLSession(
        session: NSURLSession,
        task: NSURLSessionTask,
        willPerformHTTPRedirection: NSHTTPURLResponse,
        newRequest: NSURLRequest,
        completionHandler: (NSURLRequest?) -> Unit,
    ) {
        val keepsProtocol = newRequest.URL?.scheme == willPerformHTTPRedirection.URL?.scheme
        completionHandler(newRequest.takeIf { keepsProtocol })
    }

    override fun URLSession(
        session: NSURLSession,
        dataTask: NSURLSessionDataTask,
        didReceiveResponse: NSURLResponse,
        completionHandler: (NSURLSessionResponseDisposition) -> Unit,
    ) {
        events.trySendBlocking(SessionEvent.Reply((didReceiveResponse as NSHTTPURLResponse).replyHead()))
        completionHandler(NSURLSessionResponseAllow)
    }

    override fun URLSession(session: NSURLSession, dataTask: NSURLSessionDataTask, didReceiveData: NSData) {
        events.trySendBlocking(SessionEvent.Block(didReceiveData.toByteString()))
    }

    override fun URLSession(session: NSURLSession, task: NSURLSessionTask, didCompleteWithError: NSError?) {
        events.trySendBlocking(SessionEvent.End(transferResultOf(didCompleteWithError)))
    }
}

private fun NSHTTPURLResponse.replyHead() = ReplyHead(
    status = statusCode.toInt(),
    contentLength = expectedContentLength,
    contentRange = valueForHTTPHeaderField("Content-Range"),
    hasTransferEncoding = valueForHTTPHeaderField("Transfer-Encoding") != null,
)

private fun Path.openAt(firstByte: Long): Sink =
    if (firstByte > 0) FileSystem.SYSTEM.appendingSink(this) else FileSystem.SYSTEM.sink(this)

private suspend fun ReceiveChannel<SessionEvent>.nextEvent(timeout: Duration): SessionEvent =
    withTimeoutOrNull(timeout) { receive() } ?: SessionEvent.End(TransferResult.Interrupted)
