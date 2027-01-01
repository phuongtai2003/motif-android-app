package dev.taiphuong.motif.core.render

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private val assetsFolder = projectRoot.resolve("data/design/assets")

internal val readyMadeByTheme: Map<String, List<ReadyMade>> by lazy {
    allReadyMadeByTheme.mapValues { (_, designs) -> designs.filter { it.blocks.widget == null } }
}

internal val readyMadeWidgetsByTheme: Map<String, List<ReadyMade>> by lazy {
    allReadyMadeByTheme.mapValues { (_, designs) -> designs.filter { it.blocks.widget != null } }
}

private val allReadyMadeByTheme: Map<String, List<ReadyMade>> by lazy {
    assetsFolder.resolve("ready-made").listFiles().orEmpty().sorted().associate { file ->
        val theme = file.nameWithoutExtension
        theme to readJson(file).getValue("designs").jsonArray.map { readDesign(theme, it.jsonObject) }
    }
}

internal val presetsOfApp: Presets by lazy {
    val presets = readJson(assetsFolder.resolve("presets.json"))
    Presets(
        styles = presets.getValue("styles").jsonObject.map { (name, ranges) ->
            StylePreset(name, ranges.jsonObject.mapValues { (token, range) -> readRange(token, range) })
        },
        tones = presets.getValue("tones").jsonObject.map { (name, palettes) ->
            TonePreset(name, palettes.jsonArray.map { palette -> readPalette(palette.jsonObject) })
        },
    )
}

private fun readJson(file: File): JsonObject = Json.parseToJsonElement(file.readText()).jsonObject

private fun readDesign(theme: String, design: JsonObject) = ReadyMade(
    theme = theme,
    subject = design.textOf("subject"),
    title = design.textOf("title"),
    blocks = readArrangement(design),
)

private fun readArrangement(design: JsonObject): BlockArrangement {
    val type = ComponentType.valueOf(design.textOf("type").uppercase())
    val lines = design.getValue("lines").jsonArray.joinToString("\n") { it.jsonPrimitive.content }
    val blocks = if (type == ComponentType.WIDGET) {
        readWidget(lines, WidgetKind.valueOf(design.textOf("widget").uppercase()))
    } else {
        readBlocks(lines, type)
    }
    return checkNotNull(blocks) { "$design has no lines" }
}

private fun JsonObject.textOf(name: String): String = getValue(name).jsonPrimitive.content

private fun readRange(token: String, range: JsonElement): TokenSpec = when (sharedTokens.getValue(token)) {
    is TokenSpec.Option -> TokenSpec.Option(range.jsonArray.map { it.jsonPrimitive.content })
    else -> range.jsonArray.map { it.jsonPrimitive.int }.let { (min, max) -> TokenSpec.Number(min, max) }
}

private fun readPalette(palette: JsonObject) =
    Palette(palette.mapValues { (_, color) -> TokenValue.Color(color.jsonPrimitive.content) })
