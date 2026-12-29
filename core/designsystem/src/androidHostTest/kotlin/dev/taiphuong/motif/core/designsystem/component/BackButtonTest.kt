package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a screen reader finds the button as Back, and a tap calls its click`() {
        var clicks = 0
        composeRule.setContent { BackButton(onClick = { clicks++ }) }

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, clicks)
    }
}
