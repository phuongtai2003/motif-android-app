package dev.taiphuong.motif.data.generation

import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import dev.taiphuong.motif.domain.generation.DownloadFailure
import dev.taiphuong.motif.domain.generation.ModelDownloadResult
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelState
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toOkioPath
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val PARTIAL_BYTES = 4L
private const val NEEDED_BYTES = 10 - PARTIAL_BYTES + 500_000_000L
private const val EIGHT_GB = 8L * 1024 * 1024 * 1024

@RunWith(RobolectricTestRunner::class)
class HuggingFaceModelRepositoryDownloadTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context = RuntimeEnvironment.getApplication()
    private val catalog = ModelCatalog { TWO_MODELS }
    private val first = catalog.models.first()
    private val second = catalog.models.last()
    private val failures = DownloadFailures()
    private val workManager by lazy { WorkManager.getInstance(context) }
    private val partialFile by lazy { File(folder.root, "models/first.model.part") }

    @Before
    fun startWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    @Test
    fun `a download with enough space starts and waits with the saved bytes`() = runTest {
        partialFile.writeBytes(PARTIAL_BYTES)
        val repository = openRepository()

        val result = repository.download(first.id)

        assertEquals(ModelDownloadResult.Started, result)
        assertEquals(ModelState.WaitingForWifi(PARTIAL_BYTES), repository.stateOfFirst())
    }

    @Test
    fun `a download with too little space fails with the missing bytes and starts no job`() = runTest {
        partialFile.writeBytes(PARTIAL_BYTES)
        val repository = openRepository(freeBytes = NEEDED_BYTES - 1)

        val result = repository.download(first.id)

        assertEquals(ModelDownloadResult.NoSpace, result)
        assertEquals(
            ModelState.Failed(DownloadFailure.NoSpace(missingBytes = 1), PARTIAL_BYTES),
            repository.stateOfFirst(),
        )
        assertNoJob(first.id)
    }

    @Test
    fun `a failure shows its reason and the saved bytes until the next download`() = runTest {
        partialFile.writeBytes(PARTIAL_BYTES)
        val repository = openRepository()
        failures.report(first.id, DownloadFailure.ServerError)
        assertEquals(ModelState.Failed(DownloadFailure.ServerError, PARTIAL_BYTES), repository.stateOfFirst())

        repository.download(first.id)
        repository.stop(first.id)

        assertEquals(ModelState.NotInstalled(PARTIAL_BYTES), repository.stateOfFirst())
    }

    @Test
    fun `a failure is forgotten after a restart`() = runTest {
        partialFile.writeBytes(PARTIAL_BYTES)
        failures.report(first.id, DownloadFailure.ServerError)

        val restarted = openRepository(failures = DownloadFailures())

        assertEquals(ModelState.NotInstalled(PARTIAL_BYTES), restarted.stateOfFirst())
    }

    @Test
    fun `a second model is not downloaded while the first one waits`() = runTest {
        val repository = openRepository()
        repository.download(first.id)

        val result = repository.download(second.id)

        assertEquals(ModelDownloadResult.OtherDownloadActive, result)
        assertNoJob(second.id)
    }

    @Test
    fun `a ready model is not downloaded again`() = runTest {
        File(folder.root, "models/first.model").writeBytes(first.sizeBytes)

        val result = openRepository().download(first.id)

        assertEquals(ModelDownloadResult.NotNeeded, result)
        assertNoJob(first.id)
    }

    @Test
    fun `a stopped download keeps its partial file`() = runTest {
        partialFile.writeBytes(PARTIAL_BYTES)
        val repository = openRepository()
        repository.download(first.id)

        repository.stop(first.id)

        assertEquals(ModelState.NotInstalled(PARTIAL_BYTES), repository.stateOfFirst())
        assertEquals(PARTIAL_BYTES, partialFile.length())
    }

    @Test
    fun `the pick moves to the next ready model when the picked one is deleted`() = runTest {
        val firstFile = File(folder.root, "models/first.model").apply { writeBytes(first.sizeBytes) }
        File(folder.root, "models/second.model").writeBytes(second.sizeBytes)
        val repository = openRepository()
        repository.pick(first.id)

        repository.delete(first.id)

        assertFalse(firstFile.exists())
        assertEquals(second, repository.pickedFile()?.info)

        repository.delete(second.id)

        assertNull(repository.pickedFile())
    }

    @Test
    fun `a deleted download leaves no partial file and no waiting job`() = runTest {
        partialFile.writeBytes(PARTIAL_BYTES)
        val repository = openRepository()
        repository.download(first.id)

        repository.delete(first.id)

        assertFalse(partialFile.exists())
        assertEquals(DownloadJobState.Idle, DownloadJobs(lazyOf(workManager)).state(first.id).first())
        assertEquals(ModelState.NotInstalled(savedBytes = 0), repository.stateOfFirst())
    }

    @Test
    fun `resumed downloads start WorkManager on a background thread`() = runTest {
        var startThread: Thread? = null
        val recordingWorkManager = lazy {
            startThread = Thread.currentThread()
            WorkManager.getInstance(context)
        }

        openRepository(workManager = recordingWorkManager).resumeDownloads()

        assertNotEquals(Thread.currentThread(), assertNotNull(startThread))
    }

    @Test
    fun `an open list follows a download, a stop, a failure and a delete`() = runTest {
        val repository = openRepository()
        val lists = repository.models.produceIn(backgroundScope)
        lists.waitForFirstModel(ModelState.NotInstalled())

        repository.download(first.id)
        lists.waitForFirstModel(ModelState.WaitingForWifi(savedBytes = 0))

        repository.stop(first.id)
        lists.waitForFirstModel(ModelState.NotInstalled())

        failures.report(first.id, DownloadFailure.NoAccess)
        lists.waitForFirstModel(ModelState.Failed(DownloadFailure.NoAccess, savedBytes = 0))

        repository.delete(first.id)
        lists.waitForFirstModel(ModelState.NotInstalled())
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

    private fun File.writeBytes(count: Long) {
        parentFile?.mkdirs()
        writeBytes(ByteArray(count.toInt()))
    }

    private suspend fun ModelRepository.stateOfFirst(): ModelState = models.first().first().state

    private suspend fun ReceiveChannel<List<ModelItem>>.waitForFirstModel(state: ModelState) =
        receiveAsFlow().first { it.first().state == state }

    private suspend fun assertNoJob(id: ModelId) =
        assertTrue(workManager.getWorkInfosForUniqueWorkFlow(id.value).first().isEmpty())

    private fun TestScope.openRepository(
        freeBytes: Long = Long.MAX_VALUE,
        failures: DownloadFailures = this@HuggingFaceModelRepositoryDownloadTest.failures,
        workManager: Lazy<WorkManager> = lazyOf(this@HuggingFaceModelRepositoryDownloadTest.workManager),
    ) = HuggingFaceModelRepository(
        catalog = catalog,
        files = ModelFiles { folder.root.toOkioPath() },
        choiceStore = ModelChoiceStore(
            createPreferencesDataStore(backgroundScope) { File(folder.root, "models.preferences_pb") },
        ),
        space = DownloadSpace { freeBytes },
        jobs = DownloadJobs(workManager),
        failures = failures,
        phoneMemory = PhoneMemory { EIGHT_GB },
    )
}
