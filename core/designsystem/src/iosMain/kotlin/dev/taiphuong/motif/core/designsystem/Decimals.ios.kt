package dev.taiphuong.motif.core.designsystem

import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSNumberFormatterRoundHalfUp
import platform.Foundation.preferredLanguages

private val localeOfPhone: NSLocale
    get() = NSLocale(NSLocale.preferredLanguages.first() as String)

actual fun Double.withDecimals(count: Int): String = writtenIn(localeOfPhone, count)

actual fun Int.withPhoneDigits(): String = toDouble().writtenIn(localeOfPhone, decimals = 0)

internal fun Double.writtenIn(locale: NSLocale, decimals: Int): String {
    val formatter = NSNumberFormatter()
    formatter.locale = locale
    formatter.numberStyle = NSNumberFormatterDecimalStyle
    formatter.usesGroupingSeparator = false
    formatter.minimumFractionDigits = decimals.toULong()
    formatter.maximumFractionDigits = decimals.toULong()
    formatter.roundingMode = NSNumberFormatterRoundHalfUp
    return formatter.stringFromNumber(NSNumber(double = this)).orEmpty()
}
