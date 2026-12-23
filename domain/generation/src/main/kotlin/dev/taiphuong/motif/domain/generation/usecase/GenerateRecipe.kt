package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.generation.EngineReply
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.GenerationRequest
import dev.taiphuong.motif.domain.generation.GenerationResult
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ParseResult
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.buildRecipePrompt
import dev.taiphuong.motif.domain.generation.buildRecipeSchema
import dev.taiphuong.motif.domain.generation.buildRetryPrompt
import dev.taiphuong.motif.domain.generation.buildShortPrompt
import dev.taiphuong.motif.domain.generation.checkReply
import dev.taiphuong.motif.domain.generation.parseRecipe
import dev.taiphuong.motif.domain.generation.parseShortRecipe
import javax.inject.Inject

class GenerateRecipe @Inject constructor(
    private val engine: ModelEngine,
) {
    suspend operator fun invoke(
        request: GenerationRequest,
        templates: List<TemplateManifest>,
        seed: Int,
        format: ReplyFormat = ReplyFormat.SHORT,
    ): GenerationResult {
        val short = format == ReplyFormat.SHORT || format == ReplyFormat.SHORT_BATCH
        val prompt = if (short) buildShortPrompt(request, templates.single()) else buildRecipePrompt(request, templates)
        val schema = if (format == ReplyFormat.JSON_SCHEMA) buildRecipeSchema(templates) else null
        val parse = { reply: String -> if (short) parseShortRecipe(reply, templates.single()) else parseRecipe(reply) }

        val first = attempt(prompt, seed, schema, templates, parse, usedRetry = false)
        if (first !is GenerationResult.Failure || first.reason != FailureReason.INVALID_OUTPUT) return first
        return attempt(buildRetryPrompt(prompt, first.detail), seed, schema, templates, parse, usedRetry = true)
    }

    private suspend fun attempt(
        prompt: String,
        seed: Int,
        schema: String?,
        templates: List<TemplateManifest>,
        parse: (String) -> ParseResult,
        usedRetry: Boolean,
    ): GenerationResult = when (val reply = engine.reply(prompt, seed, schema)) {
        is EngineReply.Failed -> GenerationResult.Failure(
            reply.reason,
            reply.detail,
            usedRetry,
            lastReply = "",
            lastStats = null,
        )

        is EngineReply.Text -> checkReply(parse(reply.text), templates, usedRetry, reply.text, reply.stats)
    }
}
