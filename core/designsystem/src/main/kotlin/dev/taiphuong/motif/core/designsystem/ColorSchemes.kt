package dev.taiphuong.motif.core.designsystem

import androidx.compose.material3.ColorScheme
import dev.taiphuong.motif.core.model.ColorTheme

internal fun ColorTheme.lightScheme(): ColorScheme = when (this) {
    ColorTheme.LIME_SODA -> LimeSodaLightScheme
    ColorTheme.BUBBLEGUM -> BubblegumLightScheme
    ColorTheme.TANGERINE -> TangerineLightScheme
    ColorTheme.BLUEBERRY -> BlueberryLightScheme
}

internal fun ColorTheme.darkScheme(): ColorScheme = when (this) {
    ColorTheme.LIME_SODA -> LimeSodaDarkScheme
    ColorTheme.BUBBLEGUM -> BubblegumDarkScheme
    ColorTheme.TANGERINE -> TangerineDarkScheme
    ColorTheme.BLUEBERRY -> BlueberryDarkScheme
}
