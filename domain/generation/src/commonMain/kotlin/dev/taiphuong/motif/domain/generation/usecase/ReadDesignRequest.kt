package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.model.ReadRequestResult
import dev.taiphuong.motif.domain.generation.rule.WishChoices
import dev.taiphuong.motif.domain.generation.rule.buildSortingPrompt
import dev.taiphuong.motif.domain.generation.rule.parseWishes

class ReadDesignRequest(
    private val session: ModelSession,
    private val templateRepository: TemplateRepository,
) {
    suspend operator fun invoke(text: String, canArrange: Boolean = false): ReadRequestResult {
        val choices = wishChoices()
        return when (val reply = session.reply(EngineSettings(), buildSortingPrompt(text, choices), seed = null)) {
            is EngineReply.Failed -> ReadRequestResult.Failed(reply.reason)

            is EngineReply.Text -> {
                val wishes = parseWishes(reply.text, choices)
                val typeOfOpenRequest = if (canArrange) ComponentType.SCREEN else null
                ReadRequestResult.Read(wishes.copy(component = wishes.component ?: typeOfOpenRequest))
            }
        }
    }

    private suspend fun wishChoices(): WishChoices {
        val presets = templateRepository.presets()
        return WishChoices(
            themes = templateRepository.themeTexts().themes.map { it.name },
            styles = presets.styles.map { it.name },
            tones = presets.tones.map { it.name },
        )
    }
}
