package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.defaultTokens

data class Recipe(
    val template: String,
    val title: String,
    val slots: Map<String, String>,
    val tokens: Map<String, TokenValue>,
    val tags: List<String>,
    val blocks: BlockArrangement? = null,
) {
    init {
        require(template.isNotBlank()) { "A recipe needs a template id." }
        require(title.isNotBlank()) { "A recipe needs a title." }
    }
}

fun Recipe.resolved(manifest: TemplateManifest): Recipe = copy(
    slots = manifest.slots.mapValues { it.value.default } + slots,
    tokens = (if (blocks == null) manifest.tokens else defaultTokens) + tokens,
    blocks = blocks?.let { it.copy(looks = it.kinds.associateWith(it::lookOf)) },
)

fun Recipe.usesToken(name: String): Boolean =
    name != "pressDuration" || tokens["pressEase"] != TokenValue.Option("spring")

data class RawRecipe(
    val template: String?,
    val title: String?,
    val slots: Map<String, String>,
    val tokens: Map<String, String>,
    val tags: List<String>,
)

sealed interface TokenValue {
    data class Color(val hex: String) : TokenValue {
        init {
            require(isHexColor(hex)) { "A color is #RRGGBB, not \"$hex\"." }
        }
    }

    data class Number(val value: Int) : TokenValue

    data class Option(val name: String) : TokenValue
}

private val hexColor = Regex("^#[0-9A-Fa-f]{6}$")

fun isHexColor(text: String): Boolean = hexColor.matches(text)
