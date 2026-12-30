package dev.taiphuong.motif.data.generation

import android.app.NotificationManager
import android.content.Context
import androidx.work.ListenableWorker.Result
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import dev.taiphuong.motif.data.generation.nightly.NightWithFakes
import dev.taiphuong.motif.data.generation.nightly.NightlyNotification
import dev.taiphuong.motif.data.generation.nightly.WorkManagerNightlySchedule
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.toKotlinInstant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val MOST_DESIGNS_OF_A_NIGHT = 20

@RunWith(RobolectricTestRunner::class)
class DailyDropWorkerTest {
    private val context = RuntimeEnvironment.getApplication()
    private val lastNight = LocalDateTime.of(
        2026,
        12,
        30,
        22,
        0,
    ).atZone(ZoneId.systemDefault()).toInstant().toKotlinInstant()
    private var now = lastNight
    private val workManager by lazy { WorkManager.getInstance(context) }
    private val schedule by lazy { WorkManagerNightlySchedule(lazyOf(workManager), now = { now }) }
    private val night = NightWithFakes()

    @Before
    fun startWorkManager() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    @Test
    fun `the first and the fifth try make designs and the sixth none and each one sets the next night`() = runBlocking {
        schedule.turnOn()

        val runs = listOf(0, 4, 5).map { runAttemptCount ->
            night.designs.setDesigns(emptyList())
            notificationManager().cancelAll()
            now += 1.hours

            assertEquals(Result.success(), worker(runAttemptCount).doWork())

            Triple(night.designs.unseenNightlyDesigns(), notificationManager().activeNotifications.size, nextRun())
        }

        val nextNight = (lastNight + 24.hours).toEpochMilliseconds()
        assertEquals(
            listOf(
                Triple(MOST_DESIGNS_OF_A_NIGHT, 1, nextNight),
                Triple(MOST_DESIGNS_OF_A_NIGHT, 1, nextNight),
                Triple(0, 0, nextNight),
            ),
            runs,
        )
    }

    private suspend fun worker(runAttemptCount: Int): DailyDropWorker =
        TestListenableWorkerBuilder<DailyDropWorker>(context)
            .setId(savedJob().id)
            .setRunAttemptCount(runAttemptCount)
            .setWorkerFactory(DailyDropWorkerFactory())
            .build()

    private suspend fun nextRun(): Long = savedJob().nextScheduleTimeMillis

    private suspend fun savedJob() = workManager.getWorkInfosForUniqueWorkFlow("nightly_designs").first().single()

    private fun notificationManager() = context.getSystemService(NotificationManager::class.java)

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
