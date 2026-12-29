package dev.taiphuong.motif.domain.design.model

internal val colorTokens = sharedTokens.filterValues { it == TokenSpec.Color }.keys

data class Presets(val styles: List<StylePreset>, val tones: List<TonePreset>) {
    init {
        require(styles.isNotEmpty()) { "Presets need at least one style." }
        require(tones.isNotEmpty()) { "Presets need at least one tone." }
    }
}

data class StylePreset(val name: String, val ranges: Map<String, TokenSpec>) {
    init {
        require(name.isNotBlank()) { "A style needs a name." }
        ranges.forEach { (token, range) ->
            require(range.fitsInto(sharedTokens[token])) { "Style $name has a bad range for token $token: $range" }
        }
    }
}

data class TonePreset(val name: String, val palettes: List<Palette>) {
    init {
        require(name.isNotBlank()) { "A tone needs a name." }
        require(palettes.isNotEmpty()) { "Tone $name needs at least one palette." }
    }
}

data class Palette(val colors: Map<String, TokenValue.Color>) {
    init {
        require(colors.keys == colorTokens) { "A palette needs exactly the colors $colorTokens, not ${colors.keys}." }
    }
}

private fun TokenSpec.fitsInto(shared: TokenSpec?): Boolean = when (this) {
    TokenSpec.Color -> false
    is TokenSpec.Number -> shared is TokenSpec.Number && min <= max && min >= shared.min && max <= shared.max
    is TokenSpec.Option -> shared is TokenSpec.Option && options.isNotEmpty() && shared.options.containsAll(options)
}
