package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.model.sharedTokens
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

internal fun parsePresets(json: String): Presets {
    val root = Json.parseToJsonElement(json).asObject("The preset file")
    return Presets(
        styles = root.obj("styles").map { (name, ranges) -> stylePreset(name, ranges) },
        tones = root.obj("tones").map { (name, palettes) -> tonePreset(name, palettes) },
    )
}

private fun stylePreset(name: String, ranges: JsonElement): StylePreset = namingFailuresAfter("Style $name") {
    StylePreset(name, ranges.asObject(name).mapValues { (token, range) -> tokenRange(token, range) })
}

private fun tokenRange(token: String, range: JsonElement): TokenSpec =
    when (requireNotNull(sharedTokens[token]) { "unknown token \"$token\"" }) {
        TokenSpec.Color -> TokenSpec.Color
        is TokenSpec.Number -> numberRange(token, range)
        is TokenSpec.Option -> TokenSpec.Option(range.asList(token).map { it.asText(token) })
    }

private fun numberRange(token: String, range: JsonElement): TokenSpec.Number {
    val ends = range.asList(token).map { it.asWholeNumber(token) }
    require(ends.size == 2) { "\"$token\" needs a low end and a high end: $range" }
    return TokenSpec.Number(min = ends.first(), max = ends.last())
}

private fun tonePreset(name: String, palettes: JsonElement): TonePreset = namingFailuresAfter("Tone $name") {
    TonePreset(name, palettes.asList(name).map { palette(it.asObject("a palette")) })
}

private fun palette(colors: JsonObject) =
    Palette(colors.mapValues { (token, color) -> TokenValue.Color(color.asText(token)) })
