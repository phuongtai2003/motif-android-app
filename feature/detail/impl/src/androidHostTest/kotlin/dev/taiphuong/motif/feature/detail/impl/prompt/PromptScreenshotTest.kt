package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.feature.detail.impl.brothBuddyComposeState
import dev.taiphuong.motif.feature.detail.impl.brothBuddySwiftUiState
import dev.taiphuong.motif.feature.detail.impl.brothBuddyVagueState
import dev.taiphuong.motif.feature.detail.impl.ringRingVagueState
import dev.taiphuong.motif.feature.detail.impl.widgetState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class PromptScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun promptLight() = capture(darkTheme = false)

    @Test
    fun promptDark() = capture(darkTheme = true)

    @Test
    fun vagueLight() = capture(darkTheme = false, sheetStateOf(brothBuddyVagueState))

    @Test
    fun vagueDark() = capture(darkTheme = true, sheetStateOf(brothBuddyVagueState))

    @Test
    @Config(qualifiers = "w412dp-h1500dp-xhdpi", fontScale = 2f)
    fun vagueLargeFont() = capture(darkTheme = false, sheetStateOf(brothBuddyVagueState))

    @Test
    fun vagueButton() = capture(darkTheme = false, sheetStateOf(ringRingVagueState))

    @Test
    fun composeLight() = capture(darkTheme = false, sheetStateOf(brothBuddyComposeState))

    @Test
    fun composeDark() = capture(darkTheme = true, sheetStateOf(brothBuddyComposeState))

    @Test
    @Config(qualifiers = "w412dp-h1500dp-xhdpi", fontScale = 2f)
    fun composeLargeFont() = capture(darkTheme = false, sheetStateOf(brothBuddyComposeState))

    @Test
    fun swiftUiLight() = capture(darkTheme = false, sheetStateOf(brothBuddySwiftUiState))

    @Test
    fun swiftUiDark() = capture(darkTheme = true, sheetStateOf(brothBuddySwiftUiState))

    @Test
    @Config(qualifiers = "w412dp-h1500dp-xhdpi", fontScale = 2f)
    fun swiftUiLargeFont() = capture(darkTheme = false, sheetStateOf(brothBuddySwiftUiState))

    @Test
    fun widgetLight() = capture(darkTheme = false, sheetStateOf(widgetState))

    @Test
    fun widgetDark() = capture(darkTheme = true, sheetStateOf(widgetState))

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent { PromptPicture(darkTheme) }
        composeRule.onRoot().captureRoboImage()
    }

    private fun capture(darkTheme: Boolean, state: PromptUiState) {
        composeRule.setContent { PromptPicture(darkTheme, state) }
        composeRule.onRoot().captureRoboImage()
    }
}
