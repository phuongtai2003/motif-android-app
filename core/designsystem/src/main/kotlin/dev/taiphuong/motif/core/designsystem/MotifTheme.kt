package dev.taiphuong.motif.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** App theme. Screens read colors from `MaterialTheme.colorScheme`. */
@Composable
fun MotifTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorTheme: MotifColorTheme = if (darkTheme) MotifColorThemes.dark.first() else MotifColorThemes.light.first(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorTheme.toColorScheme(darkTheme),
        content = content,
    )
}

private fun MotifColorTheme.toColorScheme(darkTheme: Boolean): ColorScheme {
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        background = background,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = surface,
        onSurfaceVariant = mutedText,
        outline = outline,
        outlineVariant = outline,
    )
}
