package dev.taiphuong.motif.core.render.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.taiphuong.motif.core.render.readyMadeWidgetsByTheme
import dev.taiphuong.motif.core.render.recipesInRandomLooks
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val LOOKS_OF_EACH_WIDGET = 10
private val kindsWithCaptionInSmall = setOf(WidgetKind.CLOCK, WidgetKind.WEATHER, WidgetKind.COUNTDOWN)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h400dp-xhdpi")
class ReadyMadeWidgetsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `every caption of a ready-made widget fits into the small size in the looks that Feed gives it`() {
        val recipes = readyMadeWidgetsByTheme.values.flatten()
            .filter { it.blocks.widget in kindsWithCaptionInSmall }
            .flatMap { widget -> recipesInRandomLooks(List(LOOKS_OF_EACH_WIDGET) { widget }) }
        var shown by mutableStateOf(recipes.first())
        composeRule.setContent { key(shown) { SmallWidget(shown) } }

        val cutTexts = recipes.flatMap { recipe ->
            shown = recipe
            composeRule.waitForIdle()
            composeRule
                .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .filter { it.isCut() }
                .map { it.config[SemanticsProperties.Text].joinToString() }
                .map { text -> "${recipe.title}, ${recipe.tokens["font"]}, ${recipe.tokens["space"]}: $text" }
        }

        assertEquals(emptyList(), cutTexts)
    }
}

@Composable
private fun SmallWidget(recipe: Recipe) {
    CompositionLocalProvider(LocalClock provides clockAt(sampleDay)) {
        WidgetView(checkNotNull(recipe.blocks), recipe.toDesignTokens(), WidgetSize.SMALL)
    }
}
