package dev.taiphuong.motif.data.generation.nightly

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.storage.openDataStore
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.IOException

class BackgroundTaskNightlyScheduleTest {
    private val folder = newTestFolder()
    private val file = folder / "run_history.preferences_pb"
    private val events = mutableListOf<String>()
    private val queue = NightlyTaskQueueInMemory(onSubmit = { events += "request" })
    private var now = localTime(day = 30, hour = 14)

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a night that is turned on by day waits for 22 also when it is turned on twice`() = runTest {
        val schedule = schedule(openDataStore(file))
        assertFalse(schedule.observeIsOn().first())

        repeat(2) {
            assertEquals(NightlyScheduleResult.Changed, schedule.turnOn())

            assertEquals(localTime(day = 30, hour = 22), queue.begin)
            assertTrue(schedule.observeIsOn().first())
        }
    }

    @Test
    fun `a night that is turned on at night can start at once`() = runTest {
        now = localTime(day = 30, hour = 23)

        schedule(openDataStore(file)).turnOn()

        assertEquals(now, queue.begin)
    }

    @Test
    fun `a night that is turned off is off and has no request`() = runTest {
        val schedule = schedule(openDataStore(file))
        schedule.turnOn()

        assertEquals(NightlyScheduleResult.Changed, schedule.turnOff())

        assertNull(queue.begin)
        assertFalse(schedule.observeIsOn().first())
    }

    @Test
    fun `a night is still on after the app was closed`() = runTest {
        val firstOpening = Job()
        schedule(openDataStore(file, firstOpening)).turnOn()
        firstOpening.cancelAndJoin()

        assertTrue(schedule(openDataStore(file)).observeIsOn().first())
    }

    @Test
    fun `a night that iOS refuses is not allowed and stays off`() = runTest {
        val schedule = schedule(openDataStore(file))
        queue.refuses = true

        assertEquals(NightlyScheduleResult.NotAllowed, schedule.turnOn())

        assertFalse(schedule.observeIsOn().first())
    }

    @Test
    fun `a change that can not be written fails and changes nothing`() = runTest {
        val dataStore = openDataStore(file)
        val failingSchedule = schedule(ReadOnlyDataStore(dataStore))

        assertEquals(NightlyScheduleResult.Failed, failingSchedule.turnOn())
        assertNull(queue.begin)
        assertFalse(failingSchedule.observeIsOn().first())

        schedule(dataStore).turnOn()
        assertEquals(NightlyScheduleResult.Failed, failingSchedule.turnOff())
        assertEquals(localTime(day = 30, hour = 22), queue.begin)
        assertTrue(failingSchedule.observeIsOn().first())
    }

    @Test
    fun `a night turned on after a read error shows in the same flow`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)
        val schedule = schedule(openDataStore(file))
        val shownValues = Channel<Boolean>(Channel.UNLIMITED)
        backgroundScope.launch { schedule.observeIsOn().collect(shownValues::send) }
        assertFalse(shownValues.receive())

        FileSystem.SYSTEM.delete(file)
        schedule.turnOn()

        assertTrue(shownValues.receive())
    }

    @Test
    fun `the question for notifications comes before the request`() = runTest {
        schedule(openDataStore(file)).turnOn()

        assertEquals(listOf("question", "request"), events)
    }

    @Test
    fun `a start of the app asks again only for a night that is on and has no request`() = runTest {
        val schedule = schedule(openDataStore(file))
        schedule.waitAgainIfLost()
        assertNull(queue.begin)

        schedule.turnOn()
        now += 9.hours
        schedule.waitAgainIfLost()
        assertEquals(localTime(day = 30, hour = 22), queue.begin)

        queue.cancel()
        schedule.waitAgainIfLost()
        assertEquals(now, queue.begin)
    }

    private fun schedule(dataStore: DataStore<Preferences>) = BackgroundTaskNightlySchedule(
        dataStore,
        queue,
        askForNotifications = { events += "question" },
        now = { now },
    )
}

private class ReadOnlyDataStore(private val dataStore: DataStore<Preferences>) : DataStore<Preferences> by dataStore {
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        throw IOException("The file can't be written")
}
