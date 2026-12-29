package dev.taiphuong.motif.data.generation.repository

import dev.taiphuong.motif.data.generation.device.PhoneMemory
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadJobState
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.download.FakeDownloadJobs
import dev.taiphuong.motif.data.generation.exists
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.openDataStore
import dev.taiphuong.motif.data.generation.writeModel
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import dev.taiphuong.motif.domain.generation.repository.ModelDownloadResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem

private const val PARTIAL_BYTES = 4L
private const val NEEDED_BYTES = 10 - PARTIAL_BYTES + 500_000_000L
private const val EIGHT_GB = 8L * 1024 * 1024 * 1024

class HuggingFaceModelRepositoryDownloadTest {
    private val folder = newTestFolder()
    private val catalog = ModelCatalog { TWO_MODELS }
    private val first = catalog.models.first()
    private val second = catalog.models.last()
    private val failures = DownloadFailures()
    private val jobs = FakeDownloadJobs()
    private val firstFile = folder / "models" / "first.model"
    private val secondFile = folder / "models" / "second.model"
    private val partialFile = folder / "models" / "first.model.part"

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a download with enough space starts and waits with the saved bytes`() = runTest {
        partialFile.writeModel(PARTIAL_BYTES)
        val repository = openRepository()

        val result = repository.download(first.id)

        assertEquals(ModelDownloadResult.Started, result)
        assertEquals(listOf(first.id), jobs.started)

        jobs.show(first.id, DownloadJobState.Waiting)

        assertEquals(ModelState.WaitingForWifi(PARTIAL_BYTES), repository.stateOfFirst())
    }

    @Test
    fun `a download with too little space fails with the missing bytes and starts no job`() = runTest {
        partialFile.writeModel(PARTIAL_BYTES)
        val repository = openRepository(freeBytes = NEEDED_BYTES - 1)

        val result = repository.download(first.id)

        assertEquals(ModelDownloadResult.NoSpace, result)
        assertEquals(
            ModelState.Failed(DownloadFailure.NoSpace(missingBytes = 1), PARTIAL_BYTES),
            repository.stateOfFirst(),
        )
        assertTrue(jobs.started.isEmpty())
    }

    @Test
    fun `a failure shows its reason and the saved bytes until the next download`() = runTest {
        partialFile.writeModel(PARTIAL_BYTES)
        val repository = openRepository()
        failures.report(first.id, DownloadFailure.ServerError)
        assertEquals(ModelState.Failed(DownloadFailure.ServerError, PARTIAL_BYTES), repository.stateOfFirst())

        repository.download(first.id)

        assertEquals(ModelState.NotInstalled(PARTIAL_BYTES), repository.stateOfFirst())
    }

    @Test
    fun `a failure is forgotten after a restart`() = runTest {
        partialFile.writeModel(PARTIAL_BYTES)
        failures.report(first.id, DownloadFailure.ServerError)

        val restarted = openRepository(failures = DownloadFailures())

        assertEquals(ModelState.NotInstalled(PARTIAL_BYTES), restarted.stateOfFirst())
    }

    @Test
    fun `a second model is not downloaded while the first one waits`() = runTest {
        val repository = openRepository()
        jobs.show(first.id, DownloadJobState.Waiting)

        val result = repository.download(second.id)

        assertEquals(ModelDownloadResult.OtherDownloadActive, result)
        assertTrue(jobs.started.isEmpty())
    }

    @Test
    fun `a ready model is not downloaded again`() = runTest {
        firstFile.writeModel(first.sizeBytes)

        val result = openRepository().download(first.id)

        assertEquals(ModelDownloadResult.NotNeeded, result)
        assertTrue(jobs.started.isEmpty())
    }

    @Test
    fun `the pick moves to the next ready model when the picked one is deleted`() = runTest {
        firstFile.writeModel(first.sizeBytes)
        secondFile.writeModel(second.sizeBytes)
        val repository = openRepository()
        repository.pick(first.id)

        repository.delete(first.id)

        assertFalse(firstFile.exists())
        assertEquals(second, repository.pickedFile()?.info)

        repository.delete(second.id)

        assertNull(repository.pickedFile())
    }

    @Test
    fun `a transfer shows the larger of the reported bytes and the partial file`() {
        val notReported = DownloadJobState.Transferring(savedBytes = 0)
        val reported = DownloadJobState.Transferring(savedBytes = 7)

        assertEquals(ModelState.Downloading(4), notReported.toModelState(partialBytes = 4, failure = null))
        assertEquals(ModelState.Downloading(7), reported.toModelState(partialBytes = 4, failure = null))
    }

    @Test
    fun `the memory of the phone is given in whole GB`() = runTest {
        assertEquals(8, openRepository().phoneMemoryGb())
    }

    private suspend fun ModelRepository.stateOfFirst(): ModelState = models.first().first().state

    private fun TestScope.openRepository(
        freeBytes: Long = Long.MAX_VALUE,
        failures: DownloadFailures = this@HuggingFaceModelRepositoryDownloadTest.failures,
    ) = HuggingFaceModelRepository(
        catalog = catalog,
        files = ModelFiles { folder },
        choiceStore = ModelChoiceStore(openDataStore(folder / "models.preferences_pb")),
        space = DownloadSpace { freeBytes },
        jobs = jobs,
        failures = failures,
        phoneMemory = PhoneMemory { EIGHT_GB },
    )
}
