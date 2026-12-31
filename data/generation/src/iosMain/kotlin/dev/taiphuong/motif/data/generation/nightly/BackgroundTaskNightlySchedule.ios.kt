package dev.taiphuong.motif.data.generation.nightly

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import dev.taiphuong.motif.domain.generation.nightly.firstNight
import dev.taiphuong.motif.domain.generation.nightly.nextNight
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okio.IOException

private val isOnKey = booleanPreferencesKey("nightly_designs")

internal class BackgroundTaskNightlySchedule(
    private val dataStore: DataStore<Preferences>,
    private val queue: NightlyTaskQueue,
    private val askForNotifications: suspend () -> Unit,
    private val now: () -> Instant,
) : NightlySchedule {
    private val lock = Mutex()

    override fun observeIsOn(): Flow<Boolean> = dataStore.data
        .map { it[isOnKey] ?: false }
        .catch { error -> if (error is IOException) emit(false) else throw error }
        .distinctUntilChanged()

    override suspend fun turnOn(): NightlyScheduleResult {
        askForNotifications()
        return lock.withLock { submitAndSave() }
    }

    override suspend fun turnOff(): NightlyScheduleResult = lock.withLock {
        if (saveIsOn(false)) {
            queue.cancel()
            NightlyScheduleResult.Changed
        } else {
            NightlyScheduleResult.Failed
        }
    }

    suspend fun waitForNextNight() = whenOn { queue.submit(nextNight(now())) }

    suspend fun goOnTonight() = whenOn { queue.submit(now()) }

    suspend fun waitAgainIfLost() = whenOn { if (!queue.isWaiting()) queue.submit(firstNight(now())) }

    private suspend fun whenOn(change: suspend () -> Unit) = lock.withLock {
        if (observeIsOn().first()) change()
    }

    private suspend fun submitAndSave(): NightlyScheduleResult {
        if (!queue.submit(firstNight(now()))) return NightlyScheduleResult.NotAllowed
        if (saveIsOn(true)) return NightlyScheduleResult.Changed
        queue.cancel()
        return NightlyScheduleResult.Failed
    }

    private suspend fun saveIsOn(isOn: Boolean): Boolean = try {
        dataStore.edit { it[isOnKey] = isOn }
        true
    } catch (_: IOException) {
        false
    }
}
