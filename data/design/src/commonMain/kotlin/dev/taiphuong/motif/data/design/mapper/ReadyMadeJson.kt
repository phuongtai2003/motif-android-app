package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.ReadyMade
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

internal fun parseReadyMade(theme: String, json: String): List<ReadyMade> = namingFailuresAfter("Theme $theme") {
    Json.parseToJsonElement(json).asObject("A file of ready-made designs").list("designs")
        .map { readyMade(theme, it.asObject("a design")) }
}

private fun readyMade(theme: String, design: JsonObject): ReadyMade {
    val title = design.text("title")
    return namingFailuresAfter(title) {
        val type = componentType(design.text("type"))
        val lines = design.list("lines").map { it.asText("a line") }
        lines.forEach { line -> requireNotNull(readBlocks(line, type)) { "the line \"$line\" can't be read" } }
        ReadyMade(
            theme = theme,
            subject = design.text("subject"),
            title = title,
            blocks = requireNotNull(readBlocks(lines.joinToString("\n"), type)) { "it has no lines" },
        )
    }
}
