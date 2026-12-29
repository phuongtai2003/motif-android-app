package dev.taiphuong.motif.feature.benchmark.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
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
    fun `the preview of the model benchmark shows its run without Koin`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { BenchmarkPreview() }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithText("Loaded in 8.1 s on CPU").assertIsDisplayed()
    }
}
