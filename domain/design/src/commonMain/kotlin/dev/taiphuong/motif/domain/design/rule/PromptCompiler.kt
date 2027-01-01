package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.PromptSegment
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.placeholder
import dev.taiphuong.motif.domain.design.model.resolved

fun compilePrompt(
    recipe: Recipe,
    manifest: TemplateManifest,
    wording: Map<String, TokenWording>,
    includeScreenSizes: Boolean,
): CompiledPrompt {
    val tokens = recipe.resolved(manifest).tokens
    val segments = mutableListOf<PromptSegment>()
    var position = 0
    placeholder.findAll(manifest.prompt).forEach { match ->
        val token = match.groupValues[1]
        val phrase = tokenPhrase(token, tokens, wording)
        val plain = manifest.prompt.substring(position, match.range.first)
        if (plain.isNotEmpty()) segments += PromptSegment.Plain(matchArticle(plain, phrase))
        segments += PromptSegment.Phrase(phrase, token)
        position = match.range.last + 1
    }
    val rest = manifest.prompt.substring(position)
    if (rest.isNotEmpty()) segments += PromptSegment.Plain(rest)
    if (includeScreenSizes) segments += PromptSegment.Plain(" ${manifest.responsivePrompt}")
    return CompiledPrompt(segments)
}

internal fun tokenPhrase(token: String, tokens: Map<String, TokenValue>, wording: Map<String, TokenWording>): String {
    val value = tokens.valueOf(token)
    val phrases = wording.wordingOf(token).phrases
    val phrase = when (value) {
        is TokenValue.Color -> phrases.firstOrNull()
        is TokenValue.Number -> phrases.find { it.max != null && value.value <= it.max }
        is TokenValue.Option -> phrases.find { it.option == value.name }
    }
    checkNotNull(phrase) { "Token $token has no phrase for $value." }
    return placeholder.replace(phrase.text) { match ->
        val name = match.groupValues[1]
        when {
            name == "value" -> valueText(token, tokens, wording)
            name == "name" && value is TokenValue.Color -> colorName(value.hex)
            else -> valueText(name, tokens, wording)
        }
    }
}

private fun valueText(token: String, tokens: Map<String, TokenValue>, wording: Map<String, TokenWording>): String =
    when (val value = tokens.valueOf(token)) {
        is TokenValue.Color -> value.hex.uppercase()
        is TokenValue.Number -> "${value.value}${wording.wordingOf(token).unit}"
        is TokenValue.Option -> value.name
    }

private fun Map<String, TokenValue>.valueOf(token: String): TokenValue =
    checkNotNull(this[token]) { "Token $token has no value." }

private fun Map<String, TokenWording>.wordingOf(token: String): TokenWording =
    checkNotNull(this[token]) { "Token $token has no wording." }

private fun matchArticle(plain: String, phrase: String): String =
    if (plain.endsWith(" a ", ignoreCase = true) && phrase.first() in "aeiou") plain.dropLast(1) + "n " else plain
