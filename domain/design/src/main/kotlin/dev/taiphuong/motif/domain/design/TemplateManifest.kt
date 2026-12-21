package dev.taiphuong.motif.domain.design

data class TemplateManifest(
    val id: String,
    val component: String,
    val styles: List<String>,
    val slots: Map<String, SlotSpec>,
    val tokens: Map<String, TokenValue>,
) {
    init {
        require(id.isNotBlank()) { "A template needs an id." }
        require(tokens.keys.all { it in sharedTokens }) {
            "Template $id uses tokens that are not shared tokens: ${tokens.keys - sharedTokens.keys}"
        }
    }
}

data class SlotSpec(val maxLength: Int, val default: String) {
    init {
        require(maxLength > 0) { "A slot needs a maximum length above 0." }
        require(default.length <= maxLength) { "The default \"$default\" is longer than $maxLength." }
    }
}

sealed interface TokenSpec {
    data object Color : TokenSpec

    data class Number(val min: Int, val max: Int) : TokenSpec

    data class Option(val options: List<String>) : TokenSpec
}
