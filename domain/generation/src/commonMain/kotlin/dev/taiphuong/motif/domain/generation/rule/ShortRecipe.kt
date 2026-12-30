package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.domain.design.model.RawRecipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

private const val NAME = "name"
private const val NEVER_ABOUT_THE_DESIGN =
    "The name and the texts never describe the style, the colors or the design itself."

fun buildShortPrompt(request: GenerationRequest, template: TemplateManifest): String = buildString {
    appendLine("Choose names and colors for a UI design.")
    if (request.userPrompt.isNullOrBlank()) {
        appendPageRequest(request)
    } else {
        appendUserRequest(request, request.userPrompt)
    }
    appendLine("Reply with one line of minified JSON. No code block, no line breaks, no extra spaces.")
    appendRules(template, request.recentTitles)
}

fun buildShortBatchPrompt(requests: List<GenerationRequest>, template: TemplateManifest): String = buildString {
    require(requests.isNotEmpty()) { "A batch needs at least one request." }
    appendLine("Choose names and colors for ${requests.size} UI designs. Each one is a ${template.component}.")
    requests.forEachIndexed { index, request -> appendLine("${index + 1}. ${describeLook(request)}") }
    appendLine(
        "Reply with ${requests.size} lines in the same order. Each line is the minified JSON of one design. " +
            "No code block, no numbering, no extra spaces.",
    )
    appendRules(template, requests.first().recentTitles)
}

fun parseShortRecipe(reply: String, template: TemplateManifest): ParseResult =
    parseShortRecipes(reply, template).first()

fun parseShortRecipes(reply: String, template: TemplateManifest): List<ParseResult> =
    readJsonObjects(reply).map { read ->
        when (read) {
            is JsonRead.Failed -> ParseResult.Failed(read.error)
            is JsonRead.Object -> readShortRecipe(read.json, template)
        }
    }

private fun readShortRecipe(json: JsonObject, template: TemplateManifest): ParseResult {
    val textKeys = setOf(NAME) + template.slots.keys
    val missing = requiredKeys(template).filter { it !in json || (it in textKeys && json[it].asText().isNullOrBlank()) }
    if (missing.isNotEmpty()) return ParseResult.Failed("These keys are missing: ${missing.joinToString()}.")
    return ParseResult.Parsed(
        RawRecipe(
            template = template.id,
            title = json[NAME].asText(),
            slots = json.asTextMap().filterKeys { it in template.slots },
            tokens = json.asTextMap().filterKeys { it in template.colorKeys() },
            tags = json["tags"].asTextList(),
        ),
    )
}

private fun requiredKeys(template: TemplateManifest): Set<String> =
    setOf(NAME) + template.slots.keys + template.colorKeys() + "tags"

private fun TemplateManifest.colorKeys(): Set<String> = tokens.filterValues { it is TokenValue.Color }.keys

private fun StringBuilder.appendPageRequest(request: GenerationRequest) {
    appendLine("Goal: a ${request.component} about ${request.theme}, ${describeStyleAndColors(request)}.")
    appendLine("The name and the texts are about one concrete thing from ${request.theme}.")
    appendLine(NEVER_ABOUT_THE_DESIGN)
    appendLine("Choose other colors and other texts than the example.")
}

private fun StringBuilder.appendUserRequest(request: GenerationRequest, userPrompt: String) {
    val look = describeStyleAndColors(request)
    appendLine("User request: \"${asOneLineWithoutQuotes(userPrompt)}\"")
    if (request.isThemeChanged) {
        appendLine("Goal: a ${request.component} about ${request.theme}, for this request, $look.")
        appendLine("The name and the texts are about ${request.theme}, also when the request is about something else.")
    } else {
        appendLine("Goal: a ${request.component} for this request, $look.")
        appendLine(
            "The name and the texts are about the topic of the request. " +
                "If it names none, they are about ${request.theme}.",
        )
    }
    appendLine(NEVER_ABOUT_THE_DESIGN)
}

private fun describeStyleAndColors(request: GenerationRequest): String =
    "style ${request.styles.joinToString()}, colors ${withHint(request.tone, toneHints[request.tone])}"

private fun describeLook(request: GenerationRequest): String =
    "theme \"${request.theme}\", style ${request.styles.joinToString()}, colors ${request.tone}"

private fun StringBuilder.appendRules(template: TemplateManifest, recentNames: List<String>) {
    val lengths = template.slots.entries.joinToString { (name, spec) ->
        "\"$name\" at most ${spec.maxLength} characters"
    }
    appendLine("\"$NAME\" is the name of the design. $lengths.")
    appendLine("Colors are #RRGGBB. Text must be easy to read on its background.")
    if (recentNames.isNotEmpty()) appendLine("Do not reuse these names: ${recentNames.joinToString { "\"$it\"" }}")
    appendLine("Every design has all of these keys: ${requiredKeys(template).joinToString()}.")
    appendLine("Example:")
    append(shortExample(template))
}

private fun shortExample(template: TemplateManifest): String = buildJsonObject {
    put(NAME, EXAMPLE_TITLE)
    template.slots.forEach { (name, spec) -> put(name, spec.default) }
    template.tokens.forEach { (name, value) -> if (value is TokenValue.Color) put(name, value.hex) }
    putJsonArray("tags") { template.styles.forEach { add(it) } }
}.toString()
