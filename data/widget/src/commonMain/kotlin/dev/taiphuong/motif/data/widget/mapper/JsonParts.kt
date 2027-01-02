package dev.taiphuong.motif.data.widget.mapper

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

internal inline fun <T> parseSafely(parse: () -> T): T? = try {
    parse()
} catch (_: SerializationException) {
    null
} catch (_: IllegalArgumentException) {
    null
}

internal fun <T : Enum<T>> List<T>.named(name: String): T =
    requireNotNull(find { it.name == name }) { "Unknown name \"$name\"" }

internal fun JsonObject.member(name: String): JsonElement = requireNotNull(this[name]) { "\"$name\" is missing" }

internal fun JsonObject.text(name: String): String = member(name).asText()

internal fun JsonObject.obj(name: String): JsonObject = member(name).asObject()

internal fun JsonObject.list(name: String): JsonArray = member(name).asList()

internal fun JsonElement.asObject(): JsonObject = requireNotNull(this as? JsonObject) { "Not an object" }

internal fun JsonElement.asList(): JsonArray = requireNotNull(this as? JsonArray) { "Not a list" }

internal fun JsonElement.asText(): String =
    requireNotNull((this as? JsonPrimitive)?.takeIf { it.isString }?.content) { "Not text" }

internal fun JsonElement.asBoolean(): Boolean =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.booleanOrNull) { "Not boolean" }

internal fun JsonElement.asInt(): Int =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull) { "Not int" }

internal fun JsonElement.asLong(): Long = requireNotNull(asLongOrNull()) { "Not long" }

internal fun JsonElement.asLongOrNull(): Long? = (this as? JsonPrimitive)?.takeUnless { it.isString }?.longOrNull

internal fun JsonElement.asFloat(): Float =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.floatOrNull) { "Not float" }

internal fun JsonElement.asDouble(): Double =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.doubleOrNull) { "Not double" }
