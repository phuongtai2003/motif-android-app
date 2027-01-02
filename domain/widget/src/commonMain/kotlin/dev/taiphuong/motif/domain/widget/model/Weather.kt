package dev.taiphuong.motif.domain.widget.model

import dev.taiphuong.motif.domain.design.widget.WeatherHour
import kotlin.time.Instant

data class City(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZone: String,
)

data class ForecastHour(val start: Instant, val celsius: Double, val code: Int, val isDay: Boolean)

data class Forecast(val loadedAt: Instant, val hours: List<ForecastHour>)

data class WeatherTexts(
    val temperature: String,
    val highAndLow: String,
    val sky: String,
    val source: String,
    val hours: List<WeatherHour>,
    val sentence: String,
)

enum class Sky(val day: String, val night: String, val words: String, val codes: Set<Int>) {
    CLEAR("☀️", "🌙", "clear sky", setOf(0)),
    MOSTLY_CLEAR("🌤️", "🌙", "mostly clear", setOf(1)),
    PARTLY_CLOUDY("⛅", "☁️", "partly cloudy", setOf(2)),
    CLOUDY("☁️", "☁️", "cloudy", setOf(3)),
    FOG("🌫️", "🌫️", "fog", setOf(45, 48)),
    DRIZZLE("🌦️", "🌧️", "drizzle", setOf(51, 53, 55, 56, 57)),
    RAIN("🌧️", "🌧️", "rain", setOf(61, 63, 65, 66, 67, 80, 81, 82)),
    SNOW("🌨️", "🌨️", "snow", setOf(71, 73, 75, 77, 85, 86)),
    THUNDERSTORM("⛈️", "⛈️", "thunderstorm", setOf(95, 96, 99)),
}

fun skyOf(code: Int): Sky? = Sky.entries.find { code in it.codes }
