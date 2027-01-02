package dev.taiphuong.motif.domain.widget.rule

import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.kolkata
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WeatherHour
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.ForecastHour
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.Sky
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.model.skyOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.datetime.TimeZoneContext

private const val HOURS_IN_EIGHT_DAYS = 8 * 24
private const val DRIZZLE = 51

class WeatherNowTest {
    private val midnightInCopenhagen = Instant.parse("2027-05-13T22:00:00Z")
    private val loadedAt = Instant.parse("2027-05-14T08:20:00Z")
    private val hourInCopenhagen = Instant.parse("2027-05-14T12:10:00Z")
    private val forecast = forecastFrom(midnightInCopenhagen, loadedAt)

    @Test
    fun `each hour of seven days shows its own value and then none`() {
        val firstHour = 10
        val shown = (0 until 7 * 24).map { weatherIn(copenhagen, loadedAt + it.hours, forecast).temperature }
        val after = weatherIn(copenhagen, loadedAt + 7.days, forecast)

        assertEquals((0 until 7 * 24).map { "${firstHour + it}°" }, shown)
        assertEquals(noForecast, after)
    }

    @Test
    fun `the last value ends with its hour and never later than seven days after loading`() {
        val lastEnd = Instant.parse("2027-05-21T08:00:00Z")
        val loadedAtFullHour = forecast.copy(loadedAt = lastEnd - 7.days)

        listOf(forecast, loadedAtFullHour).forEach {
            assertEquals("177°", weatherIn(copenhagen, lastEnd - 1.minutes, it).temperature)
            assertEquals(noForecast, weatherIn(copenhagen, lastEnd, it))
        }
    }

    @Test
    fun `an hour shows its value from its first to its last minute`() {
        val start = Instant.parse("2027-05-14T12:00:00Z")

        assertEquals("13°", weatherIn(copenhagen, start - 1.minutes, forecast).temperature)
        assertEquals("14°", weatherIn(copenhagen, start, forecast).temperature)
        assertEquals("14°", weatherIn(copenhagen, start + 59.minutes, forecast).temperature)
    }

    @Test
    fun `all texts are of the hour and the day in the city`() {
        val weather = weatherIn(copenhagen, Instant.parse("2027-05-14T12:10:00Z"), forecast)

        val expected = WeatherTexts(
            temperature = "14°",
            highAndLow = "▲ 23°  ▼ 0°",
            sky = "🌦️",
            source = "14:00 · Open-Meteo.com",
            hours = listOf(
                WeatherHour("15:00", "🌦️", "15°"),
                WeatherHour("18:00", "🌦️", "18°"),
                WeatherHour("21:00", "🌧️", "21°"),
                WeatherHour("00:00", "🌧️", "24°"),
            ),
            sentence = "Weather in Copenhagen, 14°, drizzle, high 23°, low 0°",
        )
        assertEquals(expected, weather)
    }

    @Test
    fun `an hour that the forecast does not hold shows no value`() {
        val now = Instant.parse("2027-05-14T12:10:00Z")
        val withoutThisHour = forecast.copy(hours = forecast.hours.filterNot { now - it.start in 0.hours..1.hours })

        assertEquals(noForecast, weatherIn(copenhagen, now, withoutThisHour))
        assertEquals(noForecast, weatherIn(copenhagen, midnightInCopenhagen - 1.minutes, forecast))
        assertEquals(noForecast, weatherIn(copenhagen, now, null))
    }

    @Test
    fun `the eighth day completes the high and low of the last hours but gives no next times`() {
        val lastHour = weatherIn(copenhagen, Instant.parse("2027-05-21T07:30:00Z"), forecast)

        assertEquals("▲ 191°  ▼ 168°", lastHour.highAndLow)
        assertEquals(List(4) { WeatherHour("–", "", "–") }, lastHour.hours)
    }

