package dev.taiphuong.motif.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.captureRoboImage

@OptIn(ExperimentalTestApi::class, ExperimentalRoborazziApi::class)
internal fun iosPicture(
    name: String,
    widthDp: Int,
    heightDp: Int,
    density: Float,
    stoppedAtMillis: Long? = null,
    content: @Composable () -> Unit,
) = runSkikoComposeUiTest(Size(widthDp * density, heightDp * density), Density(density)) {
    mainClock.autoAdvance = stoppedAtMillis == null
    setContent(content)
    if (stoppedAtMillis == null) waitForIdle() else mainClock.advanceTimeBy(stoppedAtMillis)
    onRoot().captureRoboImage(this, "$name.png")
}
