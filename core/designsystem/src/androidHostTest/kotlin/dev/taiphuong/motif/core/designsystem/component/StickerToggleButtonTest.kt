package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StickerToggleButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val changes = mutableListOf<Boolean>()

    @Test
    fun `a toggle that is off is read with its name, as a switch, and with its state`() {
        show(isOn = false)

        toggle().assert(isSwitch).assert(hasStateDescription("Not saved")).assertIsOff()
    }

    @Test
    fun `a toggle that is on is read with its name, as a switch, and with its state`() {
        show(isOn = true)

        toggle().assert(isSwitch).assert(hasStateDescription("Saved")).assertIsOn()
    }

    @Test
    fun `a tap on a toggle that is off asks for on`() {
        show(isOn = false)

        toggle().performClick()

        assertEquals(listOf(true), changes)
    }

    @Test
    fun `a tap on a toggle that is on asks for off`() {
        show(isOn = true)

        toggle().performClick()

        assertEquals(listOf(false), changes)
    }

    @Test
    fun `a toggle is at least 48 dp to the touch`() {
        show(isOn = false)

        assertToggleIsAtLeast48Dp()
    }

    @Test
    fun `a toggle with its own colors is read as before`() {
        showWithOwnColors(isOn = true)

        toggle().assert(isSwitch).assert(hasStateDescription("Saved")).assertIsOn()
    }

    @Test
    fun `a toggle with its own colors is at least 48 dp to the touch`() {
        showWithOwnColors(isOn = false)

        assertToggleIsAtLeast48Dp()
    }

    private val isSwitch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)

    private fun toggle() = composeRule.onNodeWithContentDescription("Save")

    private fun assertToggleIsAtLeast48Dp() {
        val touchBounds = toggle().fetchSemanticsNode().touchBoundsInRoot

        val smallestTouchTarget = with(composeRule.density) { 48.dp.toPx() }
        assertTrue(touchBounds.width >= smallestTouchTarget, "$touchBounds is too narrow")
        assertTrue(touchBounds.height >= smallestTouchTarget, "$touchBounds is too low")
    }

    private fun show(isOn: Boolean) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            StickerToggleButton(
                isOn = isOn,
                onChange = changes::add,
                icon = MotifIcons.Bookmark,
                iconWhenOn = MotifIcons.BookmarkFilled,
                name = "Save",
                stateName = if (isOn) "Saved" else "Not saved",
            )
        }
    }

    private fun showWithOwnColors(isOn: Boolean) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            StickerToggleButton(
                isOn = isOn,
                onChange = changes::add,
                icon = MotifIcons.Bookmark,
                iconWhenOn = MotifIcons.BookmarkFilled,
                name = "Save",
                stateName = if (isOn) "Saved" else "Not saved",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    }
}
