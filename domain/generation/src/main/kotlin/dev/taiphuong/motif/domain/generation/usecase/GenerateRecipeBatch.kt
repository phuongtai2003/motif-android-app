package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.generation.EngineReply
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.GenerationRequest
import dev.taiphuong.motif.domain.generation.GenerationResult
import dev.taiphuong.motif.domain.generation.ModelSession
import dev.taiphuong.motif.domain.generation.ParseResult
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.buildShortBatchPrompt
import dev.taiphuong.motif.domain.generation.checkReply
import dev.taiphuong.motif.domain.generation.parseShortRecipes
import javax.inject.Inject

class GenerateRecipeBatch @Inject constructor(
    private val session: ModelSession,
) {
    suspend operator fun invoke(
        requests: List<GenerationRequest>,
        template: TemplateManifest,
        seed: Int,
        settings: EngineSettings = EngineSettings(ReplyFormat.SHORT_BATCH),
    ): List<GenerationResult> = when (
        val reply = session.reply(settings, buildShortBatchPrompt(requests, template), seed)
    ) {
        is EngineReply.Failed -> requests.map {
            GenerationResult.Failure(reply.reason, reply.detail, usedRetry = false, lastReply = "", lastStats = null)
        }

        is EngineReply.Text -> {
            val parsed = parseShortRecipes(reply.text, template)
            requests.indices.map { index ->
                checkReply(
                    parsed = parsed.getOrElse(index) {
                        ParseResult.Failed("The reply has no recipe for request ${index + 1}.")
                    },
                    templates = listOf(template),
                    usedRetry = false,
                    reply = if (index == 0) reply.text else "",
                    stats = reply.stats.takeIf { index == 0 },
                )
            }
        }
    }
}
