package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DisplayOnlyTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val buttonFocus = FocusRequester()
    private lateinit var inputModeManager: InputModeManager
    private var buttonIsFocused = false
    private val clicks = mutableListOf<String>()

    @Before
    fun showButtonInsideClickableParent() {
        composeRule.setContent {
            inputModeManager = LocalInputModeManager.current
            Box(Modifier.size(200.dp).testTag("parent").clickable { clicks += "parent" }) {
                DisplayOnly {
                    ButtonInsideFocusGroup()
                }
            }
        }
    }

    @Test
    fun `a tap on the button clicks the parent and not the button`() {
        composeRule.onNodeWithTag("parent").performClick()

        assertEquals(listOf("parent"), clicks)
    }

    @Test
    fun `a screen reader does not find the button`() {
        composeRule.onNodeWithText("Play").assertDoesNotExist()
    }

    @Test
    fun `the button does not take the focus`() {
        composeRule.runOnIdle {
            inputModeManager.requestInputMode(InputMode.Keyboard)
            buttonFocus.requestFocus()
        }

        composeRule.runOnIdle { assertFalse(buttonIsFocused) }
    }

    @Composable
    private fun ButtonInsideFocusGroup() {
        Box(Modifier.focusGroup()) {
            Button(
                onClick = { clicks += "button" },
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(buttonFocus)
                    .onFocusChanged { buttonIsFocused = it.isFocused },
            ) {
                Text("Play")
            }
        }
    }
}
