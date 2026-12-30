package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.rule.ParseResult
import dev.taiphuong.motif.domain.generation.rule.buildRecipePrompt
import dev.taiphuong.motif.domain.generation.rule.buildRecipeSchema
import dev.taiphuong.motif.domain.generation.rule.buildRetryPrompt
import dev.taiphuong.motif.domain.generation.rule.buildShortPrompt
import dev.taiphuong.motif.domain.generation.rule.checkReply
import dev.taiphuong.motif.domain.generation.rule.parseRecipe
import dev.taiphuong.motif.domain.generation.rule.parseShortRecipe

class GenerateRecipe(
    private val session: ModelSession,
) {
    suspend operator fun invoke(
        request: GenerationRequest,
        templates: List<TemplateManifest>,
        seed: Int,
        settings: EngineSettings = EngineSettings(),
        problemOf: (Recipe) -> String? = { null },
    ): GenerationResult {
        val format = settings.replyFormat
        val short = format == ReplyFormat.SHORT || format == ReplyFormat.SHORT_BATCH
        val prompt = if (short) buildShortPrompt(request, templates.single()) else buildRecipePrompt(request, templates)
        val schema = if (format == ReplyFormat.JSON_SCHEMA) buildRecipeSchema(templates) else null
        val parse = { reply: String -> if (short) parseShortRecipe(reply, templates.single()) else parseRecipe(reply) }

        val first = session.reply(settings, prompt, seed, schema, request.requestedBy)
            .toResult(templates, parse, usedRetry = false)
            .refusedFor(problemOf)
        if (first !is GenerationResult.Failure || first.reason != FailureReason.INVALID_OUTPUT) return first
        val retryPrompt = buildRetryPrompt(prompt, first.detail)
        return session.reply(settings, retryPrompt, seed, schema, request.requestedBy)
            .toResult(templates, parse, usedRetry = true)
            .refusedFor(problemOf)
    }

    private fun GenerationResult.refusedFor(problemOf: (Recipe) -> String?): GenerationResult {
        if (this !is GenerationResult.Success) return this
        val problem = problemOf(recipe) ?: return this
        return GenerationResult.Failure(FailureReason.INVALID_OUTPUT, problem, usedRetry, lastReply, lastStats)
    }

    private fun EngineReply.toResult(
        templates: List<TemplateManifest>,
        parse: (String) -> ParseResult,
        usedRetry: Boolean,
    ): GenerationResult = when (this) {
        is EngineReply.Failed -> GenerationResult.Failure(
            reason,
            detail,
            usedRetry,
            lastReply = "",
            lastStats = null,
        )

        is EngineReply.Text -> checkReply(parse(text), templates, usedRetry, text, stats)
    }
}
