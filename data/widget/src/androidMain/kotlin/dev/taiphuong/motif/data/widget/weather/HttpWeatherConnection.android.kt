package dev.taiphuong.motif.data.widget.weather

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okio.BufferedSource
import okio.buffer
import okio.source

private val DISCONNECT_INTERVAL = 100.milliseconds

internal class HttpWeatherConnection(private val timeout: Duration = WEATHER_TIMEOUT) : WeatherConnection {
    override suspend fun read(address: String): String? {
        val connection = openConnection(address)
        val background = CoroutineScope(Dispatchers.IO)
        val reading = background.async { connection.readAnswer() }
        try {
            return withTimeoutOrNull(timeout) { reading.await() }
        } finally {
            reading.cancel()
            background.launch { connection.disconnectUntilEnded(reading) }
        }
    }

    private fun openConnection(address: String): HttpURLConnection {
        val connection = URI(address).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = timeout.inWholeMilliseconds.toInt()
        connection.readTimeout = timeout.inWholeMilliseconds.toInt()
        connection.instanceFollowRedirects = false
        connection.useCaches = false
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Accept-Encoding", "identity")
        return connection
    }
}

private suspend fun HttpURLConnection.readAnswer(): String? = try {
    connect()
    currentCoroutineContext().ensureActive()
    if (responseCode == HttpURLConnection.HTTP_OK) inputStream.source().buffer().use { it.readAllowedText() } else null
} catch (_: IOException) {
    null
}

private fun BufferedSource.readAllowedText(): String? = if (request(MAX_ANSWER_BYTES + 1)) null else readUtf8()

private suspend fun HttpURLConnection.disconnectUntilEnded(reading: Job) {
    do {
        disconnect()
        withTimeoutOrNull(DISCONNECT_INTERVAL) { reading.join() }
    } while (!reading.isCompleted)
}
