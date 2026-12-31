package dev.taiphuong.motif.data.taste.repository

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.changedBy
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import okio.IOException

private val stepKey = stringPreferencesKey("onboarding_step")
private val energyKey = floatPreferencesKey("energy")
private val sharpnessKey = floatPreferencesKey("sharpness")
private val densityKey = floatPreferencesKey("density")
private val feelChangeKey = stringPreferencesKey("feel_change")
private val wantsFreshFeedKey = booleanPreferencesKey("wants_fresh_feed")
private val feedDayKey = stringPreferencesKey("feed_day")

internal val damagedTasteFileHandler =
    ReplaceFileCorruptionHandler { preferencesOf(stepKey to OnboardingStep.DONE.name) }

internal class DataStoreTasteSettingsRepository(private val dataStore: DataStore<Preferences>) :
    TasteSettingsRepository {
    override fun observeStep(): Flow<OnboardingStep> = observe(ifUnreadable = OnboardingStep.DONE) { it.step() }

    override suspend fun setStep(step: OnboardingStep): TasteWriteResult = write { it[stepKey] = step.name }

    override suspend fun feel(): Feel = observeFeel().first()

    override fun observeFeel(): Flow<Feel> = observe(ifUnreadable = Feel()) { it.feel() }

    override suspend fun setFeel(feel: Feel): TasteWriteResult = write {
        it[energyKey] = feel.energy
        it[sharpnessKey] = feel.sharpness
        it[densityKey] = feel.density
        it.remove(feelChangeKey)
    }

    override suspend fun setFeelChange(change: FeelChange?): TasteWriteResult = write {
        if (change == null) it.remove(feelChangeKey) else it[feelChangeKey] = change.name
    }

    override suspend fun wantsFreshFeed(): Boolean = observeWantsFreshFeed().first()

    override fun observeWantsFreshFeed(): Flow<Boolean> =
        observe(ifUnreadable = false) { it[wantsFreshFeedKey] ?: false }

    override suspend fun setWantsFreshFeed(isWanted: Boolean): TasteWriteResult =
        write { it[wantsFreshFeedKey] = isWanted }

    override suspend fun feedDay(): LocalDate? = observe(ifUnreadable = null) { it.feedDay() }.first()

    override suspend fun setFeedDay(day: LocalDate?): TasteWriteResult = write {
        if (day == null) it.remove(feedDayKey) else it[feedDayKey] = day.toString()
    }

    private fun <Value> observe(ifUnreadable: Value, valueOf: (Preferences) -> Value): Flow<Value> =
        dataStore.data.map(valueOf).catch { error -> if (error is IOException) emit(ifUnreadable) else throw error }

    private suspend fun write(change: (MutablePreferences) -> Unit): TasteWriteResult = try {
        dataStore.edit { change(it) }
        TasteWriteResult.Written
    } catch (_: IOException) {
        TasteWriteResult.Failed
    }
}

private fun Preferences.step(): OnboardingStep =
    OnboardingStep.entries.find { it.name == this[stepKey] } ?: OnboardingStep.WELCOME

private fun Preferences.feedDay(): LocalDate? = this[feedDayKey]?.let(LocalDate.Formats.ISO::parseOrNull)

private fun Preferences.feel(): Feel {
    val middle = Feel()
    val sliders = Feel(
        energy = this[energyKey] ?: middle.energy,
        sharpness = this[sharpnessKey] ?: middle.sharpness,
        density = this[densityKey] ?: middle.density,
    )
    val change = FeelChange.entries.find { it.name == this[feelChangeKey] } ?: return sliders
    return sliders.changedBy(change)
}
