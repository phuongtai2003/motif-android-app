package dev.taiphuong.motif.core.designsystem

import kotlin.math.roundToLong

actual fun Double.withDecimals(count: Int): String {
    val scale = "1".padEnd(count + 1, '0').toLong()
    val rounded = (this * scale).roundToLong()
    return "${rounded / scale}.${(rounded % scale).toString().padStart(count, '0')}"
}

actual fun Int.withPhoneDigits(): String = toString()
