package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.captureRoboImage

private const val DENSITY = 2f

@OptIn(ExperimentalTestApi::class, ExperimentalRoborazziApi::class)
internal fun iosPicture(
    name: String,
    look: PictureLook,
    content: @Composable () -> Unit,
) = runSkikoComposeUiTest(
    size = Size(look.widthDp * DENSITY, look.heightDp * DENSITY),
    density = Density(DENSITY, look.fontScale),
) {
    setContent(content)
    waitForIdle()
    onAllNodes(isRoot()).onFirst().captureRoboImage(this, "$name.png")
}
