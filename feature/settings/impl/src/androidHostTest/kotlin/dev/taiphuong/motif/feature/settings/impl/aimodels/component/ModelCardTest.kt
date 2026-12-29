package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ModelCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<AiModelsIntent>()

    @Test
    fun `the card shows the name, the line about the model, its size and its memory`() {
        showCard(ModelItem(smallModel, ModelState.NotInstalled(), isPicked = false))

        composeRule.onNodeWithText("Small model").assertIsDisplayed()
        composeRule.onNodeWithText("Fast, for tests").assertIsDisplayed()
        composeRule.onNodeWithText("2.5 GB · needs 8 GB of memory").assertIsDisplayed()
    }

    @Test
    fun `the recommended model has its mark`() {
        showCard(ModelItem(smallModel, ModelState.NotInstalled(), isPicked = false, isRecommended = true))

        composeRule.onNodeWithText("Recommended").assertIsDisplayed()
    }

    @Test
    fun `a model that may be recommended but is not has no mark`() {
        showCard(ModelItem(smallModel, ModelState.NotInstalled(), isPicked = false, isRecommended = false))

        composeRule.onNodeWithText("Small model").assertIsDisplayed()
        composeRule.onNodeWithText("Recommended").assertDoesNotExist()
    }

    @Test
    fun `a slow model has the note and no mark`() {
        showCard(ModelItem(largeModel.copy(isSlow = true), ModelState.NotInstalled(), isPicked = false))

        composeRule.onNodeWithText("Slow on this phone").assertIsDisplayed()
        composeRule.onNodeWithText("Recommended").assertDoesNotExist()
    }

    @Test
    fun `a model that is not installed can be downloaded`() {
        showCard(ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false))
        composeRule.onNodeWithText("Not installed").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Download Large model").performClick()

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.Download(largeModel.id)), intents)
    }

    @Test
    fun `a ready model can be used`() {
        showCard(ModelItem(largeModel, ModelState.Ready, isPicked = false))
        composeRule.onNodeWithText("Ready").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Use Large model").performClick()

        assertEquals(listOf<AiModelsIntent>(AiModelsIntent.Use(largeModel.id)), intents)
    }

    @Test
    fun `the picked model is in use and has no Use button`() {
        showCard(ModelItem(smallModel, ModelState.Ready, isPicked = true))

        composeRule.onNodeWithText("In use").assertIsDisplayed()
        composeRule.onNode(hasStateDescription("In use")).assertExists()
        composeRule.onNodeWithContentDescription("Use Small model").assertDoesNotExist()
    }

    private fun showCard(item: ModelItem) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            ModelCard(item = item, canStartDownload = true, onIntent = { intents += it })
        }
    }
}
