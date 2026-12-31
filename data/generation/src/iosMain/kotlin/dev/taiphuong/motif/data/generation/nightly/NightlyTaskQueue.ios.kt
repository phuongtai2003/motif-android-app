package dev.taiphuong.motif.data.generation.nightly

import dev.taiphuong.motif.data.generation.ioDispatcher
import kotlin.coroutines.resume
import kotlin.time.Instant
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.BackgroundTasks.BGProcessingTaskRequest
import platform.BackgroundTasks.BGTaskRequest
import platform.BackgroundTasks.BGTaskScheduler
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSince1970

internal const val NIGHTLY_TASK = "dev.taiphuong.motif.nightly-designs"
private const val MILLIS_IN_A_SECOND = 1_000.0

internal interface NightlyTaskQueue {
    suspend fun isWaiting(): Boolean

    suspend fun submit(begin: Instant): Boolean

    suspend fun cancel()
}

internal class SystemNightlyTaskQueue : NightlyTaskQueue {
    private val scheduler get() = BGTaskScheduler.sharedScheduler

    override suspend fun isWaiting(): Boolean = suspendCancellableCoroutine { continuation ->
        scheduler.getPendingTaskRequestsWithCompletionHandler { requests ->
            continuation.resume(requests.orEmpty().any { (it as BGTaskRequest).identifier == NIGHTLY_TASK })
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun submit(begin: Instant): Boolean = withContext(ioDispatcher) {
        scheduler.submitTaskRequest(nightlyTaskRequest(begin), error = null)
    }

    override suspend fun cancel() = scheduler.cancelTaskRequestWithIdentifier(NIGHTLY_TASK)
}

internal fun nightlyTaskRequest(begin: Instant): BGProcessingTaskRequest {
    val request = BGProcessingTaskRequest(NIGHTLY_TASK)
    request.requiresExternalPower = true
    request.requiresNetworkConnectivity = false
    request.earliestBeginDate = NSDate.dateWithTimeIntervalSince1970(begin.toEpochMilliseconds() / MILLIS_IN_A_SECOND)
    return request
}
