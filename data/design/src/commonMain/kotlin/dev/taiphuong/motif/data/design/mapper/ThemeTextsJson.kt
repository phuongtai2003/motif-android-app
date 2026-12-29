package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.design.model.ThemeTexts
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

internal fun parseThemeTexts(json: String): ThemeTexts {
    val root = Json.parseToJsonElement(json).asObject("The file of theme texts")
    return ThemeTexts(
        toneWords = root.obj("toneWords").mapValues { (tone, words) ->
            namingFailuresAfter("Tone $tone") { textList(tone, words) }
        },
        themes = root.obj("themes").map { (name, theme) -> textTheme(name, theme) },
    )
}

private fun textTheme(name: String, theme: JsonElement): TextTheme = namingFailuresAfter("Theme $name") {
    val members = theme.asObject(name)
    TextTheme(
        name = name,
        words = textList("words", members.list("words")),
        sets = members.obj("sets").mapValues { (template, sets) -> sets.asList(template).map(::textSet) },
    )
}

private fun textSet(set: JsonElement): Map<String, String> =
    set.asObject("a set").mapValues { (slot, text) -> text.asText(slot) }

private fun textList(name: String, texts: JsonElement): List<String> = texts.asList(name).map { it.asText(name) }
