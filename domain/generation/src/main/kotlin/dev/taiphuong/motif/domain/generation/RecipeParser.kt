package dev.taiphuong.motif.domain.generation

import dev.taiphuong.motif.domain.design.RawRecipe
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

fun parseRecipe(reply: String): ParseResult {
    val withoutFences = reply.lineSequence().filterNot { it.trim().startsWith("```") }.joinToString("\n")
    val objectText = when (val found = firstJsonObject(withoutFences)) {
        is JsonObjectSearch.Found -> found.text
        JsonObjectSearch.NoObject -> return ParseResult.Failed("The reply has no JSON object.")
        JsonObjectSearch.CutOff -> return ParseResult.Failed("The JSON object is cut off before its closing brace.")
    }
    val json = try {
        Json.parseToJsonElement(objectText) as JsonObject
    } catch (e: SerializationException) {
        return ParseResult.Failed("The JSON object can't be read: ${e.message?.lineSequence()?.firstOrNull()}")
    }
    return ParseResult.Parsed(
        RawRecipe(
            template = json["template"].asText(),
            title = json["title"].asText(),
            slots = json["slots"].asTextMap(),
            tokens = json["tokens"].asTextMap(),
            tags = (json["tags"] as? JsonArray)?.mapNotNull { it.asText() }.orEmpty(),
        ),
    )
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

private fun JsonElement?.asText(): String? =
    (this as? JsonPrimitive)?.takeUnless { it is JsonNull }?.content

private fun JsonElement?.asTextMap(): Map<String, String> =
    (this as? JsonObject)?.mapNotNull { (key, value) -> value.asText()?.let { key to it } }?.toMap().orEmpty()
