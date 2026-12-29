package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.work.ForegroundUpdater
import androidx.work.ListenableWorker
import androidx.work.ListenableWorker.Result
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestForegroundUpdater
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.util.concurrent.ListenableFuture
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadNotification
import dev.taiphuong.motif.data.generation.download.DownloadRun
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.download.HttpModelTransfer
import dev.taiphuong.motif.data.generation.download.ServerAnswer
import dev.taiphuong.motif.data.generation.download.TestFileServer
import dev.taiphuong.motif.data.generation.download.toData
import dev.taiphuong.motif.data.generation.repository.ModelCatalog
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.data.generation.storage.createPreferencesDataStore
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executor
import java.util.concurrent.FutureTask
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toOkioPath
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val MODEL_BYTES = 100_000
private const val SAVED_BYTES = 40_000
private const val NEEDED_BYTES = MODEL_BYTES + 500_000_000L
private val MODEL_ID = ModelId("Small model")
private val OTHER_SHA_256 = "a".repeat(64)

@RunWith(RobolectricTestRunner::class)
class ModelDownloadWorkerTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val modelBytes = Random(seed = 1).nextBytes(MODEL_BYTES)
    private val modelSha256 = MessageDigest.getInstance("SHA-256").digest(modelBytes).toHexString()
    private val context = RuntimeEnvironment.getApplication()
    private val failures = DownloadFailures()
    private val storeScope = CoroutineScope(Dispatchers.IO)
    private val historyFile by lazy { File(folder.root, "run_history.preferences_pb") }
    private val runHistory by lazy {
        RunHistoryStore(createPreferencesDataStore(storeScope) { historyFile })
    }
    private val modelFile by lazy { File(folder.root, "models/small.model") }
    private val partialFile by lazy { File(folder.root, "models/small.model.part") }

    @Before
    fun startWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    @After
    fun closeStore() = storeScope.cancel()

    @Test
    fun `a file that matches the list gets its final name`() = runTest {
        val result = runWorker()

        assertEquals(Result.success(), result)
        assertContentEquals(modelBytes, modelFile.readBytes())
        assertFalse(partialFile.exists())
    }

    @Test
    fun `a file with another SHA-256 is deleted and the check has failed`() = runTest {
        val result = runWorker(sha256 = OTHER_SHA_256)

        assertFailedWith(DownloadFailure.CheckFailed, result)
        assertFalse(modelFile.exists())
        assertFalse(partialFile.exists())
    }

    @Test
    fun `a cut connection is tried again and keeps the saved bytes`() = runTest {
        val result = runWorker(ServerAnswer.CutAfter(SAVED_BYTES))

        assertEquals(Result.retry(), result)
        assertContentEquals(modelBytes.copyOf(SAVED_BYTES), partialFile.readBytes())
    }

    @Test
    fun `the tenth run in a row without progress fails with a server error and keeps the saved bytes`() = runTest {
        writePartialFile()

        val results = runWithoutProgress(attempts = 0..9)

        assertEquals(List(9) { Result.retry() }, results.dropLast(1))
        assertFailedWith(DownloadFailure.ServerError, results.last())
        assertContentEquals(modelBytes.copyOf(SAVED_BYTES), partialFile.readBytes())
    }

    @Test
    fun `a server that ignores the range and cuts at changing places is stopped`() = runTest {
        val cuts = List(6) { listOf(10_000, 20_000) }.flatten()

        val results = cuts.mapIndexed { attempt, savedBytes ->
            runWorker(ServerAnswer.CutAfter(savedBytes), runAttemptCount = attempt)
        }

        assertEquals(List(11) { Result.retry() }, results.dropLast(1))
        assertFailedWith(DownloadFailure.ServerError, results.last())
    }

    @Test
    fun `a run that goes above the most saved bytes starts the count again`() = runTest {
        writePartialFile()
        runWithoutProgress(attempts = 0..8)
        runWorker(ServerAnswer.CutAfter(SAVED_BYTES + 1), runAttemptCount = 9)

        val results = runWithoutProgress(attempts = 10..18)

        assertEquals(List(9) { Result.retry() }, results)
    }

    @Test
    fun `a stopped run that goes above the most saved bytes starts the count again`() = runTest {
        writePartialFile()
        runWithoutProgress(attempts = 0..3)

        stopRunAfterItsLastByte(runAttemptCount = 4)

        assertEquals(MODEL_BYTES.toLong(), partialFile.length())
        assertEquals(1, runHistory.addRunWithoutProgress(MODEL_ID))
    }

    @Test
    fun `a stopped run without progress adds nothing to the count`() = runTest {
        writePartialFile()
        runWithoutProgress(attempts = 0..2)

        stopRunBeforeItsReply(runAttemptCount = 3)

        assertEquals(4, runHistory.addRunWithoutProgress(MODEL_ID))
    }

    @Test
    fun `a new job starts the count again`() = runTest {
        writePartialFile()
        runWithoutProgress(attempts = 0..8)

        val firstResultOfNewJob = runWithoutProgress(attempts = 0..0).single()

        assertEquals(Result.retry(), firstResultOfNewJob)
    }

    @Test
    fun `a new job measures progress from the bytes that are there and not from the old job`() = runTest {
        runWorker(ServerAnswer.CutAfter(SAVED_BYTES * 2), runAttemptCount = 0)
        runWorker(ServerAnswer.CutAfter(SAVED_BYTES), runAttemptCount = 1)

        runWithoutProgress(attempts = 0..8)
        runWorker(ServerAnswer.CutAfter(SAVED_BYTES + 1), runAttemptCount = 9)
        val results = runWithoutProgress(attempts = 10..18)

        assertEquals(List(9) { Result.retry() }, results)
    }

    @Test
    fun `a server that ignores the range and cuts one byte later each time is stopped in the eighth run`() = runTest {
        val results = loadAgainUntilTheLimit()

        assertEquals(List(7) { Result.retry() }, results.dropLast(1))
        assertFailedWith(DownloadFailure.ServerError, results.last())
        assertTrue(runHistory.loadedBytes(MODEL_ID) > 3 * MODEL_BYTES)
        assertEquals(SAVED_BYTES + 8L, partialFile.length())
    }

    @Test
    fun `stopped runs that load the file again end the job before one more request`() = runTest {
        repeat(4) { attempt ->
            writePartialFile()
            stopRunAfterItsLastByte(attempt, ServerAnswer.WholeFile)
        }
        writePartialFile()

        TestFileServer(modelBytes).use { server ->
            val result = workerFor(server, runAttemptCount = 4).doWork()

            assertFailedWith(DownloadFailure.ServerError, result)
            assertEquals(4L * MODEL_BYTES, runHistory.loadedBytes(MODEL_ID))
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun `a good download that is cut four times loads each byte once`() = runTest {
        val cutResults = (0..3).map { runWorker(ServerAnswer.RequestedBytesCutAfter(20_000), runAttemptCount = it) }

        val lastResult = runWorker(runAttemptCount = 4)

        assertEquals(List(4) { Result.retry() }, cutResults)
        assertEquals(Result.success(), lastResult)
        assertEquals(MODEL_BYTES.toLong(), runHistory.loadedBytes(MODEL_ID))
    }

    @Test
    fun `a new job after the limit counts its loaded bytes from zero`() = runTest {
        loadAgainUntilTheLimit()

        val result = runWorker(ServerAnswer.CutAfter(SAVED_BYTES), runAttemptCount = 0)

        assertEquals(Result.retry(), result)
        assertEquals(SAVED_BYTES.toLong(), runHistory.loadedBytes(MODEL_ID))
    }

    @Test
    fun `a count that cannot be saved fails with a server error`() = runTest {
        writePartialFile()
        historyFile.mkdir()

        val result = runWithoutProgress(attempts = 0..0).single()

        assertFailedWith(DownloadFailure.ServerError, result)
    }

    @Test
    fun `a reply 403 fails with no access and keeps the saved bytes`() = runTest {
        writePartialFile()

        val result = runWorker(ServerAnswer.Status(403))

        assertFailedWith(DownloadFailure.NoAccess, result)
        assertEquals(SAVED_BYTES.toLong(), partialFile.length())
    }

    @Test
    fun `a reply 500 fails with a server error and keeps the saved bytes`() = runTest {
        writePartialFile()

        val result = runWorker(ServerAnswer.Status(500))

        assertFailedWith(DownloadFailure.ServerError, result)
        assertEquals(SAVED_BYTES.toLong(), partialFile.length())
    }

    @Test
    fun `too little free space fails with the missing bytes and without a notification or a request`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val requestsAtNotifications = mutableListOf<Int>()
            val recordingUpdater = recordingUpdater(server, requestsAtNotifications)

            val result = workerFor(server, freeBytes = NEEDED_BYTES - 1, foregroundUpdater = recordingUpdater).doWork()

            assertFailedWith(DownloadFailure.NoSpace(missingBytes = 1), result)
            assertTrue(requestsAtNotifications.isEmpty())
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun `a file that is already there is a success without a request`() = runTest {
        modelFile.parentFile?.mkdirs()
        modelFile.writeBytes(modelBytes)

        TestFileServer(modelBytes).use { server ->
            val result = workerFor(server).doWork()

            assertEquals(Result.success(), result)
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun `the notification is asked for before the first byte`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val requestsAtNotifications = mutableListOf<Int>()
            val recordingUpdater = recordingUpdater(server, requestsAtNotifications)

            workerFor(server, foregroundUpdater = recordingUpdater).doWork()

            assertEquals(0, requestsAtNotifications.first())
            assertEquals(1, server.requests.size)
        }
    }

    @Test
    fun `a refused notification does not stop the download`() = runTest {
        val refusingUpdater = ForegroundUpdater { _, _, _ -> EndedFuture { error("Not allowed") } }

        TestFileServer(modelBytes).use { server ->
            val result = workerFor(server, foregroundUpdater = refusingUpdater).doWork()

            assertEquals(Result.success(), result)
            assertContentEquals(modelBytes, modelFile.readBytes())
        }
    }

    private fun recordingUpdater(server: TestFileServer, requestsAtNotifications: MutableList<Int>) =
        ForegroundUpdater { _, _, _ ->
            requestsAtNotifications += server.requests.size
            EndedFuture { null }
        }

    private fun writePartialFile() {
        partialFile.parentFile?.mkdirs()
        partialFile.writeBytes(modelBytes.copyOf(SAVED_BYTES))
    }

    private fun assertFailedWith(reason: DownloadFailure, result: Result) {
        assertEquals(Result.failure(), result)
        assertEquals(mapOf(MODEL_ID to reason), failures.byModel.value)
    }

    private suspend fun loadAgainUntilTheLimit(): List<Result> =
        (0..7).map { runWorker(ServerAnswer.CutAfter(SAVED_BYTES + 1 + it), runAttemptCount = it) }

    private suspend fun runWithoutProgress(attempts: IntRange): List<Result> =
        attempts.map { runWorker(ServerAnswer.RequestedBytesCutAfter(0), runAttemptCount = it) }

    private suspend fun stopRunAfterItsLastByte(
        runAttemptCount: Int,
        answer: ServerAnswer = ServerAnswer.RequestedBytes,
    ) = coroutineScope {
        TestFileServer(modelBytes, answer).use { server ->
            lateinit var run: Job
            val stoppingUpdater = ForegroundUpdater { _, _, _ ->
                if (server.requests.isNotEmpty()) run.cancel()
                EndedFuture { null }
            }
            val worker = workerFor(server, foregroundUpdater = stoppingUpdater, runAttemptCount = runAttemptCount)
            run = launch { worker.doWork() }
            run.join()
        }
    }

    private suspend fun stopRunBeforeItsReply(runAttemptCount: Int) = coroutineScope {
        lateinit var run: Job
        TestFileServer(modelBytes, ServerAnswer.WholeFileAfter { run.cancel() }).use { server ->
            run = launch { workerFor(server, runAttemptCount = runAttemptCount).doWork() }
            run.join()
        }
    }

    private suspend fun runWorker(
        answer: ServerAnswer = ServerAnswer.RequestedBytes,
        sha256: String = modelSha256,
        runAttemptCount: Int = 0,
    ): Result = TestFileServer(modelBytes, answer).use { server ->
        workerFor(server, sha256 = sha256, runAttemptCount = runAttemptCount).doWork()
    }

    private fun workerFor(
        server: TestFileServer,
        sha256: String = modelSha256,
        freeBytes: Long = NEEDED_BYTES,
        foregroundUpdater: ForegroundUpdater = TestForegroundUpdater(),
        runAttemptCount: Int = 0,
    ): ModelDownloadWorker {
        val factory = workerFactory { context, parameters ->
            ModelDownloadWorker(
                context = context,
                parameters = parameters,
                catalog = ModelCatalog { modelList(sha256) },
                downloadRun = DownloadRun(
                    files = ModelFiles { folder.root.toOkioPath() },
                    space = DownloadSpace { freeBytes },
                    transfer = HttpModelTransfer(server.address),
                    runHistory = runHistory,
                ),
                failures = failures,
                notification = DownloadNotification(context),
            )
        }
        return TestListenableWorkerBuilder<ModelDownloadWorker>(context)
            .setInputData(MODEL_ID.toData())
            .setWorkerFactory(factory)
            .setForegroundUpdater(foregroundUpdater)
            .setRunAttemptCount(runAttemptCount)
            .build()
    }

    private fun workerFactory(create: (Context, WorkerParameters) -> ListenableWorker) = object : WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters,
        ): ListenableWorker = create(appContext, workerParameters)
    }

    private fun modelList(sha256: String) = """
        {
          "models": [
            {
              "name": "${MODEL_ID.value}",
              "description": "For tests",
              "modelId": "motif/small",
              "commitHash": "cccccccccccccccccccccccccccccccccccccccc",
              "modelFile": "small.model",
              "sizeInBytes": $MODEL_BYTES,
              "cacheSizeInBytes": $MODEL_BYTES,
              "sha256": "$sha256",
              "minDeviceMemoryInGb": 8
            }
          ]
        }
    """
}

private class EndedFuture(result: () -> Void?) :
    FutureTask<Void>(result),
    ListenableFuture<Void> {
    init {
        run()
    }

    override fun addListener(listener: Runnable, executor: Executor) = executor.execute(listener)
}
