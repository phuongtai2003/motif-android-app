package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.model.ColorTheme

@Composable
fun MotifTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorTheme: ColorTheme = ColorTheme.LIME_SODA,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = colorTheme.colorScheme(darkTheme),
        motionScheme = MotionScheme.expressive(),
        typography = motifTypography(),
        content = content,
    )
}
