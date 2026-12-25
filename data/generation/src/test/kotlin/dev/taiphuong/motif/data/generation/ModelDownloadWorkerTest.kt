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
import dev.taiphuong.motif.domain.generation.DownloadFailure
import dev.taiphuong.motif.domain.generation.ModelId
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executor
import java.util.concurrent.FutureTask
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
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
private const val FOURTH_RUN = 3
private const val FIFTH_RUN = 4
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
    private val modelFile by lazy { File(folder.root, "models/small.model") }
    private val partialFile by lazy { File(folder.root, "models/small.model.part") }

    @Before
    fun startWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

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
    fun `the fifth run without new bytes fails with a server error and keeps the saved bytes`() = runTest {
        writePartialFile()

        val result = runWorker(ServerAnswer.CutAfter(SAVED_BYTES), runAttemptCount = FIFTH_RUN)

        assertFailedWith(DownloadFailure.ServerError, result)
        assertContentEquals(modelBytes.copyOf(SAVED_BYTES), partialFile.readBytes())
    }

    @Test
    fun `the fourth run without new bytes is tried again`() = runTest {
        writePartialFile()

        val result = runWorker(ServerAnswer.CutAfter(SAVED_BYTES), runAttemptCount = FOURTH_RUN)

        assertEquals(Result.retry(), result)
    }

    @Test
    fun `the fifth run with new bytes is tried again`() = runTest {
        writePartialFile()

        val result = runWorker(ServerAnswer.CutAfter(SAVED_BYTES + 1), runAttemptCount = FIFTH_RUN)

        assertEquals(Result.retry(), result)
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
                files = ModelFiles { folder.root },
                space = DownloadSpace { freeBytes },
                transfer = ModelTransfer(server.address),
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
