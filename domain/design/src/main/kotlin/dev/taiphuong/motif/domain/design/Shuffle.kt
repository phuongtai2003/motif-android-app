package dev.taiphuong.motif.domain.design

data class ShuffleLocks(val tokens: Set<String> = emptySet(), val isTemplateLocked: Boolean = true)

sealed interface ShuffleResult {
    data class Shuffled(val recipe: Recipe, val manifest: TemplateManifest) : ShuffleResult

    data object EverythingLocked : ShuffleResult
}
