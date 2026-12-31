package dev.taiphuong.motif.data.generation.nightly

import kotlin.time.Instant
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateComponents
import platform.Foundation.timeIntervalSince1970

internal class NightlyTaskQueueInMemory(private val onSubmit: () -> Unit = {}) : NightlyTaskQueue {
    var begin: Instant? = null
        private set
    var refuses = false

    override suspend fun isWaiting(): Boolean = begin != null

    override suspend fun submit(begin: Instant): Boolean {
        onSubmit()
        if (!refuses) this.begin = begin
        return !refuses
    }

    override suspend fun cancel() {
        begin = null
    }
}

internal fun localTime(day: Int, hour: Int): Instant {
    val components = NSDateComponents()
    components.year = 2026
    components.month = 12
    components.day = day.toLong()
    components.hour = hour.toLong()
    val date = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian).dateFromComponents(components)
    return Instant.fromEpochSeconds(checkNotNull(date).timeIntervalSince1970.toLong())
}
