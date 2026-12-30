package dev.taiphuong.motif.data.generation.nightly

import dev.taiphuong.motif.domain.generation.nightly.NightlyJob
import dev.taiphuong.motif.domain.generation.usecase.MakeNightlyDesigns
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import platform.BackgroundTasks.BGTask
import platform.BackgroundTasks.BGTaskScheduler

private const val LEAST_FREE_BYTES = 500_000_000L

internal class BackgroundTaskNightlyJob(
    private val schedule: BackgroundTaskNightlySchedule,
    private val makeNightlyDesigns: Lazy<MakeNightlyDesigns>,
    private val freeBytes: () -> Long,
    private val showNotification: suspend (designs: Int) -> Unit,
    private val scope: CoroutineScope,
) : NightlyJob {
    private val endWithoutCrash = CoroutineExceptionHandler { _, _ -> }

    override fun register() {
        BGTaskScheduler.sharedScheduler.registerForTaskWithIdentifier(NIGHTLY_TASK, usingQueue = null) { task ->
            if (task != null) startFor(task)
        }
        scope.launch { schedule.waitAgainIfLost() }
    }

    fun start(onEnd: (isDone: Boolean) -> Unit): Job {
        val night = scope.launch(endWithoutCrash) { passNight() }
        night.invokeOnCompletion { cause -> onEnd(cause == null) }
        return night
    }

    fun endEarly(night: Job) {
        scope.launch {
            schedule.goOnTonight()
            night.cancel()
        }
    }

    private fun startFor(task: BGTask) {
        val night = start(onEnd = task::setTaskCompletedWithSuccess)
        task.expirationHandler = { endEarly(night) }
    }

    private suspend fun passNight() {
        if (!schedule.observeIsOn().first()) return
        schedule.waitForNextNight()
        if (freeBytes() >= LEAST_FREE_BYTES) makeNightlyDesigns.value(showNotification)
    }
}
