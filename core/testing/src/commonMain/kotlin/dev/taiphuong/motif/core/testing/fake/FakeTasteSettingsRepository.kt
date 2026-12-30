package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.changedBy
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeTasteSettingsRepository(
    step: OnboardingStep = OnboardingStep.WELCOME,
    private var sliders: Feel = Feel(),
    private var wantsFreshFeed: Boolean = false,
) : TasteSettingsRepository {
    private val step = MutableStateFlow(step)
    private var feelChange: FeelChange? = null
    var failsWrites = false

    override fun observeStep(): Flow<OnboardingStep> = step

    override suspend fun setStep(step: OnboardingStep): TasteWriteResult = write { this.step.update { step } }

    override suspend fun feel(): Feel = feelChange?.let(sliders::changedBy) ?: sliders

    override suspend fun setFeel(feel: Feel): TasteWriteResult = write {
        sliders = feel
        feelChange = null
    }

    override suspend fun setFeelChange(change: FeelChange?): TasteWriteResult = write { feelChange = change }

    override suspend fun wantsFreshFeed(): Boolean = wantsFreshFeed

    override suspend fun setWantsFreshFeed(isWanted: Boolean): TasteWriteResult = write { wantsFreshFeed = isWanted }

    private fun write(change: () -> Unit): TasteWriteResult {
        if (failsWrites) return TasteWriteResult.Failed
        change()
        return TasteWriteResult.Written
    }
}
