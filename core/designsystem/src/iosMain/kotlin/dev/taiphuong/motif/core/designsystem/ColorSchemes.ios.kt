package dev.taiphuong.motif.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

@Composable
internal actual fun dynamicColorScheme(darkTheme: Boolean): ColorScheme =
    if (darkTheme) LimeSodaDarkScheme else LimeSodaLightScheme
