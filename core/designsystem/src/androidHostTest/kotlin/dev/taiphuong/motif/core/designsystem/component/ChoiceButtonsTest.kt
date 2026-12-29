package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class ChoiceButtonsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val labels = listOf("Phone", "Foldable", "Tablet")
    private val selections = mutableStateListOf<Int>()
    private var selectedIndex by mutableIntStateOf(1)
    private var checkColor = Color.Unspecified

    @Test
    fun `each choice is a radio button, and only the selected one is read as selected`() {
        show()

        labels.forEach { composeRule.onNodeWithText(it).assert(isRadioButton) }
        composeRule.onNodeWithText("Phone").assertIsNotSelected()
        composeRule.onNodeWithText("Foldable").assertIsSelected()
        composeRule.onNodeWithText("Tablet").assertIsNotSelected()
    }

    @Test
    fun `a tap on a choice sends its index`() {
        show()

        composeRule.onNodeWithText("Tablet").performClick()

        assertEquals(listOf(2), selections.toList())
    }

    @Test
    fun `disabled choices are read as disabled, and a tap selects nothing`() {
        show(enabled = false)

        labels.forEach { composeRule.onNodeWithText(it).assertIsNotEnabled() }
        composeRule.onNodeWithText("Tablet").performClick()

        assertTrue(selections.isEmpty())
    }

    @Test
    fun `only the selected choice shows a check icon before its label`() {
        show()

        assertTrue(hasCheckIcon("Foldable"))
        assertFalse(hasCheckIcon("Phone"))

        selectedIndex = 0

        assertTrue(hasCheckIcon("Phone"))
        assertFalse(hasCheckIcon("Foldable"))
    }

    private val isRadioButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

    private fun hasCheckIcon(label: String): Boolean {
        val button = composeRule.onNodeWithText(label)
        val buttonLeft = button.fetchSemanticsNode().boundsInRoot.left
        val labelLeft = composeRule.onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        val pixels = button.captureToImage().toPixelMap()
        val widthBeforeLabel = (labelLeft - buttonLeft).toInt()
        return (0..<widthBeforeLabel).any { x -> pixels[x, pixels.height / 2] == checkColor }
    }

    private fun show(enabled: Boolean = true) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            checkColor = MaterialTheme.colorScheme.onPrimary
            ChoiceButtons(labels, selectedIndex, onSelect = selections::add, Modifier.width(328.dp), enabled)
        }
    }
}
