package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import kotlin.random.Random

private const val MOST_TOKENS_OF_PARTS = 40
private const val MOST_TOKENS_OF_A_SCREEN = 220
private const val MOST_TOKENS_OF_A_COMPONENT = 110
private const val MOST_TRIES = 2

class ArrangeDesign(
    private val session: ModelSession,
    private val templateRepository: TemplateRepository,
) {
    suspend operator fun invoke(request: ArrangeRequest, readyMade: List<ReadyMade>, random: Random): ArrangeResult {
        if (request.type != ComponentType.SCREEN) return arrange(request, parts = emptyList(), readyMade, random)
        val partsPrompt = buildPartsPrompt(request.text)
        return when (val reply = ask(request, partsPrompt, seed = null, MOST_TOKENS_OF_PARTS)) {
            is EngineReply.Failed -> ArrangeResult.Failed(reply.reason)
            is EngineReply.Text -> arrange(request, readParts(reply.text), readyMade, random)
        }
    }

    private suspend fun arrange(
        request: ArrangeRequest,
        parts: List<BlockKind>,
        readyMade: List<ReadyMade>,
        random: Random,
    ): ArrangeResult {
        val palettes = templateRepository.presets().tones.flatMap { it.palettes }
        val examples = pickExamples(request, offeredKinds(request.type, parts), readyMade, palettes, random)
        val prompt = if (request.widget == null) {
            buildArrangePrompt(request, parts, examples)
        } else {
            buildWidgetPrompt(request, request.widget, examples)
        }
        val maxOutputTokens = if (request.type == ComponentType.SCREEN || request.widget == WidgetKind.QUOTE) {
            MOST_TOKENS_OF_A_SCREEN
        } else {
            MOST_TOKENS_OF_A_COMPONENT
        }
        repeat(MOST_TRIES) {
            when (val reply = ask(request, prompt, random.nextInt(1, Int.MAX_VALUE), maxOutputTokens)) {
                is EngineReply.Failed -> return ArrangeResult.Failed(reply.reason)

                is EngineReply.Text ->
                    readArrangedReply(reply.wholeLines(maxOutputTokens), request)?.let { return it }
            }
        }
        return ArrangeResult.Failed(FailureReason.INVALID_OUTPUT)
    }

    private suspend fun ask(request: ArrangeRequest, prompt: String, seed: Int?, maxOutputTokens: Int): EngineReply =
        session.reply(
            EngineSettings(),
            prompt,
            seed,
            requestedBy = request.requestedBy,
            maxOutputTokens = maxOutputTokens,
        )
}
