package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.domain.design.widget.WeatherHour
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.ForecastHour
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.model.skyOf
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime

const val WEATHER_SOURCE = "Open-Meteo.com"
const val NO_FORECAST = "No forecast"
const val NO_VALUE = "–"
private const val NEXT_TIMES = 4
private const val HOURS_BETWEEN_TIMES = 3
private val timeUntilTooOld = 7.days
private val timeWithoutForecast = WeatherHour(hour = NO_VALUE, sky = "", degrees = NO_VALUE)

fun weatherAt(
    now: Instant,
    forecast: Forecast?,
    city: City,
    isFahrenheit: Boolean,
    usesTwelveHours: Boolean,
): WeatherTexts {
    val current = forecast?.hourAt(now) ?: return weatherWithoutForecast(city.name)
    val format = WeatherFormat(zoneOf(city), isFahrenheit, usesTwelveHours)
    val celsiusOfDay = format.hoursOfSameDay(current, forecast.hours).map { it.celsius }
    val temperature = format.degrees(current.celsius)
    val high = format.degrees(celsiusOfDay.max())
    val low = format.degrees(celsiusOfDay.min())
    val sentence = listOfNotNull(temperature, skyOf(current.code)?.words, "high $high", "low $low").joinToString()
    return WeatherTexts(
        temperature = temperature,
        highAndLow = "▲ $high  ▼ $low",
        sky = current.sky,
        source = "${format.time(current)} · $WEATHER_SOURCE",
        hours = format.nextTimes(forecast.shownHours.filter { it.start > current.start }),
        sentence = "Weather in ${city.name}, $sentence",
    )
}

fun nextChangeOfWeather(now: Instant, forecast: Forecast?): Instant =
    (forecast?.hourAt(now)?.start ?: now.startOfHour()) + 1.hours

val WidgetCopy.weatherCity: City? get() = ((this as? HomeWidget)?.setup as? WidgetSetup.Weather)?.city

fun HomeWidget.weatherWithoutForecast(): WeatherTexts? {
    if (kind != WidgetKind.WEATHER) return null
    return weatherWithoutForecast(cityName = weatherCity?.name ?: title)
}

fun weatherWithoutForecast(cityName: String): WeatherTexts = WeatherTexts(
    temperature = NO_VALUE,
    highAndLow = NO_FORECAST,
    sky = "",
    source = WEATHER_SOURCE,
    hours = List(NEXT_TIMES) { timeWithoutForecast },
    sentence = "Weather in $cityName, no forecast",
)

internal fun Instant.startOfHour(): Instant =
    Instant.fromEpochSeconds(epochSeconds - epochSeconds.mod(1.hours.inWholeSeconds))

private val Forecast.shownHours: List<ForecastHour>
    get() = hours.filter { it.start + 1.hours <= loadedAt + timeUntilTooOld }

private fun Forecast.hourAt(now: Instant): ForecastHour? =
    shownHours.find { it.start <= now && now < it.start + 1.hours }

private val ForecastHour.sky: String get() = skyOf(code)?.let { if (isDay) it.day else it.night }.orEmpty()

private fun zoneOf(city: City): TimeZone {
    val zones = TimeZoneContext.System
    return if (city.timeZone in zones.availableZoneIds()) zones.get(city.timeZone) else zones.currentTimeZone()
}

private class WeatherFormat(
    private val zone: TimeZone,
    private val isFahrenheit: Boolean,
    private val usesTwelveHours: Boolean,
) {
    fun degrees(celsius: Double): String = "${(if (isFahrenheit) celsius * 9 / 5 + 32 else celsius).roundToInt()}°"

    fun time(hour: ForecastHour): String {
        val time = localTimeOf(hour)
        val minute = "${time.minute}".padStart(2, '0')
        if (!usesTwelveHours) return "${time.hour}".padStart(2, '0') + ":$minute"
        val hourOfHalfDay = if (time.hour % 12 == 0) 12 else time.hour % 12
        return "$hourOfHalfDay:$minute ${if (time.hour < 12) "AM" else "PM"}"
    }

    fun hoursOfSameDay(hour: ForecastHour, hours: List<ForecastHour>): List<ForecastHour> =
        hours.filter { localTimeOf(it).date == localTimeOf(hour).date }

    fun nextTimes(laterHours: List<ForecastHour>): List<WeatherHour> {
        val next = laterHours
            .filter { localTimeOf(it).hour % HOURS_BETWEEN_TIMES == 0 }
            .take(NEXT_TIMES)
            .map { WeatherHour(time(it), it.sky, degrees(it.celsius)) }
        return next + List(NEXT_TIMES - next.size) { timeWithoutForecast }
    }

    private fun localTimeOf(hour: ForecastHour): LocalDateTime = hour.start.toLocalDateTime(zone)
}
