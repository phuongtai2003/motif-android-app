package dev.taiphuong.motif.domain.design.model

data class CompiledPrompt(val segments: List<PromptSegment>) {
    val text: String get() = segments.joinToString("") { it.text }
}

sealed interface PromptSegment {
    val text: String

    data class Plain(override val text: String) : PromptSegment

    data class Phrase(override val text: String, val token: String) : PromptSegment
}
