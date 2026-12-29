package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val WideWidth = 600.dp
private val LowHeight = 480.dp
private const val SAMPLE_PART_OF_HEIGHT = 0.28f

internal val ContentMaxWidth = 1000.dp
internal val ButtonMaxWidth = 600.dp
internal val HalvesGap = 24.dp
internal val ScreenPadding = 16.dp

internal data class StepWindow(val width: Dp, val height: Dp) {
    val isLow: Boolean get() = height < LowHeight

    val showsHalves: Boolean get() = isLow || width >= WideWidth

    val sampleHeight: Dp get() = (height * SAMPLE_PART_OF_HEIGHT).coerceIn(160.dp, 240.dp)
}
