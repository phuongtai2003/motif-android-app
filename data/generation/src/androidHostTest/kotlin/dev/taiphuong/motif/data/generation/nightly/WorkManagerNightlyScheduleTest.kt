package dev.taiphuong.motif.data.generation.nightly

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.Looper
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.impl.WorkManagerImpl
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.testing.WorkManagerTestInitHelper.ExecutorsMode
import dev.taiphuong.motif.data.generation.DailyDropWorker
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.time.toKotlinInstant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

private const val JOB_NAME = "nightly_designs"
private const val WORK_DATABASE_NAME = "androidx.work.workdb"
private val REFUSED_WRITES = listOf("INSERT", "UPDATE")
private const val LONGEST_WAIT_MILLIS = 30_000L

@RunWith(RobolectricTestRunner::class)
class WorkManagerNightlyScheduleTest {
    private val context = RuntimeEnvironment.getApplication()
    private var now = localTime(day = 30, hour = 23)
    private val workManager by lazy { WorkManager.getInstance(context) }
    private val schedule by lazy { WorkManagerNightlySchedule(lazyOf(workManager), now = { now }) }
    private val night = NightWithFakes()

    @Before
    fun startWorkManager() {
        val configuration = Configuration.Builder()
            .setWorkerFactory(DailyDropWorkerFactory())
            .setClock { now.toEpochMilliseconds() }
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, configuration, ExecutorsMode.PRESERVE_EXECUTORS)
    }

    @Test
    fun `a night that is turned on by day waits for 22 and a phone that charges and rests with free storage`() =
        runBlocking {
            now = localTime(day = 30, hour = 14)

            assertEquals(NightlyScheduleResult.Changed, schedule.turnOn())

            val job = savedJobs().single()
            assertEquals(
                Constraints(requiresCharging = true, requiresDeviceIdle = true, requiresStorageNotLow = true),
                job.constraints,
            )
            assertEquals(24.hours.inWholeMilliseconds, job.periodicityInfo?.repeatIntervalMillis)
            assertEquals(localTime(day = 30, hour = 22), job.nextRun())
            assertTrue(schedule.observeIsOn().first())
        }

    @Test
    fun `a night that is turned on at night can start at once`() = runBlocking {
        schedule.turnOn()

        assertEquals(now, savedJobs().single().nextRun())
    }

    @Test
    fun `a night that is turned on twice is one job with its first time`() = runBlocking {
        schedule.turnOn()
        val firstJob = savedJobs().single()
        now += 1.hours

        assertEquals(NightlyScheduleResult.Changed, schedule.turnOn())

        assertEquals(firstJob.id, savedJobs().single().id)
        assertEquals(firstJob.nextRun(), savedJobs().single().nextRun())
    }

    @Test
    fun `a night that is turned off is off and can be turned on again`() = runBlocking {
        assertFalse(schedule.observeIsOn().first())
        schedule.turnOn()

        assertEquals(NightlyScheduleResult.Changed, schedule.turnOff())

        assertFalse(schedule.observeIsOn().first())
        assertTrue(savedJobs().all { it.state.isFinished })
        schedule.turnOn()
        assertTrue(schedule.observeIsOn().first())
    }

    @Test
    fun `a change that WorkManager can't write fails and changes nothing`() = runBlocking {
        val workManagerWithFile = WorkManagerImpl(context, Configuration.Builder().build())
        val schedule = WorkManagerNightlySchedule(lazyOf(workManagerWithFile), now = { now })
        schedule.turnOn()

        assertEquals(NightlyScheduleResult.Failed, withRefusedWrites { schedule.turnOff() })
        assertTrue(schedule.observeIsOn().first())

        assertEquals(NightlyScheduleResult.Changed, schedule.turnOff())
        assertEquals(NightlyScheduleResult.Failed, withRefusedWrites { schedule.turnOn() })
        assertFalse(schedule.observeIsOn().first())
    }

    @Test
    fun `a run that ends by itself waits for 22 of the next night`() = runBlocking {
        schedule.turnOn()

        meetConditions()
        waitUntil { savedJobs().single().nextRun() == localTime(day = 31, hour = 22) }

        assertEquals(20, night.designs.unseenNightlyDesigns())
        assertEquals(WorkInfo.State.ENQUEUED, savedJobs().single().state)
        assertEquals(0, savedJobs().single().runAttemptCount)
    }

    @Test
    fun `a run that is stopped runs again as soon as the conditions are met`() = runBlocking {
        schedule.turnOn()
        startEndlessRun()
        now += 1.hours

        testDriver().stopRunningWorkWithReason(savedJobs().single().id, WorkInfo.STOP_REASON_DEVICE_STATE)
        waitUntil { savedJobs().single().state == WorkInfo.State.ENQUEUED }

        assertTrue(savedJobs().single().nextRun() < now)
        night.engine.replyMillis = 0
        meetConditions()
        waitUntil { savedJobs().single().nextRun() == localTime(day = 31, hour = 22) }
        assertEquals(20, night.designs.unseenNightlyDesigns())
    }

    @Test
    fun `a night that is turned off while it runs leaves no job`() = runBlocking {
        schedule.turnOn()
        startEndlessRun()
        val id = savedJobs().single().id

        schedule.turnOff()
        waitUntil { night.engine.events.last() == "close" }
        schedule.waitForNextNight(id)

        assertFalse(schedule.observeIsOn().first())
        assertEquals(listOf(WorkInfo.State.CANCELLED), savedJobs().map { it.state })
    }

    private suspend fun startEndlessRun() {
        night.engine.replyMillis = Long.MAX_VALUE
        meetConditions()
        waitUntil { night.engine.prompts.isNotEmpty() }
    }

    private suspend fun meetConditions() {
        val id = savedJobs().single().id
        testDriver().setPeriodDelayMet(id)
        testDriver().setAllConstraintsMet(id)
    }

    private suspend fun waitUntil(isReached: suspend () -> Boolean) {
        val end = System.currentTimeMillis() + LONGEST_WAIT_MILLIS
        while (!isReached()) {
            check(System.currentTimeMillis() < end) { "Still waiting with ${savedJobs()}" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
    }

    private fun testDriver() = checkNotNull(WorkManagerTestInitHelper.getTestDriver(context))

    private suspend fun <T> withRefusedWrites(action: suspend () -> T): T {
        changeDatabaseFile { database ->
            REFUSED_WRITES.forEach { write ->
                database.execSQL(
                    "CREATE TRIGGER refuse_$write BEFORE $write ON WorkSpec " +
                        "BEGIN SELECT RAISE(ABORT, 'The test refuses this write'); END",
                )
            }
        }
        return action().also {
            changeDatabaseFile { database ->
                REFUSED_WRITES.forEach { write -> database.execSQL("DROP TRIGGER refuse_$write") }
            }
        }
    }

    private fun changeDatabaseFile(change: (SQLiteDatabase) -> Unit) {
        val file = File(context.noBackupFilesDir, WORK_DATABASE_NAME)
        val flags = SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING
        SQLiteDatabase.openDatabase(file.path, null, flags).use(change)
    }

    private suspend fun savedJobs(): List<WorkInfo> = workManager.getWorkInfosForUniqueWorkFlow(JOB_NAME).first()

    private fun WorkInfo.nextRun(): Instant = Instant.fromEpochMilliseconds(nextScheduleTimeMillis)

    private fun localTime(day: Int, hour: Int): Instant =
        LocalDateTime.of(2026, 12, day, hour, 0).atZone(ZoneId.systemDefault()).toInstant().toKotlinInstant()

    private inner class DailyDropWorkerFactory : WorkerFactory() {
        override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters) =
            DailyDropWorker(
                appContext,
                workerParameters,
                night.makeNightlyDesigns,
                schedule,
                NightlyNotification(appContext),
            )
    }
}
