package dev.taiphuong.motif.feature.widget.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.widget.impl.addwidget.AddWidgetPreview
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class PreviewsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the preview of AddWidget shows the countdown form without Koin`() {
        composeRule.setContent { AddWidgetPreview() }

        composeRule.onNodeWithText("Add to home screen").assertIsDisplayed()
        composeRule.onNodeWithText("Sunday, 20 June 2027").assertIsDisplayed()
    }
}
