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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ModelChoiceStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "models.preferences_pb") }
    private val id = ModelId("Small model")

    @Test
    fun `a new store on the same file reads the saved pick`() = runTest {
        val firstOpening = Job()
        assertTrue(ModelChoiceStore(openDataStore(firstOpening)).savePick(id))
        firstOpening.cancelAndJoin()

        val reopened = ModelChoiceStore(openDataStore())

        assertEquals(id, reopened.readPick())
    }

    @Test
    fun `saving no pick removes the saved one`() = runTest {
        val store = ModelChoiceStore(openDataStore())
        store.savePick(id)

        assertTrue(store.savePick(null))

        assertNull(store.readPick())
    }

    @Test
    fun `a file that cannot be read gives no pick`() = runTest {
        file.mkdir()

        assertNull(ModelChoiceStore(openDataStore()).readPick())
    }

    @Test
    fun `a pick that cannot be written gives false`() = runTest {
        file.mkdir()

        assertFalse(ModelChoiceStore(openDataStore()).savePick(id))
    }

    @Test
    fun `a new store has no answer`() = runTest {
        assertFalse(ModelChoiceStore(openDataStore()).isAnswered.first())
    }

    @Test
    fun `a new store on the same file reads the saved answer`() = runTest {
        val firstOpening = Job()
        ModelChoiceStore(openDataStore(firstOpening)).saveAnswer()
        firstOpening.cancelAndJoin()

        val reopened = ModelChoiceStore(openDataStore())

        assertTrue(reopened.isAnswered.first())
    }

    @Test
    fun `saving the answer keeps the pick`() = runTest {
        val store = ModelChoiceStore(openDataStore())
        store.savePick(id)

        store.saveAnswer()

        assertEquals(id, store.readPick())
    }

    @Test
    fun `saving the pick keeps the answer`() = runTest {
        val store = ModelChoiceStore(openDataStore())
        store.saveAnswer()

        store.savePick(id)

        assertTrue(store.isAnswered.first())
    }

    @Test
    fun `a file that cannot be read is not answered`() = runTest {
        file.mkdir()

        assertFalse(ModelChoiceStore(openDataStore()).isAnswered.first())
    }

    private fun TestScope.openDataStore(job: Job = backgroundScope.coroutineContext.job): DataStore<Preferences> =
        createPreferencesDataStore(CoroutineScope(backgroundScope.coroutineContext + job)) { file }
}
