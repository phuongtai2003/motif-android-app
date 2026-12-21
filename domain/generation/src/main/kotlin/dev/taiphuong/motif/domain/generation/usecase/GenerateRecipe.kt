package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.ValidationResult
import dev.taiphuong.motif.domain.design.validateRecipe
import dev.taiphuong.motif.domain.generation.EngineReply
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.GenerationRequest
import dev.taiphuong.motif.domain.generation.GenerationResult
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ParseResult
import dev.taiphuong.motif.domain.generation.buildRecipePrompt
import dev.taiphuong.motif.domain.generation.buildRecipeSchema
import dev.taiphuong.motif.domain.generation.buildRetryPrompt
import dev.taiphuong.motif.domain.generation.parseRecipe
import javax.inject.Inject

class GenerateRecipe @Inject constructor(
    private val engine: ModelEngine,
) {
    suspend operator fun invoke(
        request: GenerationRequest,
        templates: List<TemplateManifest>,
        seed: Int,
        jsonFormat: Boolean = false,
    ): GenerationResult {
        val prompt = buildRecipePrompt(request, templates)
        val schema = if (jsonFormat) buildRecipeSchema(templates) else null

        val first = attempt(prompt, seed, schema, templates, usedRetry = false)
        if (first !is GenerationResult.Failure || first.reason != FailureReason.INVALID_OUTPUT) return first
        return attempt(buildRetryPrompt(prompt, first.detail), seed, schema, templates, usedRetry = true)
    }

    private suspend fun attempt(
        prompt: String,
        seed: Int,
        schema: String?,
        templates: List<TemplateManifest>,
        usedRetry: Boolean,
    ): GenerationResult = when (val reply = engine.reply(prompt, seed, schema)) {
        is EngineReply.Failed -> GenerationResult.Failure(reply.reason, reply.detail, usedRetry, lastReply = "", lastStats = null)
        is EngineReply.Text -> check(reply, templates, usedRetry)
    }

    private fun check(reply: EngineReply.Text, templates: List<TemplateManifest>, usedRetry: Boolean): GenerationResult {
        fun invalid(error: String) = GenerationResult.Failure(
            FailureReason.INVALID_OUTPUT, error, usedRetry, reply.text, reply.stats,
        )
        val raw = when (val parsed = parseRecipe(reply.text)) {
            is ParseResult.Failed -> return invalid(parsed.error)
            is ParseResult.Parsed -> parsed.raw
        }
        return when (val validation = validateRecipe(raw, templates)) {
            is ValidationResult.Invalid -> invalid(validation.error)
            is ValidationResult.Valid -> GenerationResult.Success(
                validation.recipe, usedRetry, validation.repairs, reply.text, reply.stats,
            )
        }
    }
}
