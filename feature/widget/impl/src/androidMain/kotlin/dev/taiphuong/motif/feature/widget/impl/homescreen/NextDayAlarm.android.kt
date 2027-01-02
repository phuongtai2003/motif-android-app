package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dev.taiphuong.motif.feature.widget.impl.ACTION_NEXT_DAY
import dev.taiphuong.motif.feature.widget.impl.ACTION_NEXT_HOUR
import dev.taiphuong.motif.feature.widget.impl.HomeWidgetReceiver
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal const val ALARM_WINDOW_MILLIS = 600_000L
private const val SECONDS_PER_QUARTER = 900L
private const val QUARTERS_PER_HOUR = 4

internal fun nextMidnightMillis(now: Instant, zone: ZoneId): Long =
    nextDay(now, zone).atStartOfDay(zone).toInstant().toEpochMilli()

private fun nextDay(now: Instant, zone: ZoneId): LocalDate = now.atZone(zone).toLocalDate().plusDays(1)

internal class NextDayAlarm(
    private val context: Context,
    private val now: () -> Instant = Instant::now,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule() {
        val currentZone = zone()
        val day = nextDay(now(), currentZone)
        setAlarm(day.atStartOfDay(currentZone).toInstant(), nextDayIntent(day))
    }

    fun scheduleHour(start: Instant) = setAlarm(start, nextHourIntent(quarterOf(start)))

    fun cancel() {
        val day = nextDay(now(), zone())
        alarmManager.cancel(nextDayIntent(day))
        cancelHours()
    }

    fun cancelHours() {
        val quarter = quarterOf(now())
        (quarter..quarter + QUARTERS_PER_HOUR).forEach { alarmManager.cancel(nextHourIntent(it)) }
    }

    private fun setAlarm(time: Instant, intent: PendingIntent) =
        alarmManager.setWindow(AlarmManager.RTC, time.toEpochMilli(), ALARM_WINDOW_MILLIS, intent)

    private fun nextDayIntent(day: LocalDate): PendingIntent = intentOf(ACTION_NEXT_DAY, day.toEpochDay().toInt())

    private fun nextHourIntent(quarter: Int): PendingIntent = intentOf(ACTION_NEXT_HOUR, quarter)

    private fun quarterOf(time: Instant): Int = (time.epochSecond / SECONDS_PER_QUARTER).toInt()

    private fun intentOf(action: String, number: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        number,
        Intent(context, HomeWidgetReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
