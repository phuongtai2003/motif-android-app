package dev.taiphuong.motif.feature.detail.impl.prompt

import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.prompt.VaguePrompt

internal enum class PromptView { FULL, VAGUE, COMPOSE, SWIFT_UI }

internal val Recipe.promptViews: List<PromptView>
    get() = if (blocks?.widget == null) PromptView.entries else listOf(PromptView.FULL, PromptView.VAGUE)

internal data class PromptUiState(
    val prompt: CompiledPrompt? = null,
    val includeScreenSizes: Boolean = true,
    val isLoading: Boolean = true,
    val vague: VaguePrompt? = null,
    val otherDesigns: List<Recipe> = emptyList(),
    val view: PromptView = PromptView.FULL,
    val recipe: Recipe? = null,
)

internal sealed interface PromptIntent {
    data class SetIncludeScreenSizes(val include: Boolean) : PromptIntent

    data class SelectView(val view: PromptView) : PromptIntent
}
