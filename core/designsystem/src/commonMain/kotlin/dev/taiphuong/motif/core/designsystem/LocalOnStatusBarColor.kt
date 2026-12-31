package dev.taiphuong.motif.core.designsystem

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalOnStatusBarColor: ProvidableCompositionLocal<(Color?) -> Unit> = staticCompositionLocalOf { {} }
