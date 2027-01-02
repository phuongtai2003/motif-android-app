package dev.taiphuong.motif.feature.widget.impl

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.impl.homescreen.ALARM_WINDOW_MILLIS
import dev.taiphuong.motif.feature.widget.impl.homescreen.AndroidHomeScreen
import dev.taiphuong.motif.feature.widget.impl.homescreen.NextDayAlarm
import dev.taiphuong.motif.feature.widget.impl.homescreen.WidgetViews
import dev.taiphuong.motif.feature.widget.impl.homescreen.nextMidnightMillis
import java.time.Instant
import java.time.ZoneId
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeWidgetReceiverTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val day = LocalDate(2027, 5, 14)
    private val area = WidgetArea(406, 225)
    private val place = PlaceId(11)
    private val repository = FakeHomeWidgetRepository()
    private val painter = FakeWidgetPainter().apply {
        onPaint = { widget, area, day ->
            WidgetPage(area, widget.pageKeyOn(day, "en-US"), emptyList(), pngBytes(10, 10))
        }
    }
    private val alarm = NextDayAlarm(
        context,
        now = { Instant.parse("2027-05-14T12:00:00Z") },
        zone = { ZoneId.of("UTC") },
    )
    private val updates = mutableListOf<PlaceId>()

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun `the next midnight is right on a normal day and on days with a clock change`() {
        val berlin = ZoneId.of("Europe/Berlin")

        fun midnightAfter(time: String) = Instant.ofEpochMilli(nextMidnightMillis(Instant.parse(time), berlin))

        assertEquals(Instant.parse("2027-05-14T22:00:00Z"), midnightAfter("2027-05-14T13:30:00Z"))
        assertEquals(Instant.parse("2027-03-28T22:00:00Z"), midnightAfter("2027-03-27T23:30:00Z"))
        assertEquals(Instant.parse("2027-10-31T23:00:00Z"), midnightAfter("2027-10-30T22:30:00Z"))
    }

    @Test
    fun `the alarm rings at midnight within ten minutes and does not wake the phone`() {
        alarm.schedule()

        val scheduled = assertNotNull(shadowOf(alarmManager).peekNextScheduledAlarm())
        assertEquals(AlarmManager.RTC, scheduled.getType())
        assertEquals(Instant.parse("2027-05-15T00:00:00Z").toEpochMilli(), scheduled.getTriggerAtMs())
        assertEquals(10 * 60 * 1_000L, ALARM_WINDOW_MILLIS)
        assertEquals(ALARM_WINDOW_MILLIS, scheduled.windowLengthMs)
        val intent = shadowOf(assertNotNull(scheduled.operation))
        assertEquals(ComponentName(context, HomeWidgetReceiver::class.java), intent.savedIntent.component)
        assertEquals(ACTION_NEXT_DAY, intent.savedIntent.action)
        assertTrue(intent.flags and PendingIntent.FLAG_IMMUTABLE != 0)
    }

    @Test
    fun `scheduling after midnight keeps the pending midnight alarm while twice on one day leaves one`() {
        var time = Instant.parse("2027-05-14T12:00:00Z")
        val mutableAlarm = NextDayAlarm(context, now = { time }, zone = { ZoneId.of("UTC") })

        mutableAlarm.schedule()
        time = Instant.parse("2027-05-14T23:59:00Z")
        mutableAlarm.schedule()
        assertEquals(
            listOf(Instant.parse("2027-05-15T00:00:00Z").toEpochMilli()),
            shadowOf(alarmManager).scheduledAlarms.map { it.getTriggerAtMs() },
        )

        time = Instant.parse("2027-05-15T00:00:05Z")
        mutableAlarm.schedule()
        assertEquals(
            listOf(
                Instant.parse("2027-05-15T00:00:00Z").toEpochMilli(),
                Instant.parse("2027-05-16T00:00:00Z").toEpochMilli(),
            ),
            shadowOf(alarmManager).scheduledAlarms.map { it.getTriggerAtMs() },
        )
    }

    @Test
    fun `each change of the day, the clock, the language or the size updates the widget and sets the alarm`() =
        runTest {
            context.placeWidget(place, area)
            val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
            repository.put(clock.id, place)
            val receiver = receiver()
            val triggers = listOf(
                Intent(ACTION_NEXT_DAY),
                Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(place.value)),
                Intent(Intent.ACTION_TIMEZONE_CHANGED),
                Intent(Intent.ACTION_TIME_CHANGED),
                Intent(Intent.ACTION_LOCALE_CHANGED),
                Intent(AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, place.value)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, Bundle()),
            )

            triggers.forEach { trigger ->
                updates.clear()
                alarm.cancel()
                assertNull(shadowOf(alarmManager).peekNextScheduledAlarm())

                receiver.onReceive(context, trigger)

                assertEquals(setOf(place), updates.toSet(), "${trigger.action}")
                assertNotNull(shadowOf(alarmManager).peekNextScheduledAlarm(), "${trigger.action}")
            }
        }

    @Test
    fun `without a widget a new time zone sets no alarm`() = runTest {
        receiver().onReceive(context, Intent(Intent.ACTION_TIMEZONE_CHANGED))

        assertNull(shadowOf(alarmManager).peekNextScheduledAlarm())
    }

    @Test
    fun `removing the last widget ends the alarm`() = runTest {
        alarm.schedule()

        receiver().onReceive(context, Intent(AppWidgetManager.ACTION_APPWIDGET_DISABLED))

        assertNull(shadowOf(alarmManager).peekNextScheduledAlarm())
    }

    @Test
    fun `a removed widget is forgotten`() = runTest {
        context.placeWidget(place, area)

        receiver().onReceive(
            context,
            Intent(AppWidgetManager.ACTION_APPWIDGET_DELETED).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 99),
        )

        assertEquals(setOf(place), repository.keptPlaces)
    }

    @Test
    fun `an unknown place takes the ready widget`() = runTest {
        context.placeWidget(place, area)
        val ready = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))

        receiver().onReceive(
            context,
            Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(place.value)),
        )
        assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))

        assertEquals(WidgetAtPlace.Found(ready), repository.widgetAt(place))
        assertEquals(setOf(area), repository.areasOf(ready.id, PageKey("always")))
    }

    @Test
    fun `a new place and a new size draw only today because the next message waits for them`() = runTest {
        context.placeWidget(place, area)
        assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val receiver = receiver()

        receiver.onReceive(
            context,
            Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(place.value)),
        )
        context.resizeWidget(place, WidgetArea(406, 462))
        receiver.onReceive(
            context,
            Intent(AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, place.value)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, Bundle()),
        )

        assertEquals(
            listOf(area to day, WidgetArea(406, 462) to day),
            painter.painted.map { (_, area, paintedDay) -> area to paintedDay },
        )
    }

    @Test
    fun `the answer puts the right widget there and goes to the home screen before drawing ahead`() = runTest {
        context.placeWidget(place, area)
        val asked = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        painter.onPaint = { widget, area, paintedDay ->
            if (paintedDay > day) awaitCancellation()
            WidgetPage(area, widget.pageKeyOn(paintedDay, "en-US"), emptyList(), pngBytes(10, 10))
        }

        receiver().onReceive(
            context,
            Intent(ACTION_ADDED)
                .putExtra(EXTRA_HOME_WIDGET, asked.id.value)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, place.value),
        )

        assertEquals(WidgetAtPlace.Found(asked), repository.widgetAt(place))
        assertEquals(setOf(area), repository.areasOf(asked.id, PageKey("$day")))
        val opened = assertNotNull(shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity)
        assertEquals(Intent.ACTION_MAIN, opened.action)
        assertTrue(opened.hasCategory(Intent.CATEGORY_HOME))
    }

    @Test
    fun `a run ends after eight seconds with the alarm set`() = runTest {
        context.placeWidget(place, area)
        assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        var endedAfterMillis: Long? = null
        painter.onPaint = { widget, area, paintedDay ->
            if (paintedDay > day) {
                try {
                    awaitCancellation()
                } catch (cancellation: CancellationException) {
                    endedAfterMillis = currentTime
                    throw cancellation
                }
            }
            WidgetPage(area, widget.pageKeyOn(paintedDay, "en-US"), emptyList(), pngBytes(10, 10))
        }

        receiver().onReceive(context, Intent(ACTION_NEXT_DAY))
        advanceTimeBy(9_000)

        assertEquals(8_000, endedAfterMillis)
        assertNotNull(shadowOf(alarmManager).peekNextScheduledAlarm())
    }

    @Test
    fun `no other app can reach the receiver`() {
        val name = ComponentName(context, HomeWidgetReceiver::class.java)

        assertFalse(context.packageManager.getReceiverInfo(name, 0).exported)
    }

    private fun TestScope.receiver(): HomeWidgetReceiver {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val androidHomeScreen =
            AndroidHomeScreen(
                context = context,
                repository = repository,
                views = WidgetViews(context),
                nextDayAlarm = alarm,
                today = { day },
                dispatcher = dispatcher,
            )
        val homeScreen = object : HomeScreen by androidHomeScreen {
            override suspend fun update(place: PlaceId) {
                updates += place
                androidHomeScreen.update(place)
            }
        }
        startKoin {
            modules(
                module {
                    single<HomeScreen> { homeScreen }
                    single<HomeWidgetRepository> { repository }
                    single { alarm }
                    single { KeepWidgetsRight(homeScreen, repository, painter) { day } }
                },
            )
        }
        return HomeWidgetReceiver(dispatcher)
    }
}
