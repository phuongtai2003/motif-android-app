package dev.taiphuong.motif.feature.widget.impl.homescreen

import dev.taiphuong.motif.core.render.widget.DayNames
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

internal fun phoneLanguage(): String =
    NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"

internal fun phoneDayNames(language: String = phoneLanguage()): DayNames {
    val formatter = NSDateFormatter()
    formatter.calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    formatter.locale = NSLocale(language)
    val fromSunday = formatter.standaloneWeekdaySymbols.map { it as String }
    return DayNames(
        weekdays = fromSunday.drop(1) + fromSunday.first(),
        months = formatter.standaloneMonthSymbols.map { it as String },
    )
}
