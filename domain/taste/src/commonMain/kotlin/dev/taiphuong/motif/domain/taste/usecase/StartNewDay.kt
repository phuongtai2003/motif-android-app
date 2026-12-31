package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.taste.model.today
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class StartNewDay(
    private val designRepository: DesignRepository,
    private val planFeedPage: PlanFeedPage,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val oneAtATime: OneTasteChangeAtATime,
    private val today: () -> LocalDate = ::today,
) {
    suspend operator fun invoke(random: Random = Random.Default): FeedWriteResult = oneAtATime.run {
        withContext(Dispatchers.Default) { startIfNew(today(), random) }
    }

    private suspend fun startIfNew(day: LocalDate, random: Random): FeedWriteResult {
        if (tasteSettingsRepository.feedDay() == day) return FeedWriteResult.Written
        val missingDesigns = missingDesigns(random) ?: return FeedWriteResult.Failed
        val result = designRepository.startNewDay(missingDesigns)
        if (result is FeedWriteResult.Written) tasteSettingsRepository.setFeedDay(day)
        return result
    }

    private suspend fun missingDesigns(random: Random): List<Recipe>? {
        val unseen = designRepository.unseenInFeed() ?: return null
        if (unseen >= DESIGNS_IN_A_PAGE) return emptyList()
        return planFeedPage(type = null, random)?.take(DESIGNS_IN_A_PAGE - unseen)
    }
}
