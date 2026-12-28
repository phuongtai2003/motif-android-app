package dev.taiphuong.motif.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ICONS_PER_ROW = 10
private const val MILLIS_UNTIL_BARS_MOVED = 1_000L

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h500dp-xhdpi")
class StickerSheetScreenshotTest {
    private val icons = listOf(
        MotifIcons.Back,
        MotifIcons.Palette,
        MotifIcons.Flask,
        MotifIcons.Expand,
        MotifIcons.Collapse,
        MotifIcons.Check,
        MotifIcons.ArrowDown,
        MotifIcons.Wallpaper,
        MotifIcons.Settings,
        MotifIcons.Model,
        MotifIcons.Feed,
        MotifIcons.Library,
        MotifIcons.Bookmark,
        MotifIcons.BookmarkFilled,
        MotifIcons.AddToCollection,
        MotifIcons.Add,
        MotifIcons.More,
        MotifIcons.Lock,
        MotifIcons.LockOpen,
        MotifIcons.Shuffle,
    )

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun stickerSheetLight() = capture(darkTheme = false)

    @Test
    fun stickerSheetDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) { StickerSheet() }
        }
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_BARS_MOVED)
        composeRule.onRoot().captureRoboImage()
    }

    @Composable
    private fun StickerSheet() {
        Column(
            modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            StickerRow()
            icons.chunked(ICONS_PER_ROW).forEach { IconRow(it) }
            ToggleRow()
            MotifLoadingIndicator()
            ProgressBars()
        }
    }

    @Composable
    private fun StickerRow() {
        val colors = MaterialTheme.colorScheme
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Sticker(StickerShape.COOKIE, colors.primaryContainer, Modifier.size(64.dp))
            Sticker(StickerShape.CLOVER, colors.secondaryContainer, Modifier.size(64.dp))
            Sticker(StickerShape.BURST, colors.tertiaryContainer, Modifier.size(64.dp))
            Sticker(StickerShape.GHOST, colors.primaryContainer, Modifier.size(64.dp))
        }
    }

    @Composable
    private fun IconRow(icons: List<DrawableResource>) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            icons.forEach { icon ->
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }

    @Composable
    private fun ToggleRow() {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SaveToggle(isOn = false)
            SaveToggle(isOn = true)
        }
    }

    @Composable
    private fun SaveToggle(isOn: Boolean) {
        StickerToggleButton(
            isOn = isOn,
            onChange = {},
            icon = MotifIcons.Bookmark,
            iconWhenOn = MotifIcons.BookmarkFilled,
            name = "Save",
            stateName = if (isOn) "Saved" else "Not saved",
        )
    }

    @Composable
    private fun ProgressBars() {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            MotifProgressBar(fraction = 0.54f, isWaving = false, Modifier.fillMaxWidth())
            MotifProgressBar(fraction = 0.54f, isWaving = true, Modifier.fillMaxWidth())
            MotifBusyProgressBar(Modifier.fillMaxWidth())
        }
    }
}
