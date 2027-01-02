package dev.taiphuong.motif.data.widget.weather

import kotlin.time.Duration.Companion.seconds

internal const val USER_AGENT = "Motif"
internal const val MAX_ANSWER_BYTES = 64L * 1024
internal val WEATHER_TIMEOUT = 5.seconds

internal fun interface WeatherConnection {
    suspend fun read(address: String): String?
}
