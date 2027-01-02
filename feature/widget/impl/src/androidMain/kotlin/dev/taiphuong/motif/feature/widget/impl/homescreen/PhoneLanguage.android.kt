package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.os.LocaleList
import dev.taiphuong.motif.core.render.widget.DayNames
import java.time.DayOfWeek
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

internal fun phoneLocale(): Locale = LocaleList.getDefault()[0]

internal fun phoneLanguage(locale: Locale = phoneLocale()): String = locale.toLanguageTag()

internal fun phoneDayNames(locale: Locale = phoneLocale()): DayNames = DayNames(
    weekdays = DayOfWeek.entries.map { it.getDisplayName(TextStyle.FULL, locale) },
    months = Month.entries.map { it.getDisplayName(TextStyle.FULL_STANDALONE, locale) },
)
