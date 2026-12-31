package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.RawRecipe
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.isHexColor
import dev.taiphuong.motif.domain.design.model.sharedTokens
import kotlin.math.roundToInt

sealed interface ValidationResult {
    data class Valid(val recipe: Recipe, val repairs: List<String>) : ValidationResult

    data class Invalid(val error: String) : ValidationResult
}

internal const val MAX_TAGS = 4
internal const val MIN_TEXT_CONTRAST = 4.5

fun validateRecipe(raw: RawRecipe, templates: List<TemplateManifest>): ValidationResult {
    val ids = templates.joinToString { it.id }
    val templateId = raw.template?.trim()
    if (templateId.isNullOrEmpty()) return ValidationResult.Invalid("\"template\" is missing. Use one of: $ids.")
    val manifest = templates.find { it.id == templateId }
        ?: return ValidationResult.Invalid("Unknown template \"$templateId\". Use one of: $ids.")

    val repairs = mutableListOf<String>()
    val title = raw.title?.trim()?.takeIf { it.isNotEmpty() } ?: manifest.component.also {
        repairs += "title was missing, used \"$it\""
    }
    val slots = repairSlots(raw.slots, manifest, repairs)
    val tokens = repairTokens(raw.tokens, manifest, repairs)
    fixTextContrast(tokens, manifest, repairs)
    val tags = raw.tags.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.take(MAX_TAGS)
    if (tags != raw.tags) repairs += "tags changed from ${raw.tags} to $tags"

    return ValidationResult.Valid(Recipe(manifest.id, title, slots, tokens, tags), repairs)
}

private fun repairSlots(
    raw: Map<String, String>,
    manifest: TemplateManifest,
    repairs: MutableList<String>,
): Map<String, String> = buildMap {
    raw.forEach { (name, value) ->
        val spec = manifest.slots[name]
        if (spec == null) {
            repairs += "dropped unknown slot \"$name\""
            return@forEach
        }
        val cleaned = value.replace(Regex("\\s*[\\r\\n]+\\s*"), " ").trim().cutTo(spec.maxLength)
        when {
            cleaned.isEmpty() -> repairs += "slot \"$name\" was empty, used the default"

            cleaned != value -> {
                repairs += "slot \"$name\" trimmed to \"$cleaned\""
                put(name, cleaned)
            }

            else -> put(name, cleaned)
        }
    }
}

internal fun String.cutTo(maxLength: Int): String =
    take(maxLength).dropLastWhile { it.isHighSurrogate() }.trimEnd()

private fun repairTokens(
    raw: Map<String, String>,
    manifest: TemplateManifest,
    repairs: MutableList<String>,
): MutableMap<String, TokenValue> {
    val tokens = linkedMapOf<String, TokenValue>()
    raw.forEach { (name, value) ->
        val default = manifest.tokens[name]
        val spec = sharedTokens[name]
        if (default == null || spec == null) {
            repairs += "dropped unknown token \"$name\""
            return@forEach
        }
        val repaired = repairToken(spec, value.trim())
        if (repaired == null) {
            repairs += "token \"$name\" had a bad value \"$value\", used the default"
            tokens[name] = default
        } else {
            if (repaired.asText() != value) {
                repairs += "token \"$name\" changed from \"$value\" to \"${repaired.asText()}\""
            }
            tokens[name] = repaired
        }
    }
    return tokens
}

private fun repairToken(spec: TokenSpec, value: String): TokenValue? = when (spec) {
    TokenSpec.Color -> if (isHexColor(value)) TokenValue.Color(value) else null

    is TokenSpec.Number -> value.toDoubleOrNull()?.takeIf { it.isFinite() }
        ?.let { TokenValue.Number(it.roundToInt().coerceIn(spec.min, spec.max)) }

    is TokenSpec.Option -> if (value in spec.options) TokenValue.Option(value) else null
}

private fun TokenValue.asText(): String = when (this) {
    is TokenValue.Color -> hex
    is TokenValue.Number -> value.toString()
    is TokenValue.Option -> name
}

private fun fixTextContrast(
    tokens: MutableMap<String, TokenValue>,
    manifest: TemplateManifest,
    repairs: MutableList<String>,
) {
    val allTokens = manifest.tokens + tokens
    val text = allTokens["text"] as? TokenValue.Color ?: return
    val behind = colorBehindText(allTokens) ?: return
    if (contrastRatio(text.hex, behind) >= MIN_TEXT_CONTRAST) return
    val readable = strongestTextColor(behind)
    tokens["text"] = TokenValue.Color(readable)
    repairs += "text color ${text.hex} was hard to read on $behind, used $readable"
}
