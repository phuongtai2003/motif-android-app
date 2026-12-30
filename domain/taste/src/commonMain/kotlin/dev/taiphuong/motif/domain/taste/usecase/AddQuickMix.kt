package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AddQuickMix(
    private val designRepository: DesignRepository,
    private val planFeedPage: PlanFeedPage,
) {
    suspend operator fun invoke(type: ComponentType?, random: Random = Random.Default): FeedWriteResult =
        withContext(Dispatchers.Default) {
            val page = planFeedPage(type, random) ?: return@withContext FeedWriteResult.Failed
            designRepository.addToFeed(page, DesignSource.SHUFFLE)
        }
}
