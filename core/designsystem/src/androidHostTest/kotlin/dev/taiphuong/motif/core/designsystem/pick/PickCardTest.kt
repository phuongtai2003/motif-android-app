package dev.taiphuong.motif.core.designsystem.pick

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h500dp-xhdpi")
class PickCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val changes = mutableListOf<Boolean>()
    private val card
        get() = composeRule.onNodeWithText("Music")

    @Test
    fun `a picked card is a checkbox that is on, and a tap turns it off`() {
        show(isPicked = true)

        card.assert(isCheckbox).assertIsOn().performClick()

        assertEquals(listOf(false), changes)
    }

    @Test
    fun `a free card is a checkbox that is off, and a tap turns it on`() {
        show(isPicked = false)

        card.assert(isCheckbox).assertIsOff().performClick()

        assertEquals(listOf(true), changes)
    }

    @Test
    fun `a card at the maximum is read as off and takes no tap`() {
        show(isPicked = false, enabled = false)

        card.assert(isCheckbox).assertIsNotEnabled().performClick()

        assertEquals(emptyList(), changes)
    }

    @Test
    fun `a card is at least 96 x 48 dp`() {
        show(isPicked = false)

        card.assertWidthIsAtLeast(96.dp).assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun `a pick is marked by a check in the corner, not only by its color`() {
        show(isPicked = true)

        val corner = card.captureToImage().asAndroidBitmap()
        val sticker = corner.getPixel(corner.width - with(composeRule.density) { 22.dp.roundToPx() }, checkRow())
        val check = corner.getPixel(corner.width - with(composeRule.density) { 17.dp.roundToPx() }, checkRow())

        assertNotEquals(sticker, check)
    }

    private val isCheckbox = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)

    private fun checkRow(): Int = with(composeRule.density) { 17.dp.roundToPx() }

    private fun show(isPicked: Boolean, enabled: Boolean = true) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            PickCard("Music", isPicked, onPickedChange = { changes += it }, Modifier.size(104.dp, 92.dp), enabled) {}
        }
    }
}
