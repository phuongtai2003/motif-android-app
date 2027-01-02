package dev.taiphuong.motif.feature.widget.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.widget.impl.addwidget.AddWeatherWidgetPreview
import dev.taiphuong.motif.feature.widget.impl.addwidget.AddWidgetPreview
import dev.taiphuong.motif.feature.widget.impl.designoftheday.DesignOfTheDayPreview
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

    @Test
    fun `the preview of AddWidget for weather shows the chosen city without Koin`() {
        composeRule.setContent { AddWeatherWidgetPreview() }

        composeRule.onNodeWithText("City").assertIsDisplayed()
        composeRule.onNodeWithText("Weather data by Open-Meteo.com").assertIsDisplayed()
    }

    @Test
    fun `the preview of DesignOfTheDay shows the sheet without Koin`() {
        composeRule.setContent { DesignOfTheDayPreview() }

        composeRule.onNodeWithText("Design of the day").assertIsDisplayed()
        composeRule.onNodeWithText("Add to home screen").assertIsDisplayed()
    }
}
