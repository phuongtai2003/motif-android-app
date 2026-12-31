package dev.taiphuong.motif.core.designsystem.settings

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsSwitchRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val changes = mutableListOf<Boolean>()

    @Test
    fun `a row that is off is one switch with its texts and a tap asks for on`() {
        show(isOn = false)

        theSwitch().assert(isSwitch).assertTextEquals("New designs", "Every night").assertIsOff().assertIsEnabled()
        theSwitch().performClick()

        assertEquals(listOf(true), changes)
    }

    @Test
    fun `a tap on a row that is on asks for off`() {
        show(isOn = true)

        theSwitch().assert(isSwitch).assertIsOn().performClick()

        assertEquals(listOf(false), changes)
    }

    @Test
    fun `a disabled row is read as disabled and a tap does nothing`() {
        show(isOn = false, isEnabled = false)

        theSwitch().assertTextEquals("New designs", "Every night").assertIsOff().assertIsNotEnabled().performClick()

        assertEquals(emptyList(), changes)
    }

    private val isSwitch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)

    private fun theSwitch() = composeRule.onNode(isToggleable())

    private fun show(isOn: Boolean, isEnabled: Boolean = true) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            SettingsSwitchRow(
                title = "New designs",
                description = "Every night",
                isOn = isOn,
                isEnabled = isEnabled,
                onChange = changes::add,
                sticker = {},
            )
        }
    }
}