    @Test
    fun `the day with 23 hours skips one hour in Copenhagen`() {
        val midnight = Instant.parse("2027-03-27T23:00:00Z")
        val spring = forecastFrom(midnight, midnight)

        val before = weatherIn(copenhagen, midnight + 1.hours, spring)
        val after = weatherIn(copenhagen, midnight + 2.hours, spring)

        assertEquals("01:00 · Open-Meteo.com", before.source)
        assertEquals(listOf("03:00", "06:00", "09:00", "12:00"), before.hours.map { it.hour })
        assertEquals("03:00 · Open-Meteo.com", after.source)
        assertEquals("2°", after.temperature)
        assertEquals("▲ 22°  ▼ 0°", after.highAndLow)
    }

    @Test
    fun `the day with 25 hours shows one hour twice in Copenhagen with two values`() {
        val midnight = Instant.parse("2027-10-30T22:00:00Z")
        val autumn = forecastFrom(midnight, midnight)

        val first = weatherIn(copenhagen, midnight + 2.hours, autumn)
        val second = weatherIn(copenhagen, midnight + 3.hours, autumn)

        assertEquals("02:00 · Open-Meteo.com" to "2°", first.source to first.temperature)
        assertEquals("02:00 · Open-Meteo.com" to "3°", second.source to second.temperature)
        assertEquals("▲ 24°  ▼ 0°", second.highAndLow)
    }

    @Test
    fun `an hour in Kolkata starts at half past of the world clock`() {
        val midnight = Instant.parse("2027-05-13T18:30:00Z")
        val inKolkata = forecastFrom(midnight, midnight)

        val before = weatherIn(kolkata, Instant.parse("2027-05-14T08:29:00Z"), inKolkata)
        val after = weatherIn(kolkata, Instant.parse("2027-05-14T08:30:00Z"), inKolkata)

        assertEquals("13:00 · Open-Meteo.com" to "13°", before.source to before.temperature)
        assertEquals("14:00 · Open-Meteo.com" to "14°", after.source to after.temperature)
        assertEquals(listOf("15:00", "18:00", "21:00", "00:00"), after.hours.map { it.hour })
    }

    @Test
    fun `the weather changes when its hour ends and without an hour at the next full hour`() {
        val inKolkata = forecastFrom(Instant.parse("2027-05-13T18:30:00Z"), loadedAt)
        val lastShownHour = Instant.parse("2027-05-21T07:00:00Z")
        val afterSevenDays = Instant.parse("2027-05-22T09:12:00Z")

        assertEquals(Instant.parse("2027-05-14T13:00:00Z"), nextChangeOfWeather(hourInCopenhagen, forecast))
        assertEquals(Instant.parse("2027-05-14T12:30:00Z"), nextChangeOfWeather(hourInCopenhagen, inKolkata))
        assertEquals(lastShownHour + 1.hours, nextChangeOfWeather(lastShownHour, forecast))
        assertEquals(Instant.parse("2027-05-22T10:00:00Z"), nextChangeOfWeather(afterSevenDays, forecast))
        assertEquals(Instant.parse("2027-05-14T13:00:00Z"), nextChangeOfWeather(hourInCopenhagen, null))
    }

    @Test
    fun `an unknown time zone becomes the one of the phone`() {
        val now = Instant.parse("2027-05-14T12:10:00Z")
        val phoneZone = TimeZoneContext.System.currentTimeZone().id
        val expected = weatherIn(copenhagen.copy(timeZone = phoneZone), now, forecast)

        listOf("", "Nowhere/Atlantis", "GMT+99", "../etc").forEach { unknown ->
            assertEquals(expected, weatherIn(copenhagen.copy(timeZone = unknown), now, forecast))
        }
    }

    @Test
    fun `a zone that names a folder of the zone files becomes the one of the phone`() {
        val unknown = weatherIn(copenhagen.copy(timeZone = "Nowhere/City"), loadedAt, forecast)

        listOf("America", "Europe", "America/Argentina", "", ".", "..").forEach {
            assertEquals(unknown, weatherIn(copenhagen.copy(timeZone = it), loadedAt, forecast), it)
        }
    }

