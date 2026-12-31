package dev.taiphuong.motif.data.generation.repository

import dev.taiphuong.motif.data.generation.MODEL_LIST_JSON
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

internal class ModelCatalog(private val readJson: () -> String = { MODEL_LIST_JSON }) {
    val models: List<ModelInfo> by lazy { parseModelCatalog(readJson()) }
}

internal fun parseModelCatalog(json: String): List<ModelInfo> =
    Json.parseToJsonElement(json).asObject("The model list").list("models").map { modelInfo(it.asObject("a model")) }

private fun modelInfo(model: JsonObject) = ModelInfo(
    name = model.text("name"),
    description = model.text("description"),
    repository = model.text("modelId"),
    revision = model.text("commitHash"),
    fileName = model.text("modelFile"),
    sizeBytes = model.wholeNumber("sizeInBytes"),
    sha256 = model.text("sha256"),
    memoryGb = model.wholeNumber("minDeviceMemoryInGb").toInt(),
    cacheBytes = model.wholeNumber("cacheSizeInBytes"),
    canBeRecommended = model.flag("recommended"),
    isSlow = model.flag("slow"),
    canArrange = model.flag("canArrange"),
)

private fun JsonObject.member(name: String): JsonElement = requireNotNull(this[name]) { "\"$name\" is missing" }

private fun JsonObject.list(name: String): JsonArray =
    requireNotNull(member(name) as? JsonArray) { "\"$name\" is not a list" }

private fun JsonObject.text(name: String): String {
    val value = member(name)
    return requireNotNull((value as? JsonPrimitive)?.takeIf { it.isString }?.content) {
        "\"$name\" is not a text: $value"
    }
}

private fun JsonObject.wholeNumber(name: String): Long {
    val value = member(name)
    return requireNotNull((value as? JsonPrimitive)?.takeUnless { it.isString }?.content?.toLongOrNull()) {
        "\"$name\" is not a whole number: $value"
    }
}

private fun JsonObject.flag(name: String): Boolean {
    val value = this[name] ?: return false
    return requireNotNull((value as? JsonPrimitive)?.takeUnless { it.isString }?.booleanOrNull) {
        "\"$name\" is not true or false: $value"
    }
}

private fun JsonElement.asObject(name: String): JsonObject =
    requireNotNull(this as? JsonObject) { "\"$name\" is not an object" }
