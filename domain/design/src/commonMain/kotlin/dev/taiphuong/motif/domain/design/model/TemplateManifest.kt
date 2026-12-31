package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.model.ComponentType

internal val placeholder = Regex("""\{([^}]*)\}""")

data class TemplateManifest(
    val id: String,
    val type: ComponentType,
    val component: String,
    val styles: List<String>,
    val slots: Map<String, SlotSpec>,
    val tokens: Map<String, TokenValue>,
    val prompt: String,
    val responsivePrompt: String,
    val vaguePrompt: String,
) {
    init {
        require(id.isNotBlank()) { "A template needs an id." }
        require(tokens.keys.all { it in sharedTokens }) {
            "Template $id uses tokens that are not shared tokens: ${tokens.keys - sharedTokens.keys}"
        }
        tokens.forEach { (name, value) ->
            require(sharedTokens.getValue(name).accepts(value)) {
                "Template $id has a bad value for token $name: $value"
            }
        }
        val placeholders = placeholder.findAll(prompt).map { it.groupValues[1] }.toSet()
        require(placeholders.all { it in tokens }) {
            "The prompt of template $id has placeholders that are not its tokens: ${placeholders - tokens.keys}"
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
    fun accepts(value: TokenValue): Boolean

    data object Color : TokenSpec {
        override fun accepts(value: TokenValue) = value is TokenValue.Color
    }

    data class Number(val min: Int, val max: Int) : TokenSpec {
        override fun accepts(value: TokenValue) = value is TokenValue.Number && value.value in min..max
    }

    data class Option(val options: List<String>) : TokenSpec {
        override fun accepts(value: TokenValue) = value is TokenValue.Option && value.name in options
    }
}
