package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.changedBy
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

class FakeTasteSettingsRepository(
    step: OnboardingStep = OnboardingStep.WELCOME,
    sliders: Feel = Feel(),
    wantsFreshFeed: Boolean = false,
) : TasteSettingsRepository {
    private val step = MutableStateFlow(step)
    private val sliders = MutableStateFlow(sliders)
    private val feelChange = MutableStateFlow<FeelChange?>(null)
    private val wantsFreshFeed = MutableStateFlow(wantsFreshFeed)
    private var feedDay: LocalDate? = null
    var failsWrites = false

    override fun observeStep(): Flow<OnboardingStep> = step

    override suspend fun setStep(step: OnboardingStep): TasteWriteResult = write { this.step.update { step } }

    override suspend fun feel(): Feel = observeFeel().first()

    override fun observeFeel(): Flow<Feel> = combine(sliders, feelChange) { sliders, change ->
        if (change == null) sliders else sliders.changedBy(change)
    }

    override suspend fun setFeel(feel: Feel): TasteWriteResult = write {
        sliders.update { feel }
        feelChange.update { null }
    }

    override suspend fun setFeelChange(change: FeelChange?): TasteWriteResult = write { feelChange.update { change } }

    override suspend fun wantsFreshFeed(): Boolean = wantsFreshFeed.value

    override fun observeWantsFreshFeed(): Flow<Boolean> = wantsFreshFeed

    override suspend fun setWantsFreshFeed(isWanted: Boolean): TasteWriteResult =
        write { wantsFreshFeed.update { isWanted } }

    override suspend fun feedDay(): LocalDate? = feedDay

    override suspend fun setFeedDay(day: LocalDate?): TasteWriteResult = write { feedDay = day }

    private fun write(change: () -> Unit): TasteWriteResult {
        if (failsWrites) return TasteWriteResult.Failed
        change()
        return TasteWriteResult.Written
    }
}
