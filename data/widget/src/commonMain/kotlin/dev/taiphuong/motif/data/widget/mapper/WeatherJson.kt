package dev.taiphuong.motif.data.widget.mapper

import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.ForecastHour
import dev.taiphuong.motif.domain.widget.model.Sky
import kotlin.time.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val possibleCelsius = -90.0..60.0
private val secondsUntilYear10000 = 0L..253_402_300_799L
private val possibleLatitudes = -90.0..90.0
private val possibleLongitudes = -180.0..180.0

internal fun City.toJson(): JsonObject = JsonObject(
    mapOf(
        "name" to JsonPrimitive(name),
        "region" to JsonPrimitive(region),
        "country" to JsonPrimitive(country),
        "latitude" to JsonPrimitive(latitude),
        "longitude" to JsonPrimitive(longitude),
        "timeZone" to JsonPrimitive(timeZone),
    ),
)

internal fun City.toJsonWithSkies(): JsonObject = JsonObject(
    mapOf(
        "name" to JsonPrimitive(name),
        "latitude" to JsonPrimitive(latitude),
        "longitude" to JsonPrimitive(longitude),
        "timeZone" to JsonPrimitive(timeZone),
        "skies" to JsonArray(Sky.entries.map { it.toJson() }),
    ),
)

private fun Sky.toJson() = JsonObject(
    mapOf(
        "codes" to JsonArray(codes.map(::JsonPrimitive)),
        "day" to JsonPrimitive(day),
        "night" to JsonPrimitive(night),
        "words" to JsonPrimitive(words),
    ),
)

internal fun parseStoredCity(widget: JsonObject): City? = parseSafely {
    val city = widget.obj("city")
    City(
        name = city.text("name"),
        region = city.textOrEmpty("region"),
        country = city.textOrEmpty("country"),
        latitude = city.latitude(),
        longitude = city.longitude(),
        timeZone = city.textOrEmpty("timeZone"),
    )
}

internal fun Forecast.toJson(): String = JsonObject(
    mapOf(
        "version" to JsonPrimitive(FORMAT_VERSION),
        "loadedAt" to JsonPrimitive(loadedAt.epochSeconds),
        "hours" to JsonArray(hours.map { it.toJson() }),
    ),
).toString()

private fun ForecastHour.toJson() = JsonObject(
    mapOf(
        "start" to JsonPrimitive(start.epochSeconds),
        "celsius" to JsonPrimitive(celsius),
        "code" to JsonPrimitive(code),
        "isDay" to JsonPrimitive(isDay),
    ),
)

internal fun parseForecast(json: String): Forecast? = parseSafely {
    val root = Json.parseToJsonElement(json).asObject()
    require(root.member("version").asInt() == FORMAT_VERSION)
    Forecast(
        loadedAt = root.member("loadedAt").asTime(),
        hours = root.list("hours").map { parseForecastHour(it.asObject()) }.also { require(it.isNotEmpty()) },
    )
}

private fun parseForecastHour(hour: JsonObject) = ForecastHour(
    start = hour.member("start").asTime(),
    celsius = hour.member("celsius").asCelsius(),
    code = hour.member("code").asInt(),
    isDay = hour.member("isDay").asBoolean(),
)

internal fun JsonElement.asTime(): Instant = Instant.fromEpochSeconds(
    asLong().also {
        require(it in secondsUntilYear10000)
    },
)

internal fun JsonElement.asCelsius(): Double = asDouble().also { require(it in possibleCelsius) }

internal fun JsonObject.latitude(): Double = member("latitude").asDouble().also { require(it in possibleLatitudes) }

internal fun JsonObject.longitude(): Double = member("longitude").asDouble().also { require(it in possibleLongitudes) }

internal fun JsonObject.textOrEmpty(name: String): String =
    (this[name] as? JsonPrimitive)?.takeIf { it.isString }?.content.orEmpty()
