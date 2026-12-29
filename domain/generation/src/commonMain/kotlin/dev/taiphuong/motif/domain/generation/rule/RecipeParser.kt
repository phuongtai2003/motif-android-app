package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.domain.design.model.RawRecipe
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

sealed interface ParseResult {
    data class Parsed(val raw: RawRecipe) : ParseResult

    data class Failed(val error: String) : ParseResult
}

fun parseRecipe(reply: String): ParseResult = when (val read = readJsonObjects(reply).first()) {
    is JsonRead.Failed -> ParseResult.Failed(read.error)

    is JsonRead.Object -> ParseResult.Parsed(
        RawRecipe(
            template = read.json["template"].asText(),
            title = read.json["title"].asText(),
            slots = read.json["slots"].asTextMap(),
            tokens = read.json["tokens"].asTextMap(),
            tags = read.json["tags"].asTextList(),
        ),
    )
}

internal sealed interface JsonRead {
    data class Object(val json: JsonObject) : JsonRead

    data class Failed(val error: String) : JsonRead
}

internal fun readJsonObjects(reply: String): List<JsonRead> {
    var rest = reply.lineSequence().filterNot { it.trim().startsWith("```") }.joinToString("\n")
    val reads = mutableListOf<JsonRead>()
    while (true) {
        when (val search = firstJsonObject(rest)) {
            is JsonObjectSearch.Found -> {
                reads += readJsonObject(search.text)
                rest = rest.substringAfter(search.text)
            }

            JsonObjectSearch.CutOff ->
                return reads +
                    JsonRead.Failed("The JSON object is cut off before its closing brace.")

            JsonObjectSearch.NoObject -> return reads.ifEmpty {
                listOf(JsonRead.Failed("The reply has no JSON object."))
            }
        }
    }
}

private fun readJsonObject(text: String): JsonRead = try {
    JsonRead.Object(Json.parseToJsonElement(text) as JsonObject)
} catch (e: SerializationException) {
    JsonRead.Failed("The JSON object can't be read: ${e.message?.lineSequence()?.firstOrNull()}")
}

private sealed interface JsonObjectSearch {
    data class Found(val text: String) : JsonObjectSearch

    data object NoObject : JsonObjectSearch

    data object CutOff : JsonObjectSearch
}

private fun firstJsonObject(text: String): JsonObjectSearch {
    val start = text.indexOf('{')
    if (start < 0) return JsonObjectSearch.NoObject
    var depth = 0
    var inString = false
    var escaped = false
    for (index in start until text.length) {
        val char = text[index]
        when {
            escaped -> escaped = false

            inString && char == '\\' -> escaped = true

            char == '"' -> inString = !inString

            inString -> Unit

            char == '{' -> depth++

            char == '}' -> {
                depth--
                if (depth == 0) return JsonObjectSearch.Found(text.substring(start, index + 1))
            }
        }
    }
    return JsonObjectSearch.CutOff
}

internal fun JsonElement?.asText(): String? =
    (this as? JsonPrimitive)?.takeUnless { it is JsonNull }?.content

internal fun JsonElement?.asTextMap(): Map<String, String> =
    (this as? JsonObject)?.mapNotNull { (key, value) -> value.asText()?.let { key to it } }?.toMap().orEmpty()

internal fun JsonElement?.asTextList(): List<String> =
    (this as? JsonArray)?.mapNotNull { it.asText() }.orEmpty()
