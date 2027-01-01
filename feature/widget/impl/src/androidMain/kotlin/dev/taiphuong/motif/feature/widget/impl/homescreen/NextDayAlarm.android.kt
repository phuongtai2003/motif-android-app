package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dev.taiphuong.motif.feature.widget.impl.ACTION_NEXT_DAY
import dev.taiphuong.motif.feature.widget.impl.HomeWidgetReceiver
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal const val ALARM_WINDOW_MILLIS = 600_000L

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
        val midnight = day.atStartOfDay(currentZone).toInstant().toEpochMilli()
        alarmManager.setWindow(AlarmManager.RTC, midnight, ALARM_WINDOW_MILLIS, nextDayIntent(day))
    }

    fun cancel() {
        val day = nextDay(now(), zone())
        alarmManager.cancel(nextDayIntent(day))
    }

    private fun nextDayIntent(day: LocalDate): PendingIntent = PendingIntent.getBroadcast(
        context,
        day.toEpochDay().toInt(),
        Intent(context, HomeWidgetReceiver::class.java).setAction(ACTION_NEXT_DAY),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
