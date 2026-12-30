package dev.taiphuong.motif.core.render

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.RawRecipe
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.softenAccentBehindText
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-mdpi")
class CreatedDesignContrastTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the title of a glass card is easy to read on what is drawn behind it`() {
        val glass = mapOf("surfaceAlpha" to TokenValue.Number(14), "blur" to TokenValue.Number(24))
        val recipe = checkedReply(
            "sampler_01",
            "bg" to "#0E2A33",
            "surface" to "#FFFFFF",
            "primary" to "#2EC4B6",
            "accent" to "#FF9F1C",
            "text" to "#FFFFFF",
            planned = glass,
        )
        var shown by mutableStateOf(recipe)
        composeRule.setContent { LiveDesign(shown, DpSize(360.dp, 450.dp)) }
        val title = composeRule.onNodeWithText(recipe.slots.getValue("title"), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        shown = recipe.copy(slots = recipe.slots + ("title" to " "))
        composeRule.waitForIdle()

        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        val text = recipe.toDesignTokens().text
        val worst = (title.left.value.toInt()..title.right.value.toInt()).minOf { x ->
            contrast(text, pixels[x, ((title.top + title.bottom) / 2).value.toInt()])
        }

        assertTrue(worst >= 4.5, "$worst to 1 at the worst place of the title")
    }

    private fun checkedReply(
        template: String,
        vararg colors: Pair<String, String>,
        planned: Map<String, TokenValue> = emptyMap(),
    ): Recipe {
        val defaults = templateFiles.single { it.id == template }.defaults
        val manifest = TemplateManifest(
            id = template,
            type = ComponentType.CARD,
            component = template,
            styles = emptyList(),
            slots = defaults.slots.mapValues { SlotSpec(maxLength = 64, default = it.value) },
            tokens = defaults.tokens + planned,
            prompt = "",
            responsivePrompt = "",
            vaguePrompt = "",
        )
        val raw = RawRecipe(template, "Tidal Glass", defaults.slots, mapOf(*colors), emptyList())
        val checked = assertIs<ValidationResult.Valid>(validateRecipe(raw, listOf(manifest))).recipe.resolved(manifest)
        return checked.copy(tokens = softenAccentBehindText(checked.tokens))
    }

    private fun contrast(first: Color, second: Color): Double {
        val (dark, light) = listOf(first.luminance(), second.luminance()).sorted()
        return (light + 0.05) / (dark + 0.05)
    }
}
