package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.taiphuong.motif.data.generation.nightly.NightlyNotification
import dev.taiphuong.motif.data.generation.nightly.WorkManagerNightlySchedule
import dev.taiphuong.motif.domain.generation.usecase.MakeNightlyDesigns

private const val MOST_TRIES_IN_A_NIGHT = 5

internal class DailyDropWorker(
    context: Context,
    parameters: WorkerParameters,
    private val makeNightlyDesigns: MakeNightlyDesigns,
    private val schedule: WorkManagerNightlySchedule,
    private val notification: NightlyNotification,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        if (runAttemptCount < MOST_TRIES_IN_A_NIGHT) makeNightlyDesigns(notification::show)
        schedule.waitForNextNight(id)
        return Result.success()
    }
}
