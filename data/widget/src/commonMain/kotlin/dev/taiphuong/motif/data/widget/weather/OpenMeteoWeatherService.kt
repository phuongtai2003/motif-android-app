package dev.taiphuong.motif.data.widget.weather

import dev.taiphuong.motif.data.widget.ioDispatcher
import dev.taiphuong.motif.data.widget.mapper.parseFoundCities
import dev.taiphuong.motif.data.widget.mapper.parseLoadedHours
import dev.taiphuong.motif.data.widget.mapper.toTwoDecimals
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.repository.CitySearch
import dev.taiphuong.motif.domain.widget.repository.WeatherService
import kotlin.time.Instant
import kotlinx.coroutines.withContext

private const val SEARCH_ADDRESS = "https://geocoding-api.open-meteo.com/v1/search"
private const val FORECAST_ADDRESS = "https://api.open-meteo.com/v1/forecast"
private const val PLACES_ASKED_FOR = 20
private const val ENGLISH = "en"
private const val FORECAST_PARAMETERS =
    "hourly=temperature_2m,weather_code,is_day&timeformat=unixtime&timezone=auto&forecast_days=8"
private val twoLetters = Regex("[a-z]{2}")
private val charactersSentAsTheyAre = ('a'..'z') + ('A'..'Z') + ('0'..'9') + listOf('-', '.', '_', '~')

internal class OpenMeteoWeatherService(
    private val connection: WeatherConnection,
    private val now: () -> Instant,
    private val searchAddress: String = SEARCH_ADDRESS,
    private val forecastAddress: String = FORECAST_ADDRESS,
) : WeatherService {
    override suspend fun findCities(name: String, language: String): CitySearch = withContext(ioDispatcher) {
        val languageCode = language.substringBefore('-').takeIf(twoLetters::matches) ?: ENGLISH
        val parameters = "name=${percentEncoded(name.trim())}&count=$PLACES_ASKED_FOR&language=$languageCode"
        val cities = connection.read("$searchAddress?$parameters")?.let(::parseFoundCities)
        cities?.let(CitySearch::Found) ?: CitySearch.NoConnection
    }

    override suspend fun forecastFor(city: City): Forecast? = withContext(ioDispatcher) {
        val position = "latitude=${city.latitude.toTwoDecimals()}&longitude=${city.longitude.toTwoDecimals()}"
        val hours = connection.read("$forecastAddress?$position&$FORECAST_PARAMETERS")?.let(::parseLoadedHours)
        hours?.let { Forecast(now(), it) }
    }
}

private fun percentEncoded(text: String): String = text.encodeToByteArray().joinToString("") { byte ->
    val character = byte.toInt().toChar()
    if (character in charactersSentAsTheyAre) "$character" else "%${byte.toHexString(HexFormat.UpperCase)}"
}
