package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.sharedTokens
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal fun parseTemplateManifest(json: String): TemplateManifest {
    val root = Json.parseToJsonElement(json).asObject("A template file")
    val id = root.text("id")
    return namingFailuresAfter("Template $id") {
        TemplateManifest(
            id = id,
            type = componentType(root.text("type")),
            component = root.text("component"),
            styles = root.list("styles").map { it.asText("a style") },
            slots = root.obj("slots").mapValues { (name, value) -> slotSpec(value.asObject(name)) },
            tokens = root.obj("tokens").mapValues { (name, value) -> tokenValue(name, value) },
            prompt = root.text("prompt"),
            responsivePrompt = root.text("responsivePrompt"),
            vaguePrompt = root.text("vaguePrompt"),
        )
    }
}

internal fun parseTokenWording(json: String): Map<String, TokenWording> =
    Json.parseToJsonElement(json).asObject("The token file").mapValues { (name, value) ->
        namingFailuresAfter("Token $name") {
            val token = value.asObject(name)
            TokenWording(
                unit = token["promptUnit"]?.asText("promptUnit").orEmpty(),
                phrases = token.list("phrases").map { tokenPhrase(it.asObject("a phrase")) },
            )
        }
    }

private fun componentType(name: String): ComponentType =
    requireNotNull(ComponentType.entries.find { it.name.lowercase() == name }) { "unknown type \"$name\"" }

private fun slotSpec(slot: JsonObject) = SlotSpec(
    maxLength = slot.member("maxLength").asWholeNumber("maxLength"),
    default = slot.text("default"),
)

internal fun tokenValue(name: String, value: JsonElement): TokenValue =
    when (requireNotNull(sharedTokens[name]) { "unknown token \"$name\"" }) {
        TokenSpec.Color -> TokenValue.Color(value.asText(name))
        is TokenSpec.Number -> TokenValue.Number(value.asWholeNumber(name))
        is TokenSpec.Option -> TokenValue.Option(value.asText(name))
    }

private fun tokenPhrase(phrase: JsonObject) = TokenPhrase(
    text = phrase.text("text"),
    max = phrase["max"]?.asWholeNumber("max"),
    option = phrase["option"]?.asText("option"),
)

internal fun <T> namingFailuresAfter(owner: String, parse: () -> T): T = try {
    parse()
} catch (e: IllegalArgumentException) {
    throw IllegalArgumentException("$owner: ${e.message}", e)
}

private fun JsonObject.member(name: String): JsonElement = requireNotNull(this[name]) { "\"$name\" is missing" }

private fun JsonObject.text(name: String): String = member(name).asText(name)

internal fun JsonObject.obj(name: String): JsonObject = member(name).asObject(name)

internal fun JsonObject.list(name: String): JsonArray = member(name).asList(name)

internal fun JsonElement.asObject(name: String): JsonObject =
    requireNotNull(this as? JsonObject) { "\"$name\" is not an object" }

internal fun JsonElement.asList(name: String): JsonArray =
    requireNotNull(this as? JsonArray) { "\"$name\" is not a list" }

internal fun JsonElement.asText(name: String): String =
    requireNotNull((this as? JsonPrimitive)?.takeIf { it.isString }?.content) { "\"$name\" is not a text: $this" }

internal fun JsonElement.asWholeNumber(name: String): Int =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.content?.toIntOrNull()) {
        "\"$name\" is not a whole number: $this"
    }
