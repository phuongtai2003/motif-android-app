package dev.taiphuong.motif.data.widget.mapper

import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.ForecastHour
import kotlin.math.roundToInt
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

private const val MAX_CITIES = 5
private const val MAX_NAME_LENGTH = 100
private const val MAX_HOURS = 200
private const val TOWN_OR_CITY = "PPL"
private val partsOfCitiesAndGonePlaces = setOf("PPLX", "PPLCH", "PPLH", "PPLQ", "PPLW")
private val turningAndInvisibleSigns = Regex("""[\u061C\u200B\u200E\u200F\u202A-\u202E\u2066-\u2069\uFEFF]""")
private val gapsAndControlCharacters = Regex("""[\s\p{Z}\p{Cc}]+""")

internal fun parseFoundCities(answer: String): List<City>? = parseSafely {
    Json.parseToJsonElement(answer).asObject()["results"]?.asList().orEmpty()
        .mapNotNull { place -> parseSafely { parseFoundCity(place.asObject()) } }
        .distinctBy { Triple(it.name, it.region, it.country) }
        .take(MAX_CITIES)
}

private fun parseFoundCity(place: JsonObject): City {
    val code = place.text("feature_code")
    require(code.startsWith(TOWN_OR_CITY) && code !in partsOfCitiesAndGonePlaces) { "\"$code\" is no town or city" }
    val name = place.text("name").asShortLine()
    require(name.isNotEmpty()) { "The name is empty" }
    return City(
        name = name,
        region = place.textOrEmpty("admin1").asShortLine(),
        country = place.textOrEmpty("country").asShortLine(),
        latitude = place.latitude().toTwoDecimals(),
        longitude = place.longitude().toTwoDecimals(),
        timeZone = place.textOrEmpty("timezone"),
    )
}

internal fun parseLoadedHours(answer: String): List<ForecastHour>? = parseSafely {
    val hourly = Json.parseToJsonElement(answer).asObject().obj("hourly")
    val starts = hourly.list("time")
    val temperatures = hourly.list("temperature_2m")
    val codes = hourly.list("weather_code")
    val daylight = hourly.list("is_day")
    require(listOf(temperatures, codes, daylight).all { it.size == starts.size }) { "The lists differ in length" }
    starts.indices
        .mapNotNull { index ->
            parseSafely {
                ForecastHour(
                    start = starts[index].asTime(),
                    celsius = temperatures[index].asCelsius(),
                    code = codes[index].asInt(),
                    isDay = daylight[index].asInt() == 1,
                )
            }
        }
        .sortedBy { it.start }
        .take(MAX_HOURS)
        .ifEmpty { null }
}

internal fun Double.toTwoDecimals(): Double = (this * 100).roundToInt() / 100.0

private fun String.asShortLine(): String =
    replace(turningAndInvisibleSigns, "").replace(gapsAndControlCharacters, " ").trim().takeWholeSigns(MAX_NAME_LENGTH)

private fun String.takeWholeSigns(length: Int): String = take(length).dropLastWhile { it.isHighSurrogate() }
