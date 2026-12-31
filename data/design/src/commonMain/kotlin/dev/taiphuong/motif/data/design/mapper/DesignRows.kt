package dev.taiphuong.motif.data.design.mapper

import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val textsByName = MapSerializer(String.serializer(), String.serializer())
private val texts = ListSerializer(String.serializer())

internal fun DesignEntity.toDesign(): Design? = try {
    Design(
        id = DesignId(id),
        recipe = Recipe(
            template = templateId,
            title = title,
            slots = Json.decodeFromString(textsByName, slotsJson),
            tokens = parseTokens(tokensJson),
            tags = Json.decodeFromString(texts, tagsJson),
            blocks = blocksJson?.let(::parseBlocks),
        ),
        isSaved = bookmarkedAt != null,
    )
} catch (_: IllegalArgumentException) {
    null
}

internal fun Recipe.toRow(type: ComponentType, source: DesignSource, createdAt: Long) = DesignEntity(
    templateId = template,
    componentType = type.name,
    title = title,
    tokensJson = JsonObject(tokens.mapValues { (_, value) -> value.toJson() }).toString(),
    slotsJson = Json.encodeToString(textsByName, slots),
    tagsJson = Json.encodeToString(texts, tags),
    source = source.name,
    parentId = null,
    userPrompt = null,
    feedId = null,
    position = null,
    createdAt = createdAt,
    seenAt = null,
    bookmarkedAt = null,
    hiddenAt = null,
    thumbnailPath = null,
    blocksJson = blocks?.toJson(),
)

private fun parseTokens(json: String): Map<String, TokenValue> = Json.parseToJsonElement(json).asObject("tokens")
    .filterKeys { it in sharedTokens }
    .mapValues { (name, value) -> tokenValue(name, value) }

private fun TokenValue.toJson(): JsonPrimitive = when (this) {
    is TokenValue.Color -> JsonPrimitive(hex)
    is TokenValue.Number -> JsonPrimitive(value)
    is TokenValue.Option -> JsonPrimitive(name)
}
