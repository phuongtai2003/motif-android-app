package dev.taiphuong.motif.data.generation.repository

import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import dev.taiphuong.motif.data.generation.device.PhoneMemory
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadJobState
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.download.WorkManagerDownloadJobs
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.createPreferencesDataStore
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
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
private const val EIGHT_GB = 8L * 1024 * 1024 * 1024

@RunWith(RobolectricTestRunner::class)
class HuggingFaceModelRepositoryOnAndroidTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context = RuntimeEnvironment.getApplication()
    private val catalog = ModelCatalog { TWO_MODELS }
    private val first = catalog.models.first()
    private val failures = DownloadFailures()
    private val workManager by lazy { WorkManager.getInstance(context) }
    private val partialFile by lazy { File(folder.root, "models/first.model.part") }

    @Before
    fun startWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    @Test
    fun `the answer to the model choice is read without WorkManager`() = runTest {
        val workManager = lazy { WorkManager.getInstance(context) }

        openRepository(workManager = workManager).isModelChoiceAnswered.first()

        assertFalse(workManager.isInitialized())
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
    fun `a deleted download leaves no partial file and no waiting job`() = runTest {
        partialFile.writeBytes(PARTIAL_BYTES)
        val repository = openRepository()
        repository.download(first.id)

        repository.delete(first.id)

        assertFalse(partialFile.exists())
        assertEquals(DownloadJobState.Idle, WorkManagerDownloadJobs(lazyOf(workManager)).state(first.id).first())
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

    private fun File.writeBytes(count: Long) {
        parentFile?.mkdirs()
        writeBytes(ByteArray(count.toInt()))
    }

    private suspend fun ModelRepository.stateOfFirst(): ModelState = models.first().first().state

    private suspend fun ReceiveChannel<List<ModelItem>>.waitForFirstModel(state: ModelState) =
        receiveAsFlow().first { it.first().state == state }

    private fun TestScope.openRepository(
        workManager: Lazy<WorkManager> = lazyOf(this@HuggingFaceModelRepositoryOnAndroidTest.workManager),
    ) = HuggingFaceModelRepository(
        catalog = catalog,
        files = ModelFiles { folder.root.toOkioPath() },
        choiceStore = ModelChoiceStore(
            createPreferencesDataStore(backgroundScope) { File(folder.root, "models.preferences_pb") },
        ),
        space = DownloadSpace { Long.MAX_VALUE },
        jobs = WorkManagerDownloadJobs(workManager),
        failures = failures,
        phoneMemory = PhoneMemory { EIGHT_GB },
    )
}
