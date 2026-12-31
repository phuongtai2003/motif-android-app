package dev.taiphuong.motif.data.generation.storage

import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.domain.generation.model.ModelId
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import okio.FileSystem

class ModelChoiceStoreTest {
    private val folder = newTestFolder()
    private val file = folder / "models.preferences_pb"
    private val id = ModelId("Small model")

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a new store on the same file reads the saved pick`() = runTest {
        val firstOpening = Job()
        assertTrue(ModelChoiceStore(openDataStore(file, firstOpening)).savePick(id))
        firstOpening.cancelAndJoin()

        val reopened = ModelChoiceStore(openDataStore(file))

        assertEquals(id, reopened.readPick())
    }

    @Test
    fun `saving no pick removes the saved one`() = runTest {
        val store = ModelChoiceStore(openDataStore(file))
        store.savePick(id)

        assertTrue(store.savePick(null))

        assertNull(store.readPick())
    }

    @Test
    fun `a file that cannot be read gives no pick`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)

        assertNull(ModelChoiceStore(openDataStore(file)).readPick())
    }

    @Test
    fun `a pick that cannot be written gives false`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)

        assertFalse(ModelChoiceStore(openDataStore(file)).savePick(id))
    }

    @Test
    fun `a new store has no answer`() = runTest {
        assertFalse(ModelChoiceStore(openDataStore(file)).isAnswered.first())
    }

    @Test
    fun `a new store on the same file reads the saved answer`() = runTest {
        val firstOpening = Job()
        ModelChoiceStore(openDataStore(file, firstOpening)).saveAnswer()
        firstOpening.cancelAndJoin()

        val reopened = ModelChoiceStore(openDataStore(file))

        assertTrue(reopened.isAnswered.first())
    }

    @Test
    fun `saving the answer keeps the pick`() = runTest {
        val store = ModelChoiceStore(openDataStore(file))
        store.savePick(id)

        store.saveAnswer()

        assertEquals(id, store.readPick())
    }

    @Test
    fun `saving the pick keeps the answer`() = runTest {
        val store = ModelChoiceStore(openDataStore(file))
        store.saveAnswer()

        store.savePick(id)

        assertTrue(store.isAnswered.first())
    }

    @Test
    fun `a file that cannot be read is not answered`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)

        assertFalse(ModelChoiceStore(openDataStore(file)).isAnswered.first())
    }

    @Test
    fun `an answer saved after a read error shows in the same flow`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)
        val store = ModelChoiceStore(openDataStore(file))
        val shownAnswers = Channel<Boolean>(Channel.UNLIMITED)
        backgroundScope.launch { store.isAnswered.collect(shownAnswers::send) }
        assertFalse(shownAnswers.receive())

        FileSystem.SYSTEM.delete(file)
        store.saveAnswer()

        assertTrue(shownAnswers.receive())
    }
}
