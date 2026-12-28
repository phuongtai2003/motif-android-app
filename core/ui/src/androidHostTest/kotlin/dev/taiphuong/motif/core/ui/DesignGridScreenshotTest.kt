package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h640dp-xxhdpi")
class DesignGridScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val cells = listOf(
        cardCell(1, "Tidal Glass", isSaved = true),
        buttonCell(2, "Lemon Press"),
        cardCell(3, "Midnight Aquarium Lounge"),
    )

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun gridLight() = capture(darkTheme = false)

    @Test
    fun gridDark() = capture(darkTheme = true)

    @Test
    fun selectedCellLight() = capture(darkTheme = false, selectedDesign = cells.first().id)

    @Test
    fun selectedCellDark() = capture(darkTheme = true, selectedDesign = cells.first().id)

    private fun capture(darkTheme: Boolean, selectedDesign: DesignId? = null) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                DesignGrid(
                    cells = cells,
                    onDesignClick = {},
                    onSavedChange = { _, _ -> },
                    onAddToCollection = {},
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .drawBehind { drawnFrame.intValue },
                    selectedDesign = selectedDesign,
                )
            }
        }
        drawSecondFrame()
        composeRule.onRoot().captureRoboImage()
    }

    private fun drawSecondFrame() {
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
    }
}
