package dev.taiphuong.motif.data.generation.nightly

import android.database.SQLException
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.Operation
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.await
import dev.taiphuong.motif.data.generation.DailyDropWorker
import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import dev.taiphuong.motif.domain.generation.nightly.firstNight
import dev.taiphuong.motif.domain.generation.nightly.nextNight
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private const val JOB_NAME = "nightly_designs"

internal class WorkManagerNightlySchedule(private val workManager: Lazy<WorkManager>, private val now: () -> Instant) :
    NightlySchedule {
    override val isAvailable = true

    override fun observeIsOn(): Flow<Boolean> = workManager.value.getWorkInfosForUniqueWorkFlow(JOB_NAME)
        .map { jobs -> jobs.any { !it.state.isFinished } }
        .distinctUntilChanged()

    override suspend fun turnOn(): NightlyScheduleResult = change {
        val request = nightRequest(start = firstNight(now())).build()
        enqueueUniquePeriodicWork(JOB_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    override suspend fun turnOff(): NightlyScheduleResult = change { cancelUniqueWork(JOB_NAME) }

    suspend fun waitForNextNight(id: UUID) {
        val request = nightRequest(start = nextNight(now())).setId(id).build()
        withContext(ioDispatcher) { workManager.value.updateWork(request).get() }
    }

    private suspend fun change(write: WorkManager.() -> Operation): NightlyScheduleResult = try {
        workManager.value.write().await()
        NightlyScheduleResult.Changed
    } catch (_: SQLException) {
        NightlyScheduleResult.Failed
    }

    private fun nightRequest(start: Instant): PeriodicWorkRequest.Builder =
        PeriodicWorkRequestBuilder<DailyDropWorker>(repeatInterval = 24, TimeUnit.HOURS)
            .setNextScheduleTimeOverride(start.toEpochMilliseconds())
            .setConstraints(
                Constraints(requiresCharging = true, requiresDeviceIdle = true, requiresStorageNotLow = true),
            )
}
