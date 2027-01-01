package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

private const val WIDGET = "widget"

internal fun BlockArrangement.toJson(): String = JsonObject(
    listOfNotNull(
        "type" to JsonPrimitive(type.name),
        "rows" to JsonArray(rows.map { it.toJson() }),
        "looks" to JsonObject(looks.entries.associate { (kind, look) -> kind.name to JsonPrimitive(look.name) }),
        widget?.let { WIDGET to JsonPrimitive(it.name) },
    ).toMap(),
).toString()

internal fun parseBlocks(json: String): BlockArrangement {
    val root = Json.parseToJsonElement(json).asObject("blocks")
    return BlockArrangement(
        type = ComponentType.entries.named(root.text("type")),
        rows = root.list("rows").map { blockRow(it.asObject("a row")) },
        looks = root.obj("looks").entries.associate { (kind, look) ->
            BlockKind.entries.named(kind) to BlockLook.entries.named(look.asText(kind))
        },
        widget = root[WIDGET]?.let { WidgetKind.entries.named(it.asText(WIDGET)) },
    )
}

private fun BlockRow.toJson() = JsonObject(
    mapOf(
        "isOnPanel" to JsonPrimitive(isOnPanel),
        "blocks" to JsonArray(blocks.map { it.toJson() }),
    ),
)

private fun Block.toJson() = JsonObject(
    mapOf(
        "kind" to JsonPrimitive(kind.name),
        "lines" to JsonArray(lines.map { line -> JsonArray(line.map(::JsonPrimitive)) }),
    ),
)

private fun blockRow(row: JsonObject) = BlockRow(
    blocks = row.list("blocks").map { block(it.asObject("a block")) },
    isOnPanel = row.member("isOnPanel").asBoolean("isOnPanel"),
)

private fun block(block: JsonObject) = Block(
    kind = BlockKind.entries.named(block.text("kind")),
    lines = block.list("lines").map { line -> line.asList("a line").map { it.asText("a value") } },
)

private fun <T : Enum<T>> List<T>.named(name: String): T =
    requireNotNull(find { it.name == name }) { "unknown name \"$name\"" }

private fun JsonElement.asBoolean(name: String): Boolean =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.booleanOrNull) {
        "\"$name\" is not true or false: $this"
    }
