package dev.taiphuong.motif.feature.practice.impl

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onRoot
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.robolectric.RuntimeEnvironment

internal typealias ActivityComposeRule =
    AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>

private const val DENSITY_OF_MDPI = 160

internal fun PracticeLook.applyToPhone() {
    val dpi = (density * DENSITY_OF_MDPI).toInt()
    RuntimeEnvironment.setQualifiers("w${widthDp}dp-h${heightDp}dp-${dpi}dpi")
    RuntimeEnvironment.setFontScale(fontScale)
}

internal fun ActivityComposeRule.openKeyboard(heightDp: Int, statusBarDp: Int = 0) =
    changeKeyboard(heightDp, isOpen = true, statusBarDp)

internal fun ActivityComposeRule.closeKeyboard() = changeKeyboard(heightDp = 0, isOpen = false)

private fun ActivityComposeRule.changeKeyboard(heightDp: Int, isOpen: Boolean, statusBarDp: Int = 0) {
    val type = WindowInsetsCompat.Type.ime()
    val keyboard = Insets.of(0, 0, 0, (heightDp * density.density).toInt())
    val statusBar = Insets.of(0, (statusBarDp * density.density).toInt(), 0, 0)
    val insets = WindowInsetsCompat.Builder()
        .setInsets(type, keyboard)
        .setVisible(type, isOpen)
        .setInsets(WindowInsetsCompat.Type.statusBars(), statusBar)
        .build()
    runOnUiThread { ViewCompat.dispatchApplyWindowInsets(activity.window.decorView, insets) }
}

internal fun ActivityComposeRule.capture(picture: PracticePictureCase) {
    mainClock.autoAdvance = false
    setContent { PracticePicture(picture.state.state, picture.look.isDark) }
    if (picture.state.isKeyboardOpen) openKeyboard(picture.look.keyboardDp)
    mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
    onRoot().captureRoboImage("src/screenshots/androidHostTest/${picture.name}.png")
}
