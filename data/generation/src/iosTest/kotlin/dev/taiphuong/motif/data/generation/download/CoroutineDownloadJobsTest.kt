package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.readBytes
import dev.taiphuong.motif.data.generation.repository.ModelCatalog
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.data.generation.storage.openDataStore
import dev.taiphuong.motif.data.generation.writeBytes
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import okio.ByteString.Companion.toByteString
import okio.FileSystem
import okio.Path

private const val MODEL_BYTES = 100_000
private const val HALF_OF_THE_BYTES = MODEL_BYTES / 2

@OptIn(ExperimentalCoroutinesApi::class)
class CoroutineDownloadJobsTest {
    private val modelBytes = Random(seed = 1).nextBytes(MODEL_BYTES)
    private val savedHalf = modelBytes.copyOf(HALF_OF_THE_BYTES)
    private val catalog = ModelCatalog { modelList(sha256 = modelBytes.toByteString().sha256().hex()) }
    private val model = catalog.models.single()
    private val unknownId = ModelId("Unknown model")
    private val folder = newTestFolder()
    private val files = ModelFiles { folder }
    private val failures = DownloadFailures()

    private val withoutNetwork = transfer { _, _ -> TransferResult.NoNetwork }
    private val cutAtOnce = transfer { _, _ -> TransferResult.Interrupted }
    private val refused = transfer { _, _ -> TransferResult.Refused }
    private val standingStill = transfer { _, _ -> awaitCancellation() }
    private val cutAfterHalf = transfer { partialFile, listener ->
        partialFile.writeBytes(savedHalf)
        listener.onProgress(savedHalf.size.toLong())
        TransferResult.Interrupted
    }

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a finished download is ready and no longer the active one`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val app = App(this, modelTransfer(server.address))

            app.jobs.start(model.id)
            app.awaitIdle()

            assertContentEquals(modelBytes, files.readyFile(model)?.readBytes())
            app.assertNothingRunsAndNothingResumes()
        }
    }

    @Test
    fun `a run that is cut waits 10 seconds and the next one goes on from the saved byte`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val transfers = TransfersInTurn(testScheduler, cutAfterHalf, modelTransfer(server.address))
            val app = App(this, transfers)
            val shownStates = app.recordStates()

            app.jobs.start(model.id)
            app.awaitIdle()

            assertEquals(listOf(0.seconds, 10.seconds), transfers.startTimes)
            assertEquals(listOf(transferring(HALF_OF_THE_BYTES), DownloadJobState.Waiting), shownStates.subList(3, 5))
            assertEquals("bytes=$HALF_OF_THE_BYTES-", server.requests.single().headers["Range"])
            assertContentEquals(modelBytes, files.readyFile(model)?.readBytes())
        }
    }

    @Test
    fun `runs without a network follow after 10 seconds and only cut runs make the wait longer`() = runTest {
        val transfers = TransfersInTurn(
            testScheduler,
            withoutNetwork,
            withoutNetwork,
            withoutNetwork,
            cutAtOnce,
            cutAtOnce,
            refused,
        )
        val app = App(this, transfers)

        app.jobs.start(model.id)
        app.awaitIdle()

        assertEquals(listOf(0, 10, 20, 30, 40, 60).map { it.seconds }, transfers.startTimes)
    }

    @Test
    fun `the state stays Waiting after a run without a network until new bytes are saved`() = runTest {
        val app = App(this, TransfersInTurn(testScheduler, withoutNetwork, withoutNetwork, cutAfterHalf, refused))
        val shownStates = app.recordStates()

        app.jobs.start(model.id)
        app.awaitIdle()

        assertEquals(
            listOf(
                DownloadJobState.Idle,
                DownloadJobState.Waiting,
                transferring(0),
                DownloadJobState.Waiting,
                transferring(HALF_OF_THE_BYTES),
                DownloadJobState.Waiting,
                transferring(HALF_OF_THE_BYTES),
                DownloadJobState.Idle,
            ),
            shownStates,
        )
    }

    @Test
    fun `a stop during a transfer ends the job and keeps the saved bytes and the history`() = runTest {
        TestFileServer(modelBytes, ServerAnswer.StandStillAfter(HALF_OF_THE_BYTES)).use { server ->
            val app = App(this, modelTransfer(server.address, timeSource = clockWithASecondBetweenBlocks))
            app.jobs.start(model.id)
            app.awaitHalfOfTheBytes()

            app.jobs.stop(model.id)

            app.assertNothingRunsAndNothingResumes()
            assertContentEquals(savedHalf, files.partialFile(model).readBytes())
            assertEquals(HALF_OF_THE_BYTES.toLong(), app.runHistory.loadedBytes(model.id))
        }
    }

    @Test
    fun `a stop during a wait ends the job`() = runTest {
        val transfers = TransfersInTurn(testScheduler, cutAfterHalf, standingStill)
        val app = App(this, transfers)
        app.jobs.start(model.id)
        advanceTimeBy(5.seconds)
        assertEquals(DownloadJobState.Waiting, app.jobs.state(model.id).first())
        assertEquals(model.id, app.activeDownload.read())

        app.jobs.stop(model.id)
        advanceTimeBy(1.minutes)

        app.assertNothingRunsAndNothingResumes()
        assertEquals(1, transfers.startTimes.size)
        assertContentEquals(savedHalf, files.partialFile(model).readBytes())
    }

    @Test
    fun `a stop right after the start ends the job`() = runTest {
        val app = App(this, standingStill)

        app.jobs.start(model.id)
        app.jobs.stop(model.id)

        app.assertNothingRunsAndNothingResumes()
    }

    @Test
    fun `a stop forgets the download before it ends the run`() = runTest {
        lateinit var app: App
        var activeAtTheEndOfTheRun: ModelId? = model.id
        val transfer = transfer { _, _ ->
            try {
                awaitCancellation()
            } finally {
                withContext(NonCancellable) { activeAtTheEndOfTheRun = app.activeDownload.read() }
            }
        }
        app = App(this, transfer)
        app.jobs.start(model.id)
        runCurrent()

        app.jobs.stop(model.id)

        assertNull(activeAtTheEndOfTheRun)
    }

    @Test
    fun `a stop goes to its end when its caller is gone`() = runTest {
        val app = App(this, standingStill)
        app.jobs.start(model.id)

        launch(start = CoroutineStart.UNDISPATCHED) { app.jobs.stop(model.id) }.cancelAndJoin()

        app.assertNothingRunsAndNothingResumes()
    }

    @Test
    fun `a failed download gives its reason and does not start again`() = runTest {
        TestFileServer(modelBytes, ServerAnswer.Status(403)).use { server ->
            val app = App(this, modelTransfer(server.address))

            app.jobs.start(model.id)
            app.awaitIdle()

            assertEquals(mapOf(model.id to DownloadFailure.NoAccess), failures.byModel.value)
            app.assertNothingRunsAndNothingResumes()
        }
    }

    @Test
    fun `an unexpected error fails the download and leaves the scope of the app alone`() = runTest {
        val app = App(this, transfer { _, _ -> error("not expected") })

        app.jobs.start(model.id)
        app.awaitIdle()

        assertEquals(mapOf(model.id to DownloadFailure.Other), failures.byModel.value)
        app.assertNothingRunsAndNothingResumes()
        assertTrue(app.job.isActive)
    }

    @Test
    fun `a download that the end of the app cut off goes on from the saved byte with its history`() = runTest {
        TestFileServer(modelBytes, ServerAnswer.StandStillAfter(HALF_OF_THE_BYTES)).use { server ->
            val app = App(this, modelTransfer(server.address, timeSource = clockWithASecondBetweenBlocks))
            app.jobs.start(model.id)
            app.awaitHalfOfTheBytes()
            app.end()
        }

        TestFileServer(modelBytes).use { server ->
            val nextApp = App(this, modelTransfer(server.address))
            nextApp.jobs.resumeCutOffDownloads()
            nextApp.awaitIdle()

            assertEquals("bytes=$HALF_OF_THE_BYTES-", server.requests.single().headers["Range"])
            assertContentEquals(modelBytes, files.readyFile(model)?.readBytes())
            assertEquals(MODEL_BYTES.toLong(), nextApp.runHistory.loadedBytes(model.id))
            nextApp.assertNothingRunsAndNothingResumes()
        }
    }

    @Test
    fun `a second start and a stop of another model leave the running job alone`() = runTest {
        val app = App(this, standingStill)
        app.jobs.start(model.id)
        val runningJob = app.job.children.single()

        app.jobs.start(model.id)
        app.jobs.stop(unknownId)

        assertEquals(runningJob, app.job.children.single())
        assertTrue(runningJob.isActive)
        assertEquals(model.id, app.activeDownload.read())
    }

    @Test
    fun `a model that is not in the list starts nothing`() = runTest {
        val app = App(this, standingStill)

        app.jobs.start(unknownId)
        assertNull(app.activeDownload.read())
        app.activeDownload.remember(unknownId)
        app.jobs.resumeCutOffDownloads()

        assertTrue(app.job.children.none())
    }

    private fun transferring(savedBytes: Int) = DownloadJobState.Transferring(savedBytes.toLong())

    private inner class App(private val testScope: TestScope, transfer: ModelTransfer) {
        val job = Job(testScope.backgroundScope.coroutineContext.job)
        private val storeJob = Job(testScope.backgroundScope.coroutineContext.job)
        private val dataStore = testScope.openDataStore(folder / "run_history.preferences_pb", storeJob)
        val activeDownload = ActiveDownloadStore(dataStore)
        val runHistory = RunHistoryStore(dataStore)
        val jobs = CoroutineDownloadJobs(
            catalog,
            DownloadRun(files, DownloadSpace { Long.MAX_VALUE }, transfer, runHistory),
            failures,
            activeDownload,
            CoroutineScope(testScope.backgroundScope.coroutineContext + job),
        )

        fun recordStates(): List<DownloadJobState> {
            val states = mutableListOf<DownloadJobState>()
            testScope.backgroundScope.launch(UnconfinedTestDispatcher(testScope.testScheduler)) {
                jobs.state(model.id).toList(states)
            }
            return states
        }

        suspend fun awaitIdle() = jobs.state(model.id).first { it == DownloadJobState.Idle }

        suspend fun awaitHalfOfTheBytes() = jobs.state(model.id).first { it == transferring(HALF_OF_THE_BYTES) }

        suspend fun assertNothingRunsAndNothingResumes() {
            assertEquals(DownloadJobState.Idle, jobs.state(model.id).first())
            assertNull(activeDownload.read())
            jobs.resumeCutOffDownloads()
            assertTrue(job.children.none())
        }

        suspend fun end() {
            job.cancelAndJoin()
            storeJob.cancelAndJoin()
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private class TransfersInTurn(
    private val scheduler: TestCoroutineScheduler,
    private vararg val transfers: ModelTransfer,
) : ModelTransfer {
    val startTimes = mutableListOf<Duration>()

    override suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener): TransferResult {
        startTimes += scheduler.currentTime.milliseconds
        return transfers[startTimes.lastIndex].download(info, partialFile, listener)
    }
}

private fun transfer(answer: suspend (Path, TransferListener) -> TransferResult) = object : ModelTransfer {
    override suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener) =
        answer(partialFile, listener)
}

private fun modelList(sha256: String) = """
    {
      "models": [
        {
          "name": "Small model",
          "description": "For tests",
          "modelId": "motif/small",
          "commitHash": "${"c".repeat(40)}",
          "modelFile": "small.model",
          "sizeInBytes": $MODEL_BYTES,
          "cacheSizeInBytes": $MODEL_BYTES,
          "sha256": "$sha256",
          "minDeviceMemoryInGb": 8
        }
      ]
    }
"""
