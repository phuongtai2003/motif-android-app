package dev.taiphuong.motif.domain.practice.usecase

import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.arrange.wholeLines
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.canArrange
import dev.taiphuong.motif.domain.practice.model.CheckedGuess
import dev.taiphuong.motif.domain.practice.model.GuessResult
import dev.taiphuong.motif.domain.practice.model.PastGuess
import dev.taiphuong.motif.domain.practice.model.ReadGuess
import dev.taiphuong.motif.domain.practice.reading.buildGuessPrompt
import dev.taiphuong.motif.domain.practice.reading.readGuessReply
import dev.taiphuong.motif.domain.practice.repository.GuessRepository
import dev.taiphuong.motif.domain.practice.repository.GuessWriteResult
import dev.taiphuong.motif.domain.practice.rule.pastGuessOf
import dev.taiphuong.motif.domain.practice.rule.pastGuessesOf
import dev.taiphuong.motif.domain.practice.rule.scoredDesignOf
import dev.taiphuong.motif.domain.practice.words.readPhrases
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val GUESSES_OF_THE_AVERAGE = 10
private const val MOST_TOKENS_OF_A_REPLY = 250

class CheckGuess(
    private val session: ModelSession,
    private val modelRepository: ModelRepository,
    private val templateRepository: TemplateRepository,
    private val guessRepository: GuessRepository,
) {
    suspend operator fun invoke(guess: String, design: Design): CheckedGuess = withContext(Dispatchers.Default) {
        val recipe = design.recipe
        val manifest = checkNotNull(templateRepository.manifestOf(recipe)) { "Unknown template ${recipe.template}" }
        val scored = scoredDesignOf(recipe, manifest, templateRepository.tokenWording())
        val named = scored.detailsNamedIn(readPhrases(guess)) + scored.detailsNamedIn(readWithModel(guess))
        val (found, missed) = scored.details.partition { it in named }
        val result = GuessResult(found, missed)
        store(result, pastGuessOf(design.id, result))
    }

    private suspend fun readWithModel(guess: String): ReadGuess {
        if (!modelRepository.canArrange()) return ReadGuess()
        val reply = session.reply(
            EngineSettings(),
            buildGuessPrompt(guess),
            seed = null,
            maxOutputTokens = MOST_TOKENS_OF_A_REPLY,
        )
        return when (reply) {
            is EngineReply.Failed -> ReadGuess()
            is EngineReply.Text -> readGuessReply(reply.wholeLines(MOST_TOKENS_OF_A_REPLY), guess)
        }
    }

    private suspend fun store(result: GuessResult, guess: PastGuess): CheckedGuess =
        when (guessRepository.add(guess)) {
            GuessWriteResult.Failed -> CheckedGuess(result, past = null, isStored = false)

            GuessWriteResult.Written -> {
                val past = guessRepository.last(GUESSES_OF_THE_AVERAGE)?.let(::pastGuessesOf)
                CheckedGuess(result, past, isStored = true)
            }
        }
}
