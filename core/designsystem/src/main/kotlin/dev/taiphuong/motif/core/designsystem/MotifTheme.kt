package dev.taiphuong.motif.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.taiphuong.motif.core.model.ColorTheme

@Composable
fun MotifTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorTheme: ColorTheme = ColorTheme.LIME_SODA,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) colorTheme.darkScheme(context) else colorTheme.lightScheme(context),
        motionScheme = MotionScheme.expressive(),
        typography = MotifTypography,
        content = content,
    )
}
