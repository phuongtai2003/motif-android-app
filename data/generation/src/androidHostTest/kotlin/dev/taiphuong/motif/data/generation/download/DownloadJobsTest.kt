package dev.taiphuong.motif.data.generation.download

import android.content.Context
import androidx.work.Configuration
import androidx.work.Data
import androidx.work.ListenableWorker.Result
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import dev.taiphuong.motif.domain.generation.model.ModelId
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val CURRENT_TIME_MILLIS = 1_800_000_000_000
private val MODEL_ID = ModelId("Small model")

@RunWith(RobolectricTestRunner::class)
class DownloadJobsTest {
    private val context = RuntimeEnvironment.getApplication()
    private val workManager by lazy { WorkManager.getInstance(context) }
    private val jobs by lazy { WorkManagerDownloadJobs(lazyOf(workManager)) }

    @Before
    fun startWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    @Test
    fun `a second start keeps the one job of the model`() = runTest {
        jobs.start(MODEL_ID)
        val firstJob = savedJobs().single()

        jobs.start(MODEL_ID)

        assertEquals(firstJob.id, savedJobs().single().id)
    }

    @Test
    fun `a started job waits for an unmetered network`() = runTest {
        jobs.start(MODEL_ID)

        assertEquals(NetworkType.UNMETERED, savedJobs().single().constraints.requiredNetworkType)
        assertEquals(DownloadJobState.Waiting, jobs.state(MODEL_ID).first())
    }

    @Test
    fun `a job that waits runs when the unmetered network is there`() = runTest {
        startWorkManagerWithWorkerThatEndsWith(Result.success())
        jobs.start(MODEL_ID)
        assertEquals(DownloadJobState.Waiting, jobs.state(MODEL_ID).first())

        runWaitingJob()

        jobs.state(MODEL_ID).first { it == DownloadJobState.Idle }
        assertEquals(WorkInfo.State.SUCCEEDED, savedJobs().single().state)
    }

    @Test
    fun `a job that tries again waits 10 seconds longer after each run`() = runTest {
        startWorkManagerWithWorkerThatEndsWith(Result.retry())
        jobs.start(MODEL_ID)

        val waits = List(3) {
            runWaitingJob()
            waitBeforeNextRun()
        }

        assertEquals(listOf(10.seconds, 20.seconds, 30.seconds), waits)
    }

    @Test
    fun `a job that waits is idle after a stop`() = runTest {
        jobs.start(MODEL_ID)

        jobs.stop(MODEL_ID)

        assertEquals(DownloadJobState.Idle, jobs.state(MODEL_ID).first())
    }

    @Test
    fun `an enqueued job waits`() {
        assertEquals(DownloadJobState.Waiting, stateOf(WorkInfo.State.ENQUEUED))
    }

    @Test
    fun `a running job transfers the saved bytes of its progress`() {
        val progress = DownloadProgress.Transferring(savedBytes = 1_900_000_000).toData()

        assertEquals(DownloadJobState.Transferring(1_900_000_000), stateOf(WorkInfo.State.RUNNING, progress))
    }

    @Test
    fun `a running job that checks the file is checking`() {
        val progress = DownloadProgress.Checking.toData()

        assertEquals(DownloadJobState.Checking, stateOf(WorkInfo.State.RUNNING, progress))
    }

    @Test
    fun `a job that ended is idle`() {
        val endedStates = listOf(WorkInfo.State.FAILED, WorkInfo.State.SUCCEEDED, WorkInfo.State.CANCELLED)

        endedStates.forEach { assertEquals(DownloadJobState.Idle, stateOf(it), "$it") }
    }

    private fun startWorkManagerWithWorkerThatEndsWith(result: Result) {
        val configuration = Configuration.Builder()
            .setExecutor(SynchronousExecutor())
            .setTaskExecutor(SynchronousExecutor())
            .setWorkerFactory(EndingWorkerFactory(result))
            .setClock { CURRENT_TIME_MILLIS }
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, configuration)
    }

    private suspend fun runWaitingJob() {
        val testDriver = checkNotNull(WorkManagerTestInitHelper.getTestDriver(context))
        testDriver.setAllConstraintsMet(savedJobs().single().id)
    }

    private suspend fun waitBeforeNextRun(): Duration =
        (savedJobs().single().nextScheduleTimeMillis - CURRENT_TIME_MILLIS).milliseconds

    private suspend fun savedJobs(): List<WorkInfo> =
        workManager.getWorkInfosForUniqueWorkFlow(MODEL_ID.value).first()

    private fun stateOf(state: WorkInfo.State, progress: Data = Data.EMPTY): DownloadJobState =
        WorkInfo(UUID.randomUUID(), state, emptySet(), progress = progress).toDownloadJobState()
}

private class EndingWorkerFactory(private val result: Result) : WorkerFactory() {
    override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters) =
        EndingWorker(appContext, workerParameters, result)
}

private class EndingWorker(context: Context, parameters: WorkerParameters, private val result: Result) :
    Worker(context, parameters) {
    override fun doWork(): Result = result
}
