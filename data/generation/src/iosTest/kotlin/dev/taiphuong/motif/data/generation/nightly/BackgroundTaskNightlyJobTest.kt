package dev.taiphuong.motif.data.generation.nightly

import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.storage.openDataStore
import dev.taiphuong.motif.domain.generation.usecase.MakeNightlyDesigns
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import okio.FileSystem

@OptIn(ExperimentalCoroutinesApi::class)
class BackgroundTaskNightlyJobTest {
    private val folder = newTestFolder()
    private val clock = TestCoroutineScheduler()
    private val scope = CoroutineScope(StandardTestDispatcher(clock) + SupervisorJob())
    private val night = NightWithFakes(scope)
    private val queue = NightlyTaskQueueInMemory(onSubmit = { night.engine.events += "request" })
    private val toldNumbers = mutableListOf<Int>()
    private val endings = mutableListOf<Boolean>()
    private var now = localTime(day = 30, hour = 23)
    private var freeBytes = 500_000_000L

    @AfterTest
    fun endScopeAndDeleteFolder() {
        scope.cancel()
        FileSystem.SYSTEM.deleteRecursively(folder)
    }

    @Test
    fun `a run asks for the next night first and then makes and tells 20 designs and closes the model`() = runTest {
        val schedule = scheduleThatIsOn()

        jobFor(schedule).start(endings::add).passUntilEnd()

        assertEquals(listOf("request", "load"), night.engine.events.take(2))
        assertEquals("close", night.engine.events.last())
        assertEquals(localTime(day = 31, hour = 22), queue.begin)
        assertEquals(20, night.designs.unseenNightlyDesigns())
        assertEquals(listOf(20), toldNumbers)
        assertEquals(listOf(true), endings)
    }

    @Test
    fun `a run with the switch off makes and asks for nothing`() = runTest {
        jobFor(newSchedule()).start(endings::add).passUntilEnd()

        assertNull(queue.begin)
        assertNothingMade()
    }

    @Test
    fun `a run with less than 500 MB of free storage only asks for the next night`() = runTest {
        freeBytes = 499_000_000

        jobFor(scheduleThatIsOn()).start(endings::add).passUntilEnd()

        assertEquals(localTime(day = 31, hour = 22), queue.begin)
        assertNothingMade()
    }

    @Test
    fun `a run that iOS ends after 3 designs asks to go on and then closes the model and tells them`() = runTest {
        val job = jobFor(scheduleThatIsOn())
        val run = job.startAndMakeThreeDesigns()
        now += 1.hours

        job.endEarly(run)
        run.passUntilEnd()

        assertEquals(listOf("request", "close"), night.engine.events.filter { it != "reply" })
        assertEquals(now, queue.begin)
        assertEquals(3, night.designs.unseenNightlyDesigns())
        assertEquals(listOf(3), toldNumbers)
        assertEquals(listOf(false), endings)
    }

    @Test
    fun `a run that iOS ends after the night was turned off asks for nothing`() = runTest {
        val schedule = scheduleThatIsOn()
        val job = jobFor(schedule)
        val run = job.startAndMakeThreeDesigns()
        schedule.turnOff()

        job.endEarly(run)
        run.passUntilEnd()

        assertNull(queue.begin)
        assertEquals(listOf(3), toldNumbers)
        assertEquals(listOf(false), endings)
    }

    @Test
    fun `an exception ends only the run and the next night waits`() = runTest {
        val job = jobFor(scheduleThatIsOn(), makeNightlyDesigns = lazy { error("not expected") })

        job.start(endings::add).passUntilEnd()

        assertEquals(listOf(false), endings)
        assertEquals(localTime(day = 31, hour = 22), queue.begin)
        assertTrue(scope.isActive)
    }

    private fun TestScope.newSchedule() = BackgroundTaskNightlySchedule(
        openDataStore(folder / "run_history.preferences_pb"),
        queue,
        askForNotifications = {},
        now = { now },
    )

    private suspend fun TestScope.scheduleThatIsOn(): BackgroundTaskNightlySchedule {
        val schedule = newSchedule()
        schedule.turnOn()
        night.engine.events.clear()
        return schedule
    }

    private fun jobFor(
        schedule: BackgroundTaskNightlySchedule,
        makeNightlyDesigns: Lazy<MakeNightlyDesigns> = lazyOf(night.makeNightlyDesigns),
    ) = BackgroundTaskNightlyJob(
        schedule,
        makeNightlyDesigns,
        freeBytes = { freeBytes },
        showNotification = { toldNumbers += it },
        scope,
    )

    private suspend fun BackgroundTaskNightlyJob.startAndMakeThreeDesigns(): Job {
        night.engine.replyMillis = 1_000
        val run = start(endings::add)
        run.passUntil {
            clock.advanceTimeBy(100.milliseconds)
            night.designs.addedPages.size == 3
        }
        night.engine.events.clear()
        return run
    }

    private suspend fun assertNothingMade() {
        assertEquals(0, night.designs.unseenNightlyDesigns())
        assertEquals(emptyList(), toldNumbers)
        assertEquals(listOf(true), endings)
    }

    private suspend fun Job.passUntilEnd() = passUntil { isCompleted }

    private suspend fun Job.passUntil(isReached: () -> Boolean) {
        while (!isReached()) {
            check(!isCompleted) { "The run ended too early" }
            clock.runCurrent()
            withContext(Dispatchers.Default) { delay(1.milliseconds) }
        }
    }
}
