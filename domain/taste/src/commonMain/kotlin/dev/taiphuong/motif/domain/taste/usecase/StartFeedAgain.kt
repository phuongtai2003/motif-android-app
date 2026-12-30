package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.NEWEST_DESIGNS_TO_COMPARE
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class StartFeedAgain(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val readTastes: ReadTastes,
) {
    suspend operator fun invoke(
        firstDesigns: List<Recipe> = emptyList(),
        random: Random = Random.Default,
    ): FeedWriteResult = withContext(Dispatchers.Default) {
        val newestFirst = designRepository.newestOfFeed(NEWEST_DESIGNS_TO_COMPARE)
            ?: return@withContext FeedWriteResult.Failed
        val tastes = readTastes() ?: return@withContext FeedWriteResult.Failed
        val wish = PageWish(type = null, tastes, newestFirst)
        writeFreshFeed(planPage(templateRepository.designMaterial(), wish, random, firstDesigns))
    }

    private suspend fun writeFreshFeed(page: List<Recipe>): FeedWriteResult = withContext(NonCancellable) {
        val result = designRepository.startFeedAgain(page)
        if (result is FeedWriteResult.Written) tasteSettingsRepository.setWantsFreshFeed(false)
        result
    }
}
