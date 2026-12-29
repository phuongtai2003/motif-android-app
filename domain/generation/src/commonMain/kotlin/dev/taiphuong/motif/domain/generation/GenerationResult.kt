package dev.taiphuong.motif.domain.generation

import dev.taiphuong.motif.domain.design.model.Recipe

sealed interface GenerationResult {
    val usedRetry: Boolean
    val lastReply: String
    val lastStats: ReplyStats?

    data class Success(
        val recipe: Recipe,
        override val usedRetry: Boolean,
        val repairs: List<String>,
        override val lastReply: String,
        override val lastStats: ReplyStats?,
    ) : GenerationResult

    data class Failure(
        val reason: FailureReason,
        val detail: String,
        override val usedRetry: Boolean,
        override val lastReply: String,
        override val lastStats: ReplyStats?,
    ) : GenerationResult
}
