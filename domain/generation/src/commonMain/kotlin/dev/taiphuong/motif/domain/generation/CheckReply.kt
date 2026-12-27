package dev.taiphuong.motif.domain.generation

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.ValidationResult
import dev.taiphuong.motif.domain.design.validateRecipe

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
