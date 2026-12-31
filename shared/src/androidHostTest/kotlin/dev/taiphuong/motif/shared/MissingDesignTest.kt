package dev.taiphuong.motif.shared

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.shared.start.StartScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class MissingDesignTest {
    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val lemonPress = sampleDesign(2, "Lemon Press")
    private val designs = FakeDesignRepository(listOf(tidalGlass, lemonPress))

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs)

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    @Test
    fun `a Customize whose design goes gives way to the reel, and Back shows Feed again`() {
        openCustomize()

        designs.setDesigns(listOf(lemonPress))

        assertBackFromTheReelShowsFeed()
    }

    @Test
    fun `a Customize whose design goes takes the sheet above it away too`() {
        openCustomize()
        composeRule.onNodeWithContentDescription("Add to collection").performClick()
        composeRule.onNodeWithText("New collection").assertIsDisplayed()

        designs.setDesigns(listOf(lemonPress))

        composeRule.onNodeWithText("New collection").assertDoesNotExist()
        assertBackFromTheReelShowsFeed()
    }

    private fun openCustomize() {
        composeRule.setContent {
            MotifApp(
                appearance = Appearance(),
                startScreen = StartScreen.FEED,
                hasTryAgainFailed = false,
                showDeveloperTools = false,
                onIntent = {},
            )
        }
        composeRule.onNodeWithContentDescription("Tidal Glass, card").performClick()
        composeRule.onNodeWithContentDescription("Customize").performClick()
        composeRule.onNodeWithContentDescription("Expand").assertIsDisplayed()
    }

    private fun assertBackFromTheReelShowsFeed() {
        composeRule.onNodeWithContentDescription("Expand").assertDoesNotExist()
        composeRule.onNodeWithText("This design no longer exists").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithContentDescription("Lemon Press, card").assertIsDisplayed()
        composeRule.onNodeWithText("This design no longer exists").assertDoesNotExist()
    }
}
