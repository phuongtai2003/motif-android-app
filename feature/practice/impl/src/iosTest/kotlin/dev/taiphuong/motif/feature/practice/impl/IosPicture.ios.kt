package dev.taiphuong.motif.feature.practice.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalPlatformWindowInsets
import androidx.compose.ui.platform.PlatformInsets
import androidx.compose.ui.platform.PlatformWindowInsets
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.captureRoboImage

@OptIn(ExperimentalTestApi::class, ExperimentalRoborazziApi::class)
internal fun iosPicture(picture: PracticePictureCase) {
    val look = picture.look
    val keyboardHeight = if (picture.state.isKeyboardOpen) (look.keyboardDp * look.density).toInt() else 0
    runSkikoComposeUiTest(
        size = Size(look.widthDp * look.density, look.heightDp * look.density),
        density = Density(look.density, look.fontScale),
    ) {
        mainClock.autoAdvance = false
        setContent { WithKeyboard(keyboardHeight) { PracticePicture(picture.state.state, look.isDark) } }
        mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
        onRoot().captureRoboImage(this, "${picture.name}.png")
    }
}

@OptIn(InternalComposeUiApi::class)
@Composable
private fun WithKeyboard(height: Int, content: @Composable () -> Unit) {
    val insets = object : PlatformWindowInsets {
        override val ime = PlatformInsets(bottom = height)
    }
    CompositionLocalProvider(LocalPlatformWindowInsets provides insets, content = content)
}
