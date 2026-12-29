package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SwatchButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var clicks = 0

    @Test
    fun `a selected swatch is read as selected`() {
        show(isSelected = true)

        composeRule.onNodeWithContentDescription("teal").assertIsSelected()
    }

    @Test
    fun `a tap on a swatch that is not selected calls its click`() {
        show(isSelected = false)

        composeRule.onNodeWithContentDescription("teal").assertIsNotSelected().performClick()

        assertEquals(1, clicks)
    }

    private fun show(isSelected: Boolean) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            SwatchButton(Color(0xFF2FA8A0), isSelected, description = "teal", onClick = { clicks++ })
        }
    }
}
