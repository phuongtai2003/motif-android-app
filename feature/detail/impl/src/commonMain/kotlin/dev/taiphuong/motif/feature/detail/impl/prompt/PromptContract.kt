package dev.taiphuong.motif.feature.detail.impl.prompt

import dev.taiphuong.motif.domain.design.model.CompiledPrompt

internal data class PromptUiState(
    val prompt: CompiledPrompt? = null,
    val includeScreenSizes: Boolean = true,
    val isLoading: Boolean = true,
)

internal sealed interface PromptIntent {
    data class SetIncludeScreenSizes(val include: Boolean) : PromptIntent
}