    @Test
    fun `Fahrenheit and twelve hours follow the phone`() {
        fun at(time: String) = weatherAt(
            now = Instant.parse(time),
            forecast = forecast,
            city = copenhagen,
            isFahrenheit = true,
            usesTwelveHours = true,
        )

        val noon = at("2027-05-14T10:10:00Z")

        assertEquals("54°", noon.temperature)
        assertEquals("▲ 73°  ▼ 32°", noon.highAndLow)
        assertEquals("12:00 PM · Open-Meteo.com", noon.source)
        assertEquals(listOf("3:00 PM", "6:00 PM", "9:00 PM", "12:00 AM"), noon.hours.map { it.hour })
        assertEquals("Weather in Copenhagen, 54°, drizzle, high 73°, low 32°", noon.sentence)
        assertEquals("1:00 AM · Open-Meteo.com", at("2027-05-14T23:10:00Z").source)
    }

    @Test
    fun `degrees are rounded and zero has no minus`() {
        fun degreesOf(celsius: Double): String {
            val hour = ForecastHour(loadedAt, celsius, DRIZZLE, isDay = true)
            return weatherIn(copenhagen, loadedAt, Forecast(loadedAt, listOf(hour))).temperature
        }

        assertEquals(listOf("0°", "-1°", "-40°", "40°"), listOf(-0.4, -0.6, -40.2, 39.5).map(::degreesOf))
    }

    @Test
    fun `an unknown weather code shows no sky and no words`() {
        val hour = ForecastHour(loadedAt, celsius = 8.0, code = 42, isDay = true)
        val weather = weatherIn(copenhagen, loadedAt, Forecast(loadedAt, listOf(hour)))

        assertEquals("", weather.sky)
        assertEquals("Weather in Copenhagen, 8°, high 8°, low 8°", weather.sentence)
    }

    @Test
    fun `each weather code of Open-Meteo has one sky`() {
        val codes = mapOf(
            Sky.CLEAR to listOf(0),
            Sky.MOSTLY_CLEAR to listOf(1),
            Sky.PARTLY_CLOUDY to listOf(2),
            Sky.CLOUDY to listOf(3),
            Sky.FOG to listOf(45, 48),
            Sky.DRIZZLE to listOf(51, 53, 55, 56, 57),
            Sky.RAIN to listOf(61, 63, 65, 66, 67, 80, 81, 82),
            Sky.SNOW to listOf(71, 73, 75, 77, 85, 86),
            Sky.THUNDERSTORM to listOf(95, 96, 99),
        )

        assertEquals(codes, Sky.entries.associateWith { sky -> (0..99).filter { skyOf(it) == sky } })
        assertNull(skyOf(-1))
        assertNull(skyOf(100))
    }

    @Test
    fun `a weather widget without a forecast never shows an example and other kinds show no weather`() {
        val lagoon = sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER }
        val withCity = HomeWidget(HomeWidgetId(1), lagoon, WidgetSetup.Weather(copenhagen))
        val withoutCity = HomeWidget(HomeWidgetId(2), lagoon, WidgetSetup.None)
        val clock = HomeWidget(HomeWidgetId(3), strawberryClock, WidgetSetup.None)

        assertEquals(noForecast, withCity.weatherWithoutForecast())
        assertEquals(
            noForecast.copy(sentence = "Weather in Lagoon Weather, no forecast"),
            withoutCity.weatherWithoutForecast(),
        )
        assertNull(clock.weatherWithoutForecast())
    }

    private val noForecast = WeatherTexts(
        temperature = "–",
        highAndLow = "No forecast",
        sky = "",
        source = "Open-Meteo.com",
        hours = List(4) { WeatherHour("–", "", "–") },
        sentence = "Weather in Copenhagen, no forecast",
    )

    private fun weatherIn(city: City, now: Instant, forecast: Forecast?): WeatherTexts =
        weatherAt(now, forecast, city, isFahrenheit = false, usesTwelveHours = false)

    private fun forecastFrom(firstHour: Instant, loadedAt: Instant) = Forecast(
        loadedAt = loadedAt,
        hours = List(HOURS_IN_EIGHT_DAYS) {
            ForecastHour(firstHour + it.hours, celsius = it.toDouble(), code = DRIZZLE, isDay = it % 24 in 6..20)
        },
    )
}
