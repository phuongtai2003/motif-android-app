package dev.taiphuong.motif.data.generation

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.taiphuong.motif.domain.generation.ModelId
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private const val MOST_BYTES = 3_500_000_000L

class RunHistoryStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "run_history.preferences_pb") }
    private val id = ModelId("Small model")
    private val otherId = ModelId("Other model")

    @Test
    fun `the count grows by one for its model only`() = runTest {
        val store = RunHistoryStore(openDataStore())

        assertEquals(1, store.addRunWithoutProgress(id))
        assertEquals(2, store.addRunWithoutProgress(id))
        assertEquals(1, store.addRunWithoutProgress(otherId))
    }

    @Test
    fun `a size above the most bytes is progress and starts the count again`() = runTest {
        val store = RunHistoryStore(openDataStore())
        store.startJob(id, MOST_BYTES)
        store.addRunWithoutProgress(id)

        assertTrue(store.keepProgress(id, MOST_BYTES + 1))

        assertFalse(store.keepProgress(id, MOST_BYTES + 1))
        assertEquals(1, store.addRunWithoutProgress(id))
    }

    @Test
    fun `a size at or below the most bytes is not progress and leaves the count`() = runTest {
        val store = RunHistoryStore(openDataStore())
        store.startJob(id, MOST_BYTES)
        store.addRunWithoutProgress(id)

        assertFalse(store.keepProgress(id, MOST_BYTES))
        assertFalse(store.keepProgress(id, MOST_BYTES - 1))

        assertEquals(2, store.addRunWithoutProgress(id))
    }

    @Test
    fun `without a saved number the first byte is progress`() = runTest {
        val store = RunHistoryStore(openDataStore())

        assertFalse(store.keepProgress(id, 0))
        assertTrue(store.keepProgress(id, 1))
    }

    @Test
    fun `a new job starts both numbers of its model again`() = runTest {
        val store = RunHistoryStore(openDataStore())
        store.startJob(id, MOST_BYTES)
        store.addRunWithoutProgress(id)
        store.addRunWithoutProgress(otherId)

        store.startJob(id, 10)

        assertEquals(1, store.addRunWithoutProgress(id))
        assertEquals(2, store.addRunWithoutProgress(otherId))
        assertTrue(store.keepProgress(id, 11))
    }

    @Test
    fun `both numbers are still there after a restart`() = runTest {
        val firstOpening = Job()
        val store = RunHistoryStore(openDataStore(firstOpening))
        store.startJob(id, MOST_BYTES)
        store.addRunWithoutProgress(id)
        firstOpening.cancelAndJoin()

        val reopened = RunHistoryStore(openDataStore())

        assertFalse(reopened.keepProgress(id, MOST_BYTES))
        assertEquals(2, reopened.addRunWithoutProgress(id))
    }

    @Test
    fun `the loaded bytes add up for their model only and stay when the size grows`() = runTest {
        val store = RunHistoryStore(openDataStore())
        store.addLoadedBytes(id, MOST_BYTES)
        store.keepProgress(id, MOST_BYTES)
        store.addLoadedBytes(id, 1)

        assertEquals(MOST_BYTES + 1, store.loadedBytes(id))
        assertEquals(0, store.loadedBytes(otherId))
    }

    @Test
    fun `the loaded bytes are still there after a restart`() = runTest {
        val firstOpening = Job()
        RunHistoryStore(openDataStore(firstOpening)).addLoadedBytes(id, MOST_BYTES)
        firstOpening.cancelAndJoin()

        assertEquals(MOST_BYTES, RunHistoryStore(openDataStore()).loadedBytes(id))
    }

    @Test
    fun `numbers that cannot be saved give no count and no progress`() = runTest {
        file.mkdir()
        val store = RunHistoryStore(openDataStore())

        assertNull(store.addRunWithoutProgress(id))
        assertFalse(store.keepProgress(id, MOST_BYTES))
    }

    private fun TestScope.openDataStore(job: Job = backgroundScope.coroutineContext.job): DataStore<Preferences> =
        createPreferencesDataStore(CoroutineScope(backgroundScope.coroutineContext + job)) { file }
}
