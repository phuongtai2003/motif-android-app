package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

actual val hasDynamicColors: Boolean = false

@Composable
internal actual fun dynamicColorScheme(darkTheme: Boolean): ColorScheme =
    if (darkTheme) LimeSodaDarkScheme else LimeSodaLightScheme
