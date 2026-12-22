package dev.taiphuong.motif.core.render

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.templates.musicCard03PreviewRecipe
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DesignFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a design is scaled by the side that has the least room`() {
        assertEquals(350f / 740f, fitScale(328f, 350f, 360f, 740f))
        assertEquals(328f / 1280f, fitScale(328f, 350f, 1280f, 800f))
    }

    @Test
    fun `a design is never drawn larger than its real size`() {
        assertEquals(1f, fitScale(1000f, 1000f, 360f, 740f))
    }

    @Test
    fun `a design in a box of half its size is drawn at half its size and still reacts to touch`() {
        composeRule.setContent {
            DesignFrame(
                recipe = musicCard03PreviewRecipe,
                width = 360.dp,
                height = 740.dp,
                highlightedToken = null,
                modifier = Modifier.size(180.dp, 370.dp).testTag("box"),
            )
        }

        val box = composeRule.onNodeWithTag("box").fetchSemanticsNode().boundsInRoot
        val play = composeRule.onNodeWithContentDescription("Play").fetchSemanticsNode().boundsInRoot
        val halfOfPlayButton = with(composeRule.density) { 28.dp.toPx() }
        assertTrue(play.left >= box.left && play.right <= box.right, "$play is not inside $box")
        assertTrue(play.top >= box.top && play.bottom <= box.bottom, "$play is not inside $box")
        assertEquals(halfOfPlayButton, play.width, absoluteTolerance = 1f)
        assertEquals(halfOfPlayButton, play.height, absoluteTolerance = 1f)

        composeRule.onNodeWithContentDescription("Play").performClick()

        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()
    }
}
