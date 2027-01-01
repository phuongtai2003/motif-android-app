package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.cutTo
import dev.taiphuong.motif.domain.generation.arrange.colorNames
import dev.taiphuong.motif.domain.generation.arrange.wholeLines
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import kotlin.random.Random

private const val MOST_TOKENS_OF_A_REMIX = 100

class RemixDesign(
    private val session: ModelSession,
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
) {
    suspend operator fun invoke(request: RemixRequest, random: Random = Random.Default): RemixResult {
        val recipe = request.recipe
        val manifest = checkNotNull(templateRepository.manifestOf(recipe)) { "Unknown template ${recipe.template}" }
        val namedTokens = manifest.tokens.keys
        if (remixedTokens.none { it in namedTokens && it !in request.lockedTokens }) return RemixResult.EverythingLocked
        val tokens = recipe.resolved(manifest).tokens
        val wish = request.wish.trim().cutTo(LONGEST_WISH)
        return when (val reply = ask(buildRemixPrompt(wish, tokens), random)) {
            is EngineReply.Failed -> RemixResult.Failed(reply.reason)

            is EngineReply.Text -> {
                val values = readRemixReply(reply.wholeLines(MOST_TOKENS_OF_A_REMIX), wish, today = tokens)
                val newTokens = tokens.remixedWith(
                    values,
                    request.lockedTokens,
                    hasCircleBehindText = recipe.blocks == null,
                )
                val hasChanged = namedTokens.any { newTokens[it] != tokens[it] }
                if (hasChanged) store(request, wish, remixOf(recipe, tokens, newTokens)) else RemixResult.NothingChanged
            }
        }
    }

    private suspend fun ask(prompt: String, random: Random): EngineReply = session.reply(
        EngineSettings(),
        prompt,
        seed = random.nextInt(1, Int.MAX_VALUE),
        requestedBy = RequestedBy.USER,
        maxOutputTokens = MOST_TOKENS_OF_A_REMIX,
    )

    private suspend fun remixOf(
        recipe: Recipe,
        oldTokens: Map<String, TokenValue>,
        newTokens: Map<String, TokenValue>,
    ): Recipe {
        val hasNewColors = colorNames.any { newTokens[it] != oldTokens[it] }
        val wrongTags = if (hasNewColors) templateRepository.presets().tones.map { it.name } else emptyList()
        return recipe.copy(tokens = newTokens, tags = recipe.tags - wrongTags.toSet())
    }

    private suspend fun store(request: RemixRequest, wish: String, remix: Recipe): RemixResult {
        val changedByHand = request.recipe.takeIf { request.isChangedByHand }
        return when (val result = designRepository.addRemix(request.design, remix, wish, changedByHand)) {
            is DesignWriteResult.Written -> RemixResult.Remixed(Design(result.id, remix))
            DesignWriteResult.Failed -> RemixResult.NotStored
        }
    }
}
