package dev.taiphuong.motif.feature.feed.impl.lastpage

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class LastPageContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the title has the actions of the page, and each button is an element of its own`() {
        val previous = CustomAccessibilityAction("Previous design") { true }
        composeRule.setContent {
            MotifTheme(darkTheme = false) { LastPageContent(outOfMemory, onIntent = {}, listOf(previous)) }
        }

        val title = composeRule.onNodeWithText("That was the last one", useUnmergedTree = true).fetchSemanticsNode()
        val buttons = composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true).fetchSemanticsNodes()

        assertEquals(listOf(previous), title.config[SemanticsActions.CustomActions])
        listOf("Load more", "Quick mix").forEach { composeRule.onNodeWithText(it).assertHasClickAction() }
        assertTrue(buttons.flatMap { it.ancestors() }.none { it.config.isMergingSemanticsOfDescendants })
    }

    @Test
    fun `the line of a stopped page says how much the picked model makes`() {
        var canArrange by mutableStateOf(false)
        composeRule.setContent {
            val state = LastPageUiState(hasModel = true, canArrange = canArrange, loadMore = LoadMoreState.Paused)
            MotifTheme(darkTheme = false) { LastPageContent(state, onIntent = {}) }
        }
        composeRule.onNodeWithText("some of them written by the model", substring = true).assertExists()

        canArrange = true

        composeRule.onNodeWithText("lets the model make 20 new designs, one by one", substring = true).assertExists()
    }

    private fun SemanticsNode.ancestors(): List<SemanticsNode> = generateSequence(parent) { it.parent }.toList()
}
