package dev.taiphuong.motif.feature.widget.impl

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.children
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.forecastLoadedAt
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.impl.homescreen.ALARM_WINDOW_MILLIS
import dev.taiphuong.motif.feature.widget.impl.homescreen.AndroidHomeScreen
import dev.taiphuong.motif.feature.widget.impl.homescreen.NextDayAlarm
import dev.taiphuong.motif.feature.widget.impl.homescreen.WidgetViews
import dev.taiphuong.motif.feature.widget.impl.homescreen.nextMidnightMillis
import java.time.Instant as JavaInstant
import java.time.ZoneId
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.time.toJavaInstant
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
import org.robolectric.annotation.Config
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
    private val now = Instant.parse("2027-05-14T12:00:00Z")
    private val weatherService = FakeWeatherService()
    private val alarm = NextDayAlarm(
        context,
        now = { now.toJavaInstant() },
        zone = { ZoneId.of("UTC") },
    )
    private val updates = mutableListOf<PlaceId>()

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun `the next midnight is right on a normal day and on days with a clock change`() {
        val berlin = ZoneId.of("Europe/Berlin")

        fun midnightAfter(time: String) = JavaInstant.ofEpochMilli(nextMidnightMillis(JavaInstant.parse(time), berlin))

        assertEquals(JavaInstant.parse("2027-05-14T22:00:00Z"), midnightAfter("2027-05-14T13:30:00Z"))
        assertEquals(JavaInstant.parse("2027-03-28T22:00:00Z"), midnightAfter("2027-03-27T23:30:00Z"))
        assertEquals(JavaInstant.parse("2027-10-31T23:00:00Z"), midnightAfter("2027-10-30T22:30:00Z"))
    }

    @Test
    fun `the alarm rings at midnight within ten minutes and does not wake the phone`() {
        alarm.schedule()

        val scheduled = assertNotNull(shadowOf(alarmManager).peekNextScheduledAlarm())
        assertEquals(AlarmManager.RTC, scheduled.getType())
        assertEquals(JavaInstant.parse("2027-05-15T00:00:00Z").toEpochMilli(), scheduled.getTriggerAtMs())
        assertEquals(10 * 60 * 1_000L, ALARM_WINDOW_MILLIS)
        assertEquals(ALARM_WINDOW_MILLIS, scheduled.windowLengthMs)
        val intent = shadowOf(assertNotNull(scheduled.operation))
        assertEquals(ComponentName(context, HomeWidgetReceiver::class.java), intent.savedIntent.component)
        assertEquals(ACTION_NEXT_DAY, intent.savedIntent.action)
        assertTrue(intent.flags and PendingIntent.FLAG_IMMUTABLE != 0)
    }

    @Test
    fun `scheduling after midnight keeps the pending midnight alarm while twice on one day leaves one`() {
        var time = JavaInstant.parse("2027-05-14T12:00:00Z")
        val mutableAlarm = NextDayAlarm(context, now = { time }, zone = { ZoneId.of("UTC") })

        mutableAlarm.schedule()
        time = JavaInstant.parse("2027-05-14T23:59:00Z")
        mutableAlarm.schedule()
        assertEquals(
            listOf(JavaInstant.parse("2027-05-15T00:00:00Z").toEpochMilli()),
            shadowOf(alarmManager).scheduledAlarms.map { it.getTriggerAtMs() },
        )

        time = JavaInstant.parse("2027-05-15T00:00:05Z")
        mutableAlarm.schedule()
        assertEquals(
            listOf(
                JavaInstant.parse("2027-05-15T00:00:00Z").toEpochMilli(),
                JavaInstant.parse("2027-05-16T00:00:00Z").toEpochMilli(),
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
    fun `a weather widget also sets an alarm at the next hour of its forecast`() = runTest {
        val noon = forecastLoadedAt(now)
        val halfPast = noon.copy(hours = noon.hours.map { it.copy(start = it.start - 30.minutes) })
        val lastHour = forecastLoadedAt(now - 7.days + 1.minutes)
        val tooOld = forecastLoadedAt(now - 8.days)
        val midnight = JavaInstant.parse("2027-05-15T00:00:00Z").toEpochMilli()

        suspend fun alarmAfter(forecast: Forecast?): Instant {
            placeWeather(forecast)
            receiver().onReceive(context, Intent(ACTION_NEXT_HOUR))
            stopKoin()
            val (hour, day) = shadowOf(alarmManager).scheduledAlarms.sortedBy { it.getTriggerAtMs() }
            assertEquals(midnight, day.getTriggerAtMs())
            assertEquals(AlarmManager.RTC to ALARM_WINDOW_MILLIS, hour.getType() to hour.windowLengthMs)
            assertEquals(ACTION_NEXT_HOUR, shadowOf(hour.operation).savedIntent.action)
            alarm.cancel()
            return Instant.fromEpochMilliseconds(hour.getTriggerAtMs())
        }

        assertEquals(now + 1.hours, alarmAfter(noon))
        assertEquals(now + 30.minutes, alarmAfter(halfPast))
        assertEquals(now + 1.hours, alarmAfter(lastHour))
        assertEquals(now + 1.hours, alarmAfter(tooOld))
        assertEquals(now + 1.hours, alarmAfter(null))
    }

    @Test
    fun `the alarm of this hour stays pending for the other widgets when one is updated in the next hour`() {
        alarm.scheduleHour(now.toJavaInstant())
        alarm.scheduleHour(now.toJavaInstant())
        alarm.scheduleHour((now + 1.hours).toJavaInstant())

        assertEquals(listOf(now, now + 1.hours), scheduledTimes())

        alarm.cancel()
        assertEquals(emptyList(), scheduledTimes())
    }

    @Test
    @Config(qualifiers = "en-rGB")
    fun `the stored hour shows before loading and the new one after it`() = runTest {
        placeWeather(forecastLoadedAt(now - 4.hours).withTemperature(4.0))
        var shownBeforeLoading: String? = null
        weatherService.onForecast = {
            shownBeforeLoading = temperatureAt(place)
            forecastLoadedAt(now).withTemperature(9.0)
        }

        receiver().onReceive(context, Intent(ACTION_NEXT_HOUR))

        assertEquals("4°", shownBeforeLoading)
        assertEquals("9°", temperatureAt(place))
    }

    @Test
    @Config(qualifiers = "en-rGB")
    fun `a server that never answers leaves the stored hour and the alarms after eight seconds`() = runTest {
        placeWeather(forecastLoadedAt(now - 4.hours).withTemperature(4.0))
        weatherService.onForecast = { awaitCancellation() }

        receiver().onReceive(context, Intent(ACTION_NEXT_HOUR))
        advanceTimeBy(9_000)

        assertEquals(1, weatherService.askedCities.size)
        assertEquals("4°", temperatureAt(place))
        assertEquals(listOf(now + 1.hours, now + 12.hours), scheduledTimes())
    }

    @Test
    fun `a removed weather widget ends the alarm of the hour and not the one of the day`() = runTest {
        placeWeather(forecastLoadedAt(now))
        alarm.scheduleHour((now + 1.hours).toJavaInstant())
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        repository.put(clock.id, place)

        receiver().onReceive(
            context,
            Intent(AppWidgetManager.ACTION_APPWIDGET_DELETED).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 99),
        )

        assertEquals(listOf(now + 12.hours), scheduledTimes())
    }

    @Test
    fun `no other app can reach the receiver`() {
        val name = ComponentName(context, HomeWidgetReceiver::class.java)

        assertFalse(context.packageManager.getReceiverInfo(name, 0).exported)
    }

    private suspend fun placeWeather(forecast: Forecast?): HomeWidgetId {
        context.placeWidget(place, area)
        val lagoonWeather = sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER }
        val weather = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(copenhagen)))
        repository.put(weather.id, place)
        forecast?.let { repository.saveForecast(weather.id, it) }
        painter.onPaint = { widget, area, day ->
            val temperature =
                LiveText(LiveTextName.TEMPERATURE, 20f, 120f, 120f, 60f, false, 0f, -1, false, false, null)
            WidgetPage(area, widget.pageKeyOn(day, "en-US"), listOf(temperature), pngBytes(10, 10))
        }
        return weather.id
    }

    private fun Forecast.withTemperature(celsius: Double) = copy(hours = hours.map { it.copy(celsius = celsius) })

    private fun temperatureAt(place: PlaceId): String {
        val texts = assertNotNull(context.shownAt(place)).findViewById<ViewGroup>(R.id.texts)
        return (texts.children.single() as TextView).text.toString()
    }

    private fun scheduledTimes(): List<Instant> = shadowOf(alarmManager).scheduledAlarms
        .map { Instant.fromEpochMilliseconds(it.getTriggerAtMs()) }
        .sorted()

    private fun TestScope.receiver(): HomeWidgetReceiver {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val androidHomeScreen =
            AndroidHomeScreen(
                context = context,
                repository = repository,
                views = WidgetViews(context),
                nextDayAlarm = alarm,
                today = { day },
                now = { now },
                dispatcher = dispatcher,
            )
        val keepForecastsFresh = KeepForecastsFresh(androidHomeScreen, repository, weatherService) { now }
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
                    single { KeepWidgetsRight(homeScreen, repository, painter, keepForecastsFresh) { day } }
                },
            )
        }
        return HomeWidgetReceiver(dispatcher)
    }
}
