package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.NEWEST_DESIGNS_TO_COMPARE
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AddQuickMix(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val readTastes: ReadTastes,
) {
    suspend operator fun invoke(type: ComponentType?, random: Random = Random.Default): FeedWriteResult =
        withContext(Dispatchers.Default) {
            val newestFirst = designRepository.newestOfFeed(NEWEST_DESIGNS_TO_COMPARE)
                ?: return@withContext FeedWriteResult.Failed
            val tastes = readTastes() ?: return@withContext FeedWriteResult.Failed
            val wish = PageWish(type, tastes, newestFirst)
            designRepository.addToFeed(planPage(templateRepository.designMaterial(), wish, random))
        }
}
