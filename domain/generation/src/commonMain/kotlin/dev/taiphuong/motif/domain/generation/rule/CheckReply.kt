package dev.taiphuong.motif.domain.generation.rule

import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.model.GenerationResult

internal fun checkReply(
    parsed: ParseResult,
    templates: List<TemplateManifest>,
    usedRetry: Boolean,
    reply: String,
    stats: ReplyStats?,
): GenerationResult {
    fun invalid(error: String) = GenerationResult.Failure(FailureReason.INVALID_OUTPUT, error, usedRetry, reply, stats)
    return when (parsed) {
        is ParseResult.Failed -> invalid(parsed.error)

        is ParseResult.Parsed -> when (val validation = validateRecipe(parsed.raw, templates)) {
            is ValidationResult.Invalid -> invalid(validation.error)

            is ValidationResult.Valid -> GenerationResult.Success(
                validation.recipe,
                usedRetry,
                validation.repairs,
                reply,
                stats,
            )
        }
    }
}
