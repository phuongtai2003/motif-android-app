package dev.taiphuong.motif.domain.taste.repository

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface TasteSettingsRepository {
    fun observeStep(): Flow<OnboardingStep>

    suspend fun setStep(step: OnboardingStep): TasteWriteResult

    suspend fun feel(): Feel

    fun observeFeel(): Flow<Feel>

    suspend fun setFeel(feel: Feel): TasteWriteResult

    suspend fun setFeelChange(change: FeelChange?): TasteWriteResult

    suspend fun wantsFreshFeed(): Boolean

    fun observeWantsFreshFeed(): Flow<Boolean>

    suspend fun setWantsFreshFeed(isWanted: Boolean): TasteWriteResult

    suspend fun feedDay(): LocalDate?

    suspend fun setFeedDay(day: LocalDate?): TasteWriteResult
}
