package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.taste.model.today
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class StartFeedAgain(
    private val designRepository: DesignRepository,
    private val planFeedPage: PlanFeedPage,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val oneAtATime: OneTasteChangeAtATime,
    private val today: () -> LocalDate = ::today,
) {
    suspend operator fun invoke(
        firstDesigns: List<Recipe> = emptyList(),
        random: Random = Random.Default,
    ): FeedWriteResult = oneAtATime.run {
        withContext(Dispatchers.Default) { startAgain(firstDesigns, random) }
    }

    private suspend fun startAgain(firstDesigns: List<Recipe>, random: Random): FeedWriteResult {
        val page = planFeedPage(type = null, random, firstDesigns) ?: return FeedWriteResult.Failed
        return writeFreshFeed(page)
    }

    private suspend fun writeFreshFeed(page: List<Recipe>): FeedWriteResult {
        val wasWanted = tasteSettingsRepository.wantsFreshFeed()
        if (tasteSettingsRepository.setWantsFreshFeed(false) is TasteWriteResult.Failed) return FeedWriteResult.Failed
        val result = designRepository.startFeedAgain(page)
        when (result) {
            FeedWriteResult.Written -> tasteSettingsRepository.setFeedDay(today())
            FeedWriteResult.Failed -> tasteSettingsRepository.setWantsFreshFeed(wasWanted)
        }
        return result
    }
}
