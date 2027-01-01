package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

internal fun parseReadyMade(theme: String, json: String): List<ReadyMade> = namingFailuresAfter("Theme $theme") {
    Json.parseToJsonElement(json).asObject("A file of ready-made designs").list("designs")
        .map { readyMade(theme, it.asObject("a design")) }
}

private fun readyMade(theme: String, design: JsonObject): ReadyMade {
    val title = design.text("title")
    return namingFailuresAfter(title) {
        val lines = design.list("lines").map { it.asText("a line") }
        lines.forEach { line ->
            requireNotNull(readBlocks(line, ComponentType.SCREEN)) { "the line \"$line\" can't be read" }
        }
        ReadyMade(
            theme = theme,
            subject = design.text("subject"),
            title = title,
            blocks = blocksOf(design, lines.joinToString("\n")),
        )
    }
}

private fun blocksOf(design: JsonObject, lines: String): BlockArrangement {
    val type = componentType(design.text("type"))
    if (type != ComponentType.WIDGET) return requireNotNull(readBlocks(lines, type)) { "it has no lines" }
    val kind = widgetKind(design.text("widget"))
    return requireNotNull(readWidget(lines, kind)) { "a block of the widget is missing" }
}

private fun widgetKind(name: String): WidgetKind =
    requireNotNull(WidgetKind.entries.find { it.name.lowercase() == name }) { "unknown widget \"$name\"" }
