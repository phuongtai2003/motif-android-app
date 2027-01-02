package dev.taiphuong.motif.data.widget.mapper

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

private const val FORMAT_VERSION = 1
private const val MAX_ASKED = 3

internal data class HomeIndex(
    val nextId: Long = 1L,
    val ready: HomeWidgetId? = null,
    val asked: List<HomeWidgetId> = emptyList(),
    val places: Map<PlaceId, HomeWidgetId> = emptyMap(),
) {
    fun withReady(id: HomeWidgetId): HomeIndex = copy(
        nextId = id.value + 1L,
        ready = id,
        asked = (asked.filterNot { it == id } + id).takeLast(MAX_ASKED),
    )

    fun borrowed(id: HomeWidgetId, place: PlaceId): HomeIndex = copy(
        places = places + (place to id),
    )

    fun assigned(id: HomeWidgetId, place: PlaceId): HomeIndex = copy(
        asked = asked.filterNot { it == id },
        places = places + (place to id),
    )

    fun usedIds(): Set<Long> = (places.values + listOfNotNull(ready) + asked).map { it.value }.toSet()
}

internal fun HomeIndex.toJson(): String = JsonObject(
    buildMap {
        put("version", JsonPrimitive(FORMAT_VERSION))
        put("nextId", JsonPrimitive(nextId))
        ready?.let { put("ready", JsonPrimitive(it.value)) }
        put("asked", JsonArray(asked.map { JsonPrimitive(it.value) }))
        put(
            "places",
            JsonObject(
                places.entries.associate { (place, id) ->
                    "${place.value}" to JsonPrimitive(id.value)
                },
            ),
        )
    },
).toString()

internal fun parseHomeIndex(json: String): HomeIndex? = parseSafely {
    val root = Json.parseToJsonElement(json).asObject()
    val nextId = root["nextId"]?.asLong() ?: 1L
    val ready = root["ready"]?.asLongOrNull()?.let(::HomeWidgetId)
    val asked = root["asked"]?.asList()?.mapNotNull { it.asLongOrNull()?.let(::HomeWidgetId) }.orEmpty()
    val places = root["places"]?.asObject()?.entries?.mapNotNull { (placeKey, idValue) ->
        val place = placeKey.toIntOrNull() ?: return@mapNotNull null
        val id = idValue.asLongOrNull() ?: return@mapNotNull null
        PlaceId(place) to HomeWidgetId(id)
    }?.toMap().orEmpty()
    HomeIndex(nextId = nextId, ready = ready, asked = asked, places = places)
}

internal fun HomeWidget.toJson(): String = JsonObject(
    buildMap {
        put("version", JsonPrimitive(FORMAT_VERSION))
        put("template", JsonPrimitive(recipe.template))
        put("title", JsonPrimitive(recipe.title))
        put("slots", JsonObject(recipe.slots.mapValues { (_, v) -> JsonPrimitive(v) }))
        put("tokens", JsonObject(recipe.tokens.mapValues { (_, v) -> v.toJson() }))
        put("tags", JsonArray(recipe.tags.map(::JsonPrimitive)))
        recipe.blocks?.let { put("blocks", it.toJson()) }
        (setup as? WidgetSetup.Countdown)?.let { put("day", JsonPrimitive(it.day.toString())) }
    },
).toString()

internal fun parseHomeWidget(id: HomeWidgetId, json: String): HomeWidget? = parseSafely {
    val root = Json.parseToJsonElement(json).asObject()
    val template = root["template"]?.asText() ?: ARRANGED_TEMPLATE
    val title = root.text("title")
    val slots = root["slots"]?.asObject()?.mapValues { (_, v) -> v.asText() }.orEmpty()
    val tokens = root["tokens"]?.asObject()?.entries?.mapNotNull { (name, value) ->
        tokenValue(name, value)?.let { name to it }
    }?.toMap().orEmpty()
    val tags = root["tags"]?.asList()?.map { it.asText() }.orEmpty()
    val blocks = parseBlocks(root.obj("blocks"))
    val setup = root["day"]?.asText()?.let { WidgetSetup.Countdown(LocalDate.parse(it)) } ?: WidgetSetup.None
    HomeWidget(
        id = id,
        recipe = Recipe(template, title, slots, tokens, tags, blocks),
        setup = setup,
    )
}

internal fun liveTextsToJson(texts: List<LiveText>): String = JsonObject(
    mapOf(
        "version" to JsonPrimitive(FORMAT_VERSION),
        "texts" to JsonArray(texts.map { it.toJson() }),
    ),
).toString()

internal fun parseLiveTexts(json: String): List<LiveText>? = parseSafely {
    val root = Json.parseToJsonElement(json).asObject()
    root.list("texts").map { parseLiveText(it.asObject()) }
}

private fun BlockArrangement.toJson(): JsonObject = JsonObject(
    buildMap {
        put("type", JsonPrimitive(type.name))
        put("rows", JsonArray(rows.map { it.toJson() }))
        put("looks", JsonObject(looks.entries.associate { (kind, look) -> kind.name to JsonPrimitive(look.name) }))
        widget?.let { put("widget", JsonPrimitive(it.name)) }
    },
)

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

