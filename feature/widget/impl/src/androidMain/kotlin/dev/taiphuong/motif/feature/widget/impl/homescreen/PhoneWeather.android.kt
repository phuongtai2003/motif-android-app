package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.content.Context
import android.text.format.DateFormat
import androidx.core.text.util.LocalePreferences

internal fun phoneUsesFahrenheit(): Boolean =
    LocalePreferences.getTemperatureUnit(phoneLocale()) == LocalePreferences.TemperatureUnit.FAHRENHEIT

internal fun Context.phoneUsesTwelveHours(): Boolean = !DateFormat.is24HourFormat(this)
