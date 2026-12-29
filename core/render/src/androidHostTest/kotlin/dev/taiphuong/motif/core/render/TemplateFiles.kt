package dev.taiphuong.motif.core.render

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal val projectRoot = generateSequence(File("").absoluteFile) { it.parentFile }
    .first { File(it, "gradlew").exists() }

private val templatesFolder =
    projectRoot.resolve("core/render/src/commonMain/kotlin/dev/taiphuong/motif/core/render/templates")

internal val templateSourceNames: Set<String> = templatesFolder.listFiles().orEmpty()
    .map { it.nameWithoutExtension }
    .filterNot { it.endsWith("Preview") }
    .toSet()

internal val templateFiles: List<TemplateFile> =
    projectRoot.resolve("data/design/assets/templates").listFiles().orEmpty().sorted().map(::TemplateFile)

internal class TemplateFile(manifest: File) {
    private val json = Json.parseToJsonElement(manifest.readText()).jsonObject

    val id: String = json.getValue("id").jsonPrimitive.content
    val sourceName: String = id.split("_").joinToString("") { it.replaceFirstChar(Char::uppercase) }
    val source: String by lazy { templatesFolder.resolve("$sourceName.kt").readText() }

    val defaults = Recipe(
        template = id,
        title = json.getValue("component").jsonPrimitive.content,
        slots = json.getValue("slots").jsonObject.mapValues { (_, slot) ->
            slot.jsonObject.getValue("default").jsonPrimitive.content
        },
        tokens = json.getValue("tokens").jsonObject.mapValues { (name, value) ->
            tokenValue(name, value.jsonPrimitive)
        },
        tags = emptyList(),
    )

    override fun toString(): String = id
}

private fun tokenValue(name: String, value: JsonPrimitive): TokenValue = when (sharedTokens.getValue(name)) {
    TokenSpec.Color -> TokenValue.Color(value.content)
    is TokenSpec.Number -> TokenValue.Number(value.int)
    is TokenSpec.Option -> TokenValue.Option(value.content)
}
