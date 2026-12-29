package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.model.ColorTheme

@Composable
fun ColorTheme.colorScheme(darkTheme: Boolean): ColorScheme = when (this) {
    ColorTheme.DYNAMIC -> dynamicColorScheme(darkTheme)
    else -> if (darkTheme) ownDarkScheme() else ownLightScheme()
}

expect val hasDynamicColors: Boolean

val offeredThemes: List<ColorTheme> = ColorTheme.entries.filter { it != ColorTheme.DYNAMIC || hasDynamicColors }

@Composable
internal expect fun dynamicColorScheme(darkTheme: Boolean): ColorScheme

internal fun ColorTheme.ownLightScheme(): ColorScheme = when (this) {
    ColorTheme.LIME_SODA, ColorTheme.DYNAMIC -> LimeSodaLightScheme
    ColorTheme.BUBBLEGUM -> BubblegumLightScheme
    ColorTheme.TANGERINE -> TangerineLightScheme
    ColorTheme.BLUEBERRY -> BlueberryLightScheme
}

internal fun ColorTheme.ownDarkScheme(): ColorScheme = when (this) {
    ColorTheme.LIME_SODA, ColorTheme.DYNAMIC -> LimeSodaDarkScheme
    ColorTheme.BUBBLEGUM -> BubblegumDarkScheme
    ColorTheme.TANGERINE -> TangerineDarkScheme
    ColorTheme.BLUEBERRY -> BlueberryDarkScheme
}
