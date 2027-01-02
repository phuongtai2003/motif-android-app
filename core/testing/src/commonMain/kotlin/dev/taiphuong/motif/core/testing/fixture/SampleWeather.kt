package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.domain.design.widget.WeatherHour
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.ForecastHour
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

private const val HOURS_IN_EIGHT_DAYS = 8 * 24
private val hoursOfDaylight = 7..16
private val celsiusOfThreeHours = listOf(2.1, 1.2, 1.9, 3.8, 5.2, 4.7, 3.3, 2.6)
private val codesOfThreeHours = listOf(0, 3, 61, 2, 1, 51, 3, 0)

val copenhagen = City("Copenhagen", "Capital Region", "Denmark", 55.68, 12.57, "Europe/Copenhagen")
val kolkata = City("Kolkata", "West Bengal", "India", 22.56, 88.36, "Asia/Kolkata")

fun forecastLoadedAt(loadedAt: Instant): Forecast {
    val firstHour = Instant.fromEpochSeconds(loadedAt.epochSeconds / 1.days.inWholeSeconds * 1.days.inWholeSeconds)
    return Forecast(
        loadedAt = loadedAt,
        hours = List(HOURS_IN_EIGHT_DAYS) { index ->
            val hour = index % 24
            ForecastHour(
                start = firstHour + index.hours,
                celsius = celsiusOfThreeHours[hour / 3],
                code = codesOfThreeHours[hour / 3],
                isDay = hour in hoursOfDaylight,
            )
        },
    )
}

val hottestWeather = WeatherTexts(
    temperature = "104°",
    highAndLow = "▲ 104°  ▼ -40°",
    sky = "☀️",
    source = "12:00 PM · Open-Meteo.com",
    hours = listOf(
        WeatherHour("12:00 PM", "🌤️", "104°"),
        WeatherHour("3:00 PM", "⛈️", "100°"),
        WeatherHour("6:00 PM", "🌨️", "-40°"),
        WeatherHour("12:00 AM", "🌙", "-8°"),
    ),
    sentence = "",
)
