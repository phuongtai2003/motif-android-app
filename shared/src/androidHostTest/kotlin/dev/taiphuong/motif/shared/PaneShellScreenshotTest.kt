package dev.taiphuong.motif.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PaneShellScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun largeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun largeFontDark() = capture(darkTheme = true, fontScale = 2f)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) { ShellWithStandInList() }
            }
        }
        composeRule.mainClock.advanceTimeBy(PickADesignWait.inWholeMilliseconds)
        composeRule.onRoot().captureRoboImage()
    }
}

@Composable
private fun ShellWithStandInList() {
    val backStacks = rememberBackStacks(FeedNavKey)

    MotifShell(
        navigator = rememberNavigator(backStacks),
        backStacks = backStacks,
        entryProvider = entryProvider {
            entry<FeedNavKey> { StandInList() }
            entry<LibraryNavKey> { StandInList() }
        },
    )
}

@Composable
private fun StandInList() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.secondaryContainer) {
        Text("List pane", modifier = Modifier.padding(16.dp))
    }
}
