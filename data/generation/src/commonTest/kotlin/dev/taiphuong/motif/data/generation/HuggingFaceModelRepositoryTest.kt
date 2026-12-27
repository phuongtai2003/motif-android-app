package dev.taiphuong.motif.data.generation

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import dev.taiphuong.motif.domain.generation.ModelFile
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelState
import java.io.File
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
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

private const val BYTES_PER_GB = 1024L * 1024 * 1024

internal const val TWO_MODELS = """
    {
      "models": [
        {
          "name": "First model",
          "description": "For tests",
          "modelId": "motif/first",
          "commitHash": "cccccccccccccccccccccccccccccccccccccccc",
          "modelFile": "first.model",
          "sizeInBytes": 10,
          "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
          "minDeviceMemoryInGb": 8,
          "recommended": true
        },
        {
          "name": "Second model",
          "description": "For tests",
          "modelId": "motif/second",
          "commitHash": "cccccccccccccccccccccccccccccccccccccccc",
          "modelFile": "second.model",
          "sizeInBytes": 20,
          "sha256": "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
          "minDeviceMemoryInGb": 12
        }
      ]
    }
"""

@RunWith(RobolectricTestRunner::class)
class HuggingFaceModelRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context = RuntimeEnvironment.getApplication()
    private val catalog = ModelCatalog { TWO_MODELS }
    private val first = catalog.models.first()
    private val second = catalog.models.last()
    private val firstFile by lazy { File(folder.root, "models/first.model") }
    private val secondFile by lazy { File(folder.root, "models/second.model") }
    private val storeFile by lazy { File(folder.root, "models.preferences_pb") }

    @Before
    fun startWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    @Test
    fun `the only ready model is picked and stored, and stays when an earlier one becomes ready`() = runTest {
        val store = openStore()
        val repository = openRepository(store)
        secondFile.writeModel(sizeBytes = 20)

        assertEquals(second.id, repository.pickedId())
        assertEquals(second.id, store.readPick())

        firstFile.writeModel(sizeBytes = 10)

        assertEquals(second.id, repository.pickedId())
    }

    @Test
    fun `a model that is not ready cannot be picked`() = runTest {
        val repository = openRepository()
        firstFile.writeModel(sizeBytes = 10)
        val modelsBefore = repository.models.first()

        val result = repository.pick(second.id)

        assertEquals(ModelPickResult.NotReady, result)
        assertEquals(modelsBefore, repository.models.first())
        assertEquals(listOf(ModelState.Ready, ModelState.NotInstalled()), modelsBefore.map { it.state })
    }

    @Test
    fun `a model that is not installed has the saved bytes of its partial file`() = runTest {
        File(folder.root, "models/first.model.part").writeModel(sizeBytes = 7)

        val states = openRepository().models.first().map { it.state }

        assertEquals(listOf<ModelState>(ModelState.NotInstalled(savedBytes = 7), ModelState.NotInstalled()), states)
    }

    @Test
    fun `a new repository on the same store and folder has the same pick`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val firstOpening = Job()
        assertEquals(ModelPickResult.Picked, openRepository(openStore(firstOpening)).pick(second.id))
        firstOpening.cancelAndJoin()

        val reopened = openRepository()

        assertEquals(second.id, reopened.pickedId())
        assertEquals(ModelFile(second, secondFile.path), reopened.pickedFile())
    }

    @Test
    fun `another ready model is picked when the file of the picked one is gone`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val repository = openRepository()
        repository.pick(second.id)

        secondFile.delete()

        assertEquals(first.id, repository.pickedId())
    }

    @Test
    fun `no model is picked when none is ready`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        val repository = openRepository()
        repository.pick(first.id)

        firstFile.delete()

        assertNull(repository.pickedId())
        assertNull(repository.pickedFile())
    }

    @Test
    fun `the first ready model is picked when the stored one is not in the list`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val store = openStore()
        store.savePick(ModelId("Removed model"))

        assertEquals(first.id, openRepository(store).pickedId())
    }

    @Test
    fun `a pick that cannot be written keeps the old pick`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val dataStore = FakeFailingDataStore(openDataStore())
        val store = ModelChoiceStore(dataStore)
        val repository = openRepository(store)
        assertEquals(ModelPickResult.Picked, repository.pick(second.id))
        assertEquals(second.id, store.readPick())
        dataStore.failsToWrite = true

        val result = repository.pick(first.id)

        assertEquals(ModelPickResult.NotSaved, result)
        assertEquals(second.id, repository.pickedId())
        assertEquals(ModelFile(second, secondFile.path), repository.pickedFile())
    }

    @Test
    fun `an answered model choice stays answered after a delete`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        val repository = openRepository()
        repository.answerModelChoice()
        assertTrue(repository.isModelChoiceAnswered.first())

        repository.delete(first.id)

        assertTrue(repository.isModelChoiceAnswered.first())
    }

    @Test
    fun `only the model that fits the memory of the phone is recommended`() = runTest {
        val items = openRepository(phoneMemoryGb = 8).models.first()

        assertEquals(listOf(first), items.filter { it.isRecommended }.map { it.info })
    }

    @Test
    fun `no model is recommended on a phone with too little memory`() = runTest {
        val items = openRepository(phoneMemoryGb = 7).models.first()

        assertTrue(items.none { it.isRecommended })
    }

    @Test
    fun `the answer to the model choice is read without WorkManager`() = runTest {
        val workManager = lazy { WorkManager.getInstance(context) }

        openRepository(workManager = workManager).isModelChoiceAnswered.first()

        assertFalse(workManager.isInitialized())
    }

    private fun File.writeModel(sizeBytes: Int) {
        parentFile?.mkdirs()
        writeBytes(ByteArray(sizeBytes))
    }

    private suspend fun ModelRepository.pickedId(): ModelId? = models.first().singleOrNull { it.isPicked }?.info?.id

    private fun TestScope.openRepository(
        store: ModelChoiceStore = openStore(),
        phoneMemoryGb: Int = 8,
        workManager: Lazy<WorkManager> = lazy { WorkManager.getInstance(context) },
    ) = HuggingFaceModelRepository(
        catalog = catalog,
        files = ModelFiles { folder.root.toOkioPath() },
        choiceStore = store,
        space = DownloadSpace { 0 },
        jobs = DownloadJobs(workManager),
        failures = DownloadFailures(),
        phoneMemory = PhoneMemory { phoneMemoryGb * BYTES_PER_GB },
    )

    private fun TestScope.openStore(job: Job = backgroundScope.coroutineContext.job) =
        ModelChoiceStore(openDataStore(job))

    private fun TestScope.openDataStore(job: Job = backgroundScope.coroutineContext.job) =
        createPreferencesDataStore(CoroutineScope(backgroundScope.coroutineContext + job)) { storeFile }
}

private class FakeFailingDataStore(private val dataStore: DataStore<Preferences>) :
    DataStore<Preferences> by dataStore {
    var failsToWrite = false

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        if (failsToWrite) throw IOException("The store cannot be written")
        return dataStore.updateData(transform)
    }
}
