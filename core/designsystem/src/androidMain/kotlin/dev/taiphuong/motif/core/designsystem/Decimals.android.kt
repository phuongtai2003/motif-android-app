package dev.taiphuong.motif.core.designsystem

import java.util.Locale

actual fun Double.withDecimals(count: Int): String = String.format(Locale.getDefault(), "%.${count}f", this)

actual fun Int.withPhoneDigits(): String = String.format(Locale.getDefault(), "%d", this)
