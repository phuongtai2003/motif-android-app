package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.NEWEST_DESIGNS_TO_COMPARE
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PlanFeedPage(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val readTastes: ReadTastes,
) {
    suspend operator fun invoke(
        type: ComponentType?,
        random: Random,
        firstDesigns: List<Recipe> = emptyList(),
        isForModel: Boolean = false,
    ): List<Recipe>? = withContext(Dispatchers.Default) {
        val newestFirst = designRepository.newestOfFeed(NEWEST_DESIGNS_TO_COMPARE) ?: return@withContext null
        val tastes = readTastes() ?: return@withContext null
        val wish = PageWish(type, tastes, newestFirst, isForModel)
        val material = templateRepository.designMaterial().copy(readyMade = templateRepository.readyMade())
        planPage(material, wish, random, firstDesigns)
    }
}
