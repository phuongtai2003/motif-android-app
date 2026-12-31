package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.exists
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.readBytes
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.data.generation.storage.openDataStore
import dev.taiphuong.motif.data.generation.writeBytes
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.ByteString.Companion.toByteString
import okio.FileSystem
import okio.Path

private const val MODEL_BYTES = 100_000
private const val SAVED_BYTES = 40_000
private const val NEEDED_BYTES = MODEL_BYTES + 500_000_000L
private val OTHER_SHA_256 = "a".repeat(64)

class DownloadRunTest {
    private val modelBytes = Random(seed = 1).nextBytes(MODEL_BYTES)
    private val model =
        smallModel.copy(sizeBytes = MODEL_BYTES.toLong(), sha256 = modelBytes.toByteString().sha256().hex())
    private val folder = newTestFolder()
    private val files = ModelFiles { folder }
    private val modelFile = folder / "models" / "small.model"

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a file that matches the list gets its final name and is ready`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val ending = downloadRun(modelTransfer(server.address)).runOnce(model)

            assertEquals(RunEnding.Installed, ending)
            assertEquals(modelFile, files.readyFile(model))
            assertContentEquals(modelBytes, modelFile.readBytes())
            assertFalse(files.partialFile(model).exists())
        }
    }

    @Test
    fun `a file with another SHA-256 is deleted and the check has failed`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val ending = downloadRun(modelTransfer(server.address)).runOnce(model.copy(sha256 = OTHER_SHA_256))

            assertEquals(RunEnding.Failed(DownloadFailure.CheckFailed), ending)
            assertFalse(modelFile.exists())
            assertFalse(files.partialFile(model).exists())
        }
    }

    @Test
    fun `too little free space fails with the missing bytes and without a request`() = runTest {
        TestFileServer(modelBytes).use { server ->
            val run = downloadRun(modelTransfer(server.address), freeBytes = NEEDED_BYTES - 1)

            val ending = run.runOnce(model)

            assertEquals(RunEnding.Failed(DownloadFailure.NoSpace(missingBytes = 1)), ending)
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun `the tenth run in a row without progress fails and keeps the saved bytes`() = runTest {
        val savedBytes = modelBytes.copyOf(SAVED_BYTES)
        files.partialFile(model).writeBytes(savedBytes)

        TestFileServer(modelBytes, ServerAnswer.RequestedBytesCutAfter(0)).use { server ->
            val endings = downloadRun(modelTransfer(server.address)).runInARow(times = 10)

            assertEquals(List(9) { RunEnding.TryAgain }, endings.dropLast(1))
            assertEquals(RunEnding.Failed(DownloadFailure.Other), endings.last())
            assertContentEquals(savedBytes, files.partialFile(model).readBytes())
        }
    }

    @Test
    fun `a server that ignores the range and stops one byte later each time ends the job in the eighth run`() =
        runTest {
            val runHistory = openRunHistory()
            val run = downloadRun(TransferThatStopsOneByteLaterEachTime(modelBytes), runHistory = runHistory)

            val endings = run.runInARow(times = 8)

            assertEquals(List(7) { RunEnding.TryAgain }, endings.dropLast(1))
            assertEquals(RunEnding.Failed(DownloadFailure.Other), endings.last())
            assertTrue(runHistory.loadedBytes(model.id) > 3 * MODEL_BYTES)
        }

    @Test
    fun `runs without a network are not counted as runs without progress`() = runTest {
        val runHistory = openRunHistory()
        val run = downloadRun(TransferWithoutNetwork(), runHistory = runHistory)

        val endings = run.runInARow(times = 11)

        assertEquals(List(11) { RunEnding.NoNetwork }, endings)
        assertEquals(1, runHistory.addRunWithoutProgress(model.id))
    }

    @Test
    fun `an unexpected error fails instead of leaving the run`() = runTest {
        val ending = downloadRun(TransferThatThrows(IllegalStateException("not expected"))).runOnce(model)

        assertEquals(RunEnding.Failed(DownloadFailure.Other), ending)
    }

    @Test
    fun `a stop is not a failure`() = runTest {
        val run = downloadRun(TransferThatThrows(CancellationException("stopped")))

        assertFailsWith<CancellationException> { run.runOnce(model) }
    }

    @Test
    fun `an unexpected error after a stop is not a failure`() = runTest {
        var ending: RunEnding? = null
        val transfer = TransferThatThrowsWhenStopped()
        val download = launch { ending = downloadRun(transfer).runOnce(model) }
        transfer.started.await()

        download.cancelAndJoin()

        assertNull(ending)
    }

    private suspend fun DownloadRun.runOnce(info: ModelInfo) = run(info, isFirstRunOfJob = true) {}

    private suspend fun DownloadRun.runInARow(times: Int): List<RunEnding> =
        List(times) { attempt -> run(model, isFirstRunOfJob = attempt == 0) {} }

    private fun TestScope.openRunHistory() = RunHistoryStore(openDataStore(folder / "run_history.preferences_pb"))

    private fun TestScope.downloadRun(
        transfer: ModelTransfer,
        freeBytes: Long = NEEDED_BYTES,
        runHistory: RunHistoryStore = openRunHistory(),
    ) = DownloadRun(files, DownloadSpace { freeBytes }, transfer, runHistory)
}

private class TransferThatStopsOneByteLaterEachTime(private val modelBytes: ByteArray) : ModelTransfer {
    private var sentBytes = SAVED_BYTES

    override suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener): TransferResult {
        sentBytes++
        return TestFileServer(modelBytes, ServerAnswer.StandStillAfter(sentBytes)).use { server ->
            modelTransfer(server.address, readTimeout = 200.milliseconds).download(info, partialFile, listener)
        }
    }
}

private class TransferWithoutNetwork : ModelTransfer {
    override suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener) =
        TransferResult.NoNetwork
}

private class TransferThatThrows(private val error: Exception) : ModelTransfer {
    override suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener) = throw error
}

private class TransferThatThrowsWhenStopped : ModelTransfer {
    val started = CompletableDeferred<Unit>()

    override suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener): TransferResult {
        started.complete(Unit)
        try {
            awaitCancellation()
        } catch (_: CancellationException) {
            error("not expected")
        }
    }
}
