package dev.taiphuong.motif.feature.widget.impl.homescreen

import dev.taiphuong.motif.core.render.widget.DayNames
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSMeasurement
import platform.Foundation.NSMeasurementFormatter
import platform.Foundation.NSUnitTemperature
import platform.Foundation.currentLocale
import platform.Foundation.preferredLanguages

private val quotedText = Regex("'[^']*'")

internal fun phoneLanguage(): String =
    NSLocale.preferredLanguages.firstOrNull() as? String ?: "en"

internal fun phoneUsesFahrenheit(locale: NSLocale = NSLocale.currentLocale): Boolean {
    val formatter = NSMeasurementFormatter()
    formatter.locale = locale
    return "F" in formatter.stringFromMeasurement(NSMeasurement(0.0, NSUnitTemperature.celsius))
}

internal fun phoneUsesTwelveHours(locale: NSLocale = NSLocale.currentLocale): Boolean {
    val format = NSDateFormatter.dateFormatFromTemplate("j", 0u, locale).orEmpty()
    return format.replace(quotedText, "").any { it == 'h' || it == 'K' }
}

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
