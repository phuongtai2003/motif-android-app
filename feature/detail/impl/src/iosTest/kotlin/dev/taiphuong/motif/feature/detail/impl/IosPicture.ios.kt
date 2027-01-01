package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.math.floor

@OptIn(ExperimentalTestApi::class, ExperimentalRoborazziApi::class)
internal fun iosPicture(
    name: String,
    widthDp: Int,
    heightDp: Int,
    density: Float,
    fontScale: Float = 1f,
    stoppedAtMillis: Long? = null,
    beforePicture: SkikoComposeUiTest.() -> Unit = {},
    content: @Composable () -> Unit,
) = runSkikoComposeUiTest(Size(floor(widthDp * density), floor(heightDp * density)), Density(density, fontScale)) {
    mainClock.autoAdvance = stoppedAtMillis == null
    setContent(content)
    if (stoppedAtMillis == null) waitForIdle() else mainClock.advanceTimeBy(stoppedAtMillis)
    beforePicture()
    if (stoppedAtMillis == null) waitForIdle() else mainClock.advanceTimeBy(stoppedAtMillis)
    onAllNodes(isRoot()).onFirst().captureRoboImage(this, "$name.png")
}
