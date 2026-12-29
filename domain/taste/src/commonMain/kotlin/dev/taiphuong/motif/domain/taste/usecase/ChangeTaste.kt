package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TasteChange
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime

class ChangeTaste(
    private val tasteRepository: TasteRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val oneAtATime: OneTasteChangeAtATime,
) {
    suspend operator fun invoke(change: TasteChange): TasteWriteResult = oneAtATime.run { make(change) }

    private suspend fun make(change: TasteChange): TasteWriteResult = when (change) {
        is TasteChange.Toggle -> toggle(change.tag)
        is TasteChange.Slide -> slide(change.feel)
        is TasteChange.StartOver -> replaceTaste(change.feel) { tasteRepository.replacePicks(change.picks) }
        TasteChange.Reset -> replaceTaste(Feel()) { tasteRepository.forgetEverything() }
    }

    private suspend fun toggle(tag: Tag): TasteWriteResult {
        val picks = tasteRepository.picks() ?: return TasteWriteResult.Failed
        val isPicked = tag in picks.tags
        val isAllowed = if (isPicked) picks.namesOf(tag.kind).size > 1 else picks.canAdd(tag.kind)
        if (!isAllowed) return TasteWriteResult.Written
        return withWishForFreshFeed { tasteRepository.setPicked(tag, !isPicked) }
    }

    private suspend fun slide(feel: Feel): TasteWriteResult {
        if (feel == tasteSettingsRepository.feel()) return TasteWriteResult.Written
        return withWishForFreshFeed { tasteSettingsRepository.setFeel(feel) }
    }

    private suspend fun replaceTaste(feel: Feel, writeTags: suspend () -> TasteWriteResult): TasteWriteResult =
        withWishForFreshFeed {
            val feelBefore = tasteSettingsRepository.feel()
            val result = tasteSettingsRepository.setFeel(feel).ifWritten(writeTags)
            if (result is TasteWriteResult.Failed) tasteSettingsRepository.setFeel(feelBefore)
            result
        }

    private suspend fun withWishForFreshFeed(change: suspend () -> TasteWriteResult): TasteWriteResult {
        val wasWanted = tasteSettingsRepository.wantsFreshFeed()
        return tasteSettingsRepository.setWantsFreshFeed(true).ifWritten {
            val result = change()
            if (result is TasteWriteResult.Failed) tasteSettingsRepository.setWantsFreshFeed(wasWanted)
            result
        }
    }

    private suspend fun TasteWriteResult.ifWritten(next: suspend () -> TasteWriteResult): TasteWriteResult =
        when (this) {
            TasteWriteResult.Written -> next()
            TasteWriteResult.Failed -> this
        }
}
