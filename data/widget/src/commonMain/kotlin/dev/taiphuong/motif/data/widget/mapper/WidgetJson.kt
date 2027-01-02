package dev.taiphuong.motif.data.widget.mapper

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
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
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.TextPicture
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetDay
import dev.taiphuong.motif.domain.widget.model.WidgetDays
import dev.taiphuong.motif.domain.widget.model.WidgetPage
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
private const val DESIGN_OF_THE_DAY = "DESIGN_OF_THE_DAY"

internal data class HomeIndex(
    val nextId: Long = 1L,
    val ready: HomeWidgetId? = null,
    val asked: List<HomeWidgetId> = emptyList(),
    val places: Map<PlaceId, HomeWidgetId> = emptyMap(),
) {
    fun withReady(id: HomeWidgetId): HomeIndex = copy(
        nextId = maxOf(nextId, id.value + 1L),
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

internal fun WidgetCopy.toJson(): String = when (this) {
    is HomeWidget -> toWidgetJson()
    is DesignOfTheDay -> toWidgetJson()
}.toString()

private fun HomeWidget.toWidgetJson() = JsonObject(
    buildMap {
        put("version", JsonPrimitive(FORMAT_VERSION))
        putAll(recipe.toJson())
        (setup as? WidgetSetup.Countdown)?.let { put("day", JsonPrimitive(it.day.toString())) }
    },
)

private fun DesignOfTheDay.toWidgetJson() = JsonObject(
    mapOf(
        "version" to JsonPrimitive(FORMAT_VERSION),
        "firstDay" to JsonPrimitive(firstDay.toString()),
        "designs" to JsonArray(designs.map { it.toJson() }),
    ),
)

private fun DayDesign.toJson() = JsonObject(
    mapOf(
        "id" to JsonPrimitive(id.value),
        "recipe" to recipe.toJson(),
    ),
)

private fun Recipe.toJson() = JsonObject(
    buildMap {
        put("template", JsonPrimitive(template))
        put("title", JsonPrimitive(title))
        put("slots", JsonObject(slots.mapValues { (_, v) -> JsonPrimitive(v) }))
        put("tokens", JsonObject(tokens.mapValues { (_, v) -> v.toJson() }))
        put("tags", JsonArray(tags.map(::JsonPrimitive)))
        blocks?.let { put("blocks", it.toJson()) }
    },
)

internal fun parseWidgetCopy(id: HomeWidgetId, json: String): WidgetCopy? = parseSafely {
    val root = Json.parseToJsonElement(json).asObject()
    if ("designs" in root) parseDesignOfTheDay(id, root) else parseHomeWidget(id, root)
}

private fun parseHomeWidget(id: HomeWidgetId, root: JsonObject) = HomeWidget(
    id = id,
    recipe = parseRecipe(root),
    setup = root["day"]?.asText()?.let { WidgetSetup.Countdown(LocalDate.parse(it)) } ?: WidgetSetup.None,
)

private fun parseDesignOfTheDay(id: HomeWidgetId, root: JsonObject) = DesignOfTheDay(
    id = id,
    designs = root.list("designs").map { parseDayDesign(it.asObject()) },
    firstDay = LocalDate.parse(root.text("firstDay")),
)

private fun parseDayDesign(root: JsonObject) = DayDesign(
    id = DesignId(root.member("id").asLong()),
    recipe = parseRecipe(root.obj("recipe")),
)

private fun parseRecipe(root: JsonObject) = Recipe(
    template = root["template"]?.asText() ?: ARRANGED_TEMPLATE,
    title = root.text("title"),
    slots = root["slots"]?.asObject()?.mapValues { (_, v) -> v.asText() }.orEmpty(),
    tokens = root["tokens"]?.asObject()?.entries?.mapNotNull { (name, value) ->
        tokenValue(name, value)?.let { name to it }
    }?.toMap().orEmpty(),
    tags = root["tags"]?.asList()?.map { it.asText() }.orEmpty(),
    blocks = root["blocks"]?.asObject()?.let(::parseBlocks),
)

internal data class StoredPiece(
    val name: LiveTextName,
    val text: String,
    val file: String,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val advance: Float,
    val advances: Map<String, Float>,
)

internal data class ParsedPage(val texts: List<LiveText>, val pieces: List<StoredPiece>)

internal fun pageToJson(page: WidgetPage): String = JsonObject(
    mapOf(
        "version" to JsonPrimitive(FORMAT_VERSION),
        "texts" to JsonArray(page.texts.map { it.toJson() }),
        "pieces" to JsonArray(page.pieces.mapIndexed { index, piece -> piece.toJson("$index.png") }),
    ),
).toString()

internal fun parsePage(json: String): ParsedPage? = parseSafely {
    val root = Json.parseToJsonElement(json).asObject()
    val texts = root.list("texts").map { parseLiveText(it.asObject()) }
    val pieces = root["pieces"]?.asList()?.map { parseStoredPiece(it.asObject()) }.orEmpty()
    ParsedPage(texts, pieces)
}

internal fun daysToJson(widget: WidgetCopy, days: WidgetDays): String = JsonObject(
    mapOf(
        "version" to JsonPrimitive(FORMAT_VERSION),
        "title" to JsonPrimitive(widget.title),
        "kind" to JsonPrimitive(widget.kindName()),
        "background" to JsonPrimitive(days.background),
        "textColor" to JsonPrimitive(days.textColor),
        "areas" to JsonArray(
            days.areas.map { JsonArray(listOf(JsonPrimitive(it.width), JsonPrimitive(it.height))) },
        ),
        "days" to JsonArray(days.days.map { it.toJson() }),
    ),
).toString()

private fun WidgetCopy.kindName(): String = when (this) {
    is HomeWidget -> kind.name
    is DesignOfTheDay -> DESIGN_OF_THE_DAY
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

private fun TextPicture.toJson(file: String): JsonObject = JsonObject(
    mapOf(
        "name" to JsonPrimitive(name.name),
        "text" to JsonPrimitive(text),
        "file" to JsonPrimitive(file),
        "left" to JsonPrimitive(left),
        "top" to JsonPrimitive(top),
        "width" to JsonPrimitive(width),
        "height" to JsonPrimitive(height),
        "advance" to JsonPrimitive(advance),
        "advances" to JsonObject(advances.mapValues { (_, width) -> JsonPrimitive(width) }),
    ),
)

private fun parseStoredPiece(root: JsonObject): StoredPiece = StoredPiece(
    name = LiveTextName.entries.named(root.text("name")),
    text = root.text("text"),
    file = root.text("file"),
    left = root.member("left").asFloat(),
    top = root.member("top").asFloat(),
    width = root.member("width").asFloat(),
    height = root.member("height").asFloat(),
    advance = root.member("advance").asFloat(),
    advances = root["advances"]?.asObject()?.mapValues { (_, width) -> width.asFloat() }.orEmpty(),
)

private fun WidgetDay.toJson(): JsonObject = JsonObject(
    mapOf(
        "day" to JsonPrimitive(day.toString()),
        "page" to JsonPrimitive(page.value),
        "texts" to JsonObject(
            texts.entries.associate { (name, parts) -> name.name to JsonArray(parts.map(::JsonPrimitive)) },
        ),
        "sentence" to JsonPrimitive(sentence),
    ),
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
