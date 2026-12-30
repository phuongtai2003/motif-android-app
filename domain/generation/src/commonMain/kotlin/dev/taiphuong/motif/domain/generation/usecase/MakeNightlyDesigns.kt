package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.model.FillStep
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private val NIGHT_TIME_LIMIT = 9.minutes

class MakeNightlyDesigns(
    private val designStorage: DesignStorage,
    private val designRepository: DesignRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val modelRepository: ModelRepository,
    private val startFeedAgain: StartFeedAgain,
    private val fillFeedPage: FillFeedPage,
    private val modelSession: ModelSession,
) {
    suspend operator fun invoke(onReady: suspend (designs: Int) -> Unit) {
        if (!canMakeDesigns() || !hasFeedOfCurrentTastes()) return
        val unseenBefore = designRepository.unseenNightlyDesigns() ?: return
        if (unseenBefore >= DESIGNS_IN_A_PAGE) return
        var isFeedDayForgotten = false
        try {
            withTimeoutOrNull(NIGHT_TIME_LIMIT) {
                fillFeed(count = DESIGNS_IN_A_PAGE - unseenBefore) {
                    if (!isFeedDayForgotten) tasteSettingsRepository.setFeedDay(null)
                    isFeedDayForgotten = true
                }
            }
        } finally {
            withContext(NonCancellable) {
                modelSession.close()
                val unseen = designRepository.unseenNightlyDesigns() ?: unseenBefore
                if (unseen > unseenBefore) {
                    if (!isFeedDayForgotten) tasteSettingsRepository.setFeedDay(null)
                    onReady(unseen)
                }
            }
        }
    }

    private suspend fun canMakeDesigns(): Boolean = designStorage.open() == DesignStorageState.Ready &&
        tasteSettingsRepository.observeStep().first() == OnboardingStep.DONE &&
        modelRepository.pickedFile() != null

    private suspend fun hasFeedOfCurrentTastes(): Boolean =
        !tasteSettingsRepository.wantsFreshFeed() || startFeedAgain() == FeedWriteResult.Written

    private suspend fun fillFeed(count: Int, onStored: suspend () -> Unit) =
        fillFeedPage(type = null, count = count, requestedBy = RequestedBy.NIGHT).collect { step ->
            if (step is FillStep.Stored) onStored()
        }
}
