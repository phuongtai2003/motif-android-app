package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

internal const val EXAMPLE_TITLE = "Tidal Glass"
private const val HEX_COLOR_PATTERN = "^#[0-9A-Fa-f]{6}$"

fun buildRecipePrompt(request: GenerationRequest, templates: List<TemplateManifest>): String {
    require(templates.isNotEmpty()) { "A prompt needs at least one template." }
    val avoidTitles = request.recentTitles.joinToString { "\"$it\"" }.ifEmpty { "none" }
    return buildString {
        appendLine("You choose values for a UI design. Reply with one JSON object and nothing else.")
        appendLine()
        appendLine(
            "Goal: ${request.component} for the theme \"${request.theme}\", " +
                "style: ${request.styles.joinToString()}, colors: ${request.tone}.",
        )
        appendLine("User request: ${request.userPrompt?.takeIf { it.isNotBlank() } ?: "none"}")
        appendLine()
        appendLine("Templates you may use:")
        templates.forEach { appendLine(describeTemplate(it)) }
        appendLine()
        appendLine("Rules:")
        appendLine("- \"template\" must be one of the ids above.")
        appendLine("- Colors are #RRGGBB. Text must be easy to read on its background.")
        appendLine("- Numbers must be inside the given ranges.")
        appendLine("- Do not reuse these titles: $avoidTitles")
        appendLine("- \"tags\" has 2 to 4 short lowercase words.")
        appendLine()
        appendLine("Example:")
        append(exampleRecipe(templates.first()))
    }
}

fun buildRetryPrompt(firstPrompt: String, error: String): String =
    "$firstPrompt\n\nYour last reply was not valid: $error\nReply again with one JSON object and nothing else."

fun buildRecipeSchema(templates: List<TemplateManifest>): String {
    val slotLengths = templates.flatMap { it.slots.entries }.groupBy({ it.key }, { it.value.maxLength })
    val tokenNames = templates.flatMap { it.tokens.keys }.distinct()
    return buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("template") {
                put("type", "string")
                putJsonArray("enum") { templates.forEach { add(it.id) } }
            }
            putJsonObject("title") { put("type", "string") }
            putJsonObject("slots") {
                put("type", "object")
                putJsonObject("properties") {
                    slotLengths.forEach { (name, lengths) ->
                        putJsonObject(name) {
                            put("type", "string")
                            put("maxLength", lengths.max())
                        }
                    }
                }
                put("additionalProperties", false)
            }
            putJsonObject("tokens") {
                put("type", "object")
                putJsonObject("properties") {
                    tokenNames.forEach { name -> put(name, tokenSchema(sharedTokens.getValue(name))) }
                }
                put("additionalProperties", false)
            }
            putJsonObject("tags") {
                put("type", "array")
                putJsonObject("items") { put("type", "string") }
                put("minItems", 2)
                put("maxItems", 4)
            }
        }
        putJsonArray("required") { listOf("template", "title", "slots", "tokens", "tags").forEach { add(it) } }
        put("additionalProperties", false)
    }.toString()
}

private fun describeTemplate(template: TemplateManifest): String {
    val slots = template.slots.entries.joinToString { (name, spec) -> "$name (at most ${spec.maxLength} characters)" }
    val tokens = template.tokens.keys.joinToString { name -> "$name (${describeToken(sharedTokens.getValue(name))})" }
    return "- id: ${template.id}, component: ${template.component}\n  slots: $slots\n  tokens: $tokens"
}

private fun describeToken(spec: TokenSpec): String = when (spec) {
    TokenSpec.Color -> "#RRGGBB"
    is TokenSpec.Number -> "whole number from ${spec.min} to ${spec.max}"
    is TokenSpec.Option -> "one of ${spec.options.joinToString()}"
}

private fun tokenSchema(spec: TokenSpec): JsonObject = buildJsonObject {
    when (spec) {
        TokenSpec.Color -> {
            put("type", "string")
            put("pattern", HEX_COLOR_PATTERN)
        }

        is TokenSpec.Number -> {
            put("type", "integer")
            put("minimum", spec.min)
            put("maximum", spec.max)
        }

        is TokenSpec.Option -> {
            put("type", "string")
            put("enum", JsonArray(spec.options.map(::JsonPrimitive)))
        }
    }
}

private fun exampleRecipe(template: TemplateManifest): String = buildJsonObject {
    put("template", template.id)
    put("title", EXAMPLE_TITLE)
    putJsonObject("slots") { template.slots.forEach { (name, spec) -> put(name, spec.default) } }
    putJsonObject("tokens") {
        template.tokens.forEach { (name, value) ->
            when (value) {
                is TokenValue.Color -> put(name, value.hex)
                is TokenValue.Number -> put(name, value.value)
                is TokenValue.Option -> put(name, value.name)
            }
        }
    }
    put("tags", buildJsonArray { template.styles.take(4).forEach { add(it) } })
}.toString()