private fun parseBlocks(root: JsonObject): BlockArrangement {
    val type = ComponentType.entries.named(root.text("type"))
    val rows = root.list("rows").map { row ->
        val obj = row.asObject()
        BlockRow(
            blocks = obj.list("blocks").map { block ->
                val blockObj = block.asObject()
                Block(
                    kind = BlockKind.entries.named(blockObj.text("kind")),
                    lines = blockObj.list("lines").map { line -> line.asList().map { it.asText() } },
                )
            },
            isOnPanel = obj.member("isOnPanel").asBoolean(),
        )
    }
    val widget = root["widget"]?.let { WidgetKind.entries.named(it.asText()) }
    val validKinds = (rows.flatMap { row -> row.blocks.map { it.kind } } + widget?.filled.orEmpty()).toSet()
    val looks = root["looks"]?.asObject()?.entries?.mapNotNull { (kindName, lookValue) ->
        val kind = BlockKind.entries.find { it.name == kindName } ?: return@mapNotNull null
        if (kind !in validKinds) return@mapNotNull null
        val lookName = (lookValue as? JsonPrimitive)?.takeIf { it.isString }?.content
        val look = BlockLook.entries.find { it.name == lookName && it.kind == kind } ?: kind.defaultLook
        kind to look
    }?.toMap().orEmpty()
    return BlockArrangement(type = type, rows = rows, looks = looks, widget = widget)
}

private fun TokenValue.toJson(): JsonPrimitive = when (this) {
    is TokenValue.Color -> JsonPrimitive(hex)
    is TokenValue.Number -> JsonPrimitive(value)
    is TokenValue.Option -> JsonPrimitive(name)
}

private fun tokenValue(name: String, value: JsonElement): TokenValue? = when (sharedTokens[name]) {
    TokenSpec.Color -> TokenValue.Color(value.asText())
    is TokenSpec.Number -> TokenValue.Number(value.asInt())
    is TokenSpec.Option -> TokenValue.Option(value.asText())
    null -> null
}

private fun LiveText.toJson(): JsonObject {
    val text = this
    return JsonObject(
        buildMap {
            put("name", JsonPrimitive(text.name.name))
            put("left", JsonPrimitive(text.left))
            put("baseline", JsonPrimitive(text.baseline))
            put("width", JsonPrimitive(text.width))
            put("size", JsonPrimitive(text.size))
            put("isBold", JsonPrimitive(text.isBold))
            put("letterSpacing", JsonPrimitive(text.letterSpacing))
            put("color", JsonPrimitive(text.color))
            put("isCentered", JsonPrimitive(text.isCentered))
            put("isCapitals", JsonPrimitive(text.isCapitals))
            text.plate?.let { put("plate", it.toJson()) }
        },
    )
}

private fun TextPlate.toJson(): JsonObject = JsonObject(
    mapOf(
        "color" to JsonPrimitive(color),
        "radius" to JsonPrimitive(radius),
        "left" to JsonPrimitive(left),
        "top" to JsonPrimitive(top),
        "height" to JsonPrimitive(height),
    ),
)

private fun parseLiveText(root: JsonObject): LiveText = LiveText(
    name = LiveTextName.entries.named(root.text("name")),
    left = root.member("left").asFloat(),
    baseline = root.member("baseline").asFloat(),
    width = root.member("width").asFloat(),
    size = root.member("size").asFloat(),
    isBold = root.member("isBold").asBoolean(),
    letterSpacing = root.member("letterSpacing").asFloat(),
    color = root.member("color").asInt(),
    isCentered = root.member("isCentered").asBoolean(),
    isCapitals = root.member("isCapitals").asBoolean(),
    plate = root["plate"]?.asObject()?.let(::parsePlate),
)

private fun parsePlate(root: JsonObject): TextPlate = TextPlate(
    color = root.member("color").asInt(),
    radius = root.member("radius").asFloat(),
    left = root.member("left").asFloat(),
    top = root.member("top").asFloat(),
    height = root.member("height").asFloat(),
)

private inline fun <T> parseSafely(parse: () -> T): T? = try {
    parse()
} catch (_: SerializationException) {
    null
} catch (_: IllegalArgumentException) {
    null
}

private fun <T : Enum<T>> List<T>.named(name: String): T =
    requireNotNull(find { it.name == name }) { "Unknown name \"$name\"" }

private fun JsonObject.member(name: String): JsonElement = requireNotNull(this[name]) { "\"$name\" is missing" }

private fun JsonObject.text(name: String): String = member(name).asText()

private fun JsonObject.obj(name: String): JsonObject = member(name).asObject()

private fun JsonObject.list(name: String): JsonArray = member(name).asList()

private fun JsonElement.asObject(): JsonObject = requireNotNull(this as? JsonObject) { "Not an object" }

private fun JsonElement.asList(): JsonArray = requireNotNull(this as? JsonArray) { "Not a list" }

private fun JsonElement.asText(): String =
    requireNotNull((this as? JsonPrimitive)?.takeIf { it.isString }?.content) { "Not text" }

private fun JsonElement.asBoolean(): Boolean =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.booleanOrNull) { "Not boolean" }

private fun JsonElement.asInt(): Int =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull) { "Not int" }

private fun JsonElement.asLong(): Long = requireNotNull(asLongOrNull()) { "Not long" }

private fun JsonElement.asLongOrNull(): Long? = (this as? JsonPrimitive)?.takeUnless { it.isString }?.longOrNull

private fun JsonElement.asFloat(): Float =
    requireNotNull((this as? JsonPrimitive)?.takeUnless { it.isString }?.floatOrNull) { "Not float" }
