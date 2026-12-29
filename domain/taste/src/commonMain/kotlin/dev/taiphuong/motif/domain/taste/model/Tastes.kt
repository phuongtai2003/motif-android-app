package dev.taiphuong.motif.domain.taste.model

enum class TagKind { THEME, STYLE, TONE }

data class Tag(val kind: TagKind, val name: String)

data class Tastes(val weights: Map<Tag, Double> = emptyMap(), val feel: Feel = Feel()) {
    init {
        require(weights.values.all { it > 0.0 }) { "Each weight is above 0: $weights" }
    }
}
