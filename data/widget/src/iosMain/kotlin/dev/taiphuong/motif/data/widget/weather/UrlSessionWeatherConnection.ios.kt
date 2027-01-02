package dev.taiphuong.motif.data.widget.weather

import kotlin.coroutines.resume
import kotlin.time.Duration
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import okio.Buffer
import okio.ByteString.Companion.toByteString
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.Foundation.NSURLResponse
import platform.Foundation.NSURLSession
import platform.Foundation.NSURLSessionConfiguration
import platform.Foundation.NSURLSessionDataDelegateProtocol
import platform.Foundation.NSURLSessionDataTask
import platform.Foundation.NSURLSessionResponseAllow
import platform.Foundation.NSURLSessionResponseCancel
import platform.Foundation.NSURLSessionResponseDisposition
import platform.Foundation.NSURLSessionTask
import platform.Foundation.setValue
import platform.darwin.NSObject

private const val STATUS_OK = 200L

internal class UrlSessionWeatherConnection(private val timeout: Duration = WEATHER_TIMEOUT) : WeatherConnection {
    override suspend fun read(address: String): String? = withTimeoutOrNull(timeout) {
        suspendCancellableCoroutine { continuation ->
            val session = NSURLSession.sessionWithConfiguration(
                configuration = configurationThatKeepsNothing(),
                delegate = AnswerReader { continuation.resume(it) },
                delegateQueue = null,
            )
            val task = session.dataTaskWithRequest(requestFor(address))
            continuation.invokeOnCancellation { session.invalidateAndCancel() }
            task.resume()
        }
    }
}

private fun configurationThatKeepsNothing(): NSURLSessionConfiguration =
    NSURLSessionConfiguration.ephemeralSessionConfiguration.apply {
        HTTPCookieStorage = null
        URLCache = null
    }

private fun requestFor(address: String): NSURLRequest {
    val request = NSMutableURLRequest(uRL = NSURL(string = address))
    request.setValue(USER_AGENT, forHTTPHeaderField = "User-Agent")
    request.setValue("identity", forHTTPHeaderField = "Accept-Encoding")
    request.setValue("en", forHTTPHeaderField = "Accept-Language")
    return request
}

private class AnswerReader(private val onEnd: (String?) -> Unit) :
    NSObject(),
    NSURLSessionDataDelegateProtocol {
    private val answer = Buffer()

    override fun URLSession(
        session: NSURLSession,
        task: NSURLSessionTask,
        willPerformHTTPRedirection: NSHTTPURLResponse,
        newRequest: NSURLRequest,
        completionHandler: (NSURLRequest?) -> Unit,
    ) = completionHandler(null)

    override fun URLSession(
        session: NSURLSession,
        dataTask: NSURLSessionDataTask,
        didReceiveResponse: NSURLResponse,
        completionHandler: (NSURLSessionResponseDisposition) -> Unit,
    ) {
        val isOk = (didReceiveResponse as? NSHTTPURLResponse)?.statusCode == STATUS_OK
        completionHandler(if (isOk) NSURLSessionResponseAllow else NSURLSessionResponseCancel)
    }

    override fun URLSession(session: NSURLSession, dataTask: NSURLSessionDataTask, didReceiveData: NSData) {
        answer.write(didReceiveData.toByteString())
        if (answer.size > MAX_ANSWER_BYTES) dataTask.cancel()
    }

    override fun URLSession(session: NSURLSession, task: NSURLSessionTask, didCompleteWithError: NSError?) {
        session.finishTasksAndInvalidate()
        val isWhole = didCompleteWithError == null && answer.size <= MAX_ANSWER_BYTES
        onEnd(if (isWhole) answer.readUtf8() else null)
    }
}
