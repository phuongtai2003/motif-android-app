package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.model.sortableTypes
import kotlinx.serialization.json.JsonObject

internal fun parseWishes(reply: String, choices: WishChoices): DesignWishes =
    when (val read = readJsonObjects(reply).first()) {
        is JsonRead.Failed -> DesignWishes()
        is JsonRead.Object -> readWishes(read.json, choices)
    }

private fun readWishes(json: JsonObject, choices: WishChoices): DesignWishes {
    val component = json["component"].asText()
    return DesignWishes(
        component = sortableTypes.find { isSameName(it.requestName, component) },
        theme = choices.themes.findName(json["theme"].asText()),
        styles = json["styles"].asTextList().mapNotNull(choices.styles::findName).distinct().take(MOST_STYLES),
        tone = choices.tones.findName(json["tone"].asText()),
    )
}

private fun List<String>.findName(written: String?): String? = find { isSameName(it, written) }

private fun isSameName(name: String, written: String?): Boolean = name.equals(written?.trim(), ignoreCase = true)
