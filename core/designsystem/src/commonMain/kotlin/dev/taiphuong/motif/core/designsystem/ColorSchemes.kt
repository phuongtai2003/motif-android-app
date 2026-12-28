package dev.taiphuong.motif.core.designsystem

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.taiphuong.motif.core.model.ColorTheme

@Composable
fun ColorTheme.colorScheme(darkTheme: Boolean): ColorScheme {
    val context = LocalContext.current
    return if (darkTheme) darkScheme(context) else lightScheme(context)
}

internal fun ColorTheme.lightScheme(context: Context): ColorScheme = when (this) {
    ColorTheme.LIME_SODA -> LimeSodaLightScheme
    ColorTheme.BUBBLEGUM -> BubblegumLightScheme
    ColorTheme.TANGERINE -> TangerineLightScheme
    ColorTheme.BLUEBERRY -> BlueberryLightScheme
    ColorTheme.DYNAMIC -> dynamicLightColorScheme(context)
}

internal fun ColorTheme.darkScheme(context: Context): ColorScheme = when (this) {
    ColorTheme.LIME_SODA -> LimeSodaDarkScheme
    ColorTheme.BUBBLEGUM -> BubblegumDarkScheme
    ColorTheme.TANGERINE -> TangerineDarkScheme
    ColorTheme.BLUEBERRY -> BlueberryDarkScheme
    ColorTheme.DYNAMIC -> dynamicDarkColorScheme(context)
}
