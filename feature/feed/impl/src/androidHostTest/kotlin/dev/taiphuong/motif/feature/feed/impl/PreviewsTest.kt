package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.feature.feed.impl.lastpage.LastPagePreview
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class PreviewsTest {
    @get:Rule(order = AROUND_COMPOSE_RULE)
    val emptyMainThread = EmptyMainThread()

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the preview of the feed shows its designs without Koin`() {
        composeRule.setContent { FeedPreview() }

        composeRule.onNodeWithText("Tidal Glass").assertIsDisplayed()
    }

    @Test
    fun `the preview of the last page shows its text without Koin`() {
        composeRule.setContent { LastPagePreview() }

        composeRule.onNodeWithText("More are on the way").assertIsDisplayed()
    }
}
