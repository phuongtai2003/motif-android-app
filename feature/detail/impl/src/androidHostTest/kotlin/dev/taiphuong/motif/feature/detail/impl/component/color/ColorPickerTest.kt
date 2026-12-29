package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.feature.detail.impl.DetailIntent
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailUiState
import dev.taiphuong.motif.feature.detail.impl.component.panel.ControlPanels
import dev.taiphuong.motif.feature.detail.impl.distinctColors
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAMES_UNTIL_OPEN = 60
private val PortraitPanelsHeight = 400.dp

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class ColorPickerTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var recipe by mutableStateOf(sampleDesign(1, "Tidal Glass").recipe.resolved(musicCard03))
    private val swatches = recipe.distinctColors()
    private var openColor by mutableStateOf<OpenColor?>(null)
    private var panelsHeight by mutableStateOf(Dp.Unspecified)
    private val sentColors = mutableListOf<Pair<String, String>>()

    @Before
    fun showPanels() {
        composeRule.setContent {
            MotifTheme {
                Column(Modifier.height(panelsHeight).verticalScroll(rememberScrollState())) {
                    ControlPanels(
                        state = DetailUiState(recipe = recipe, manifest = musicCard03, swatches = swatches),
                        openColor = openColor,
                        onOpenColorChange = { openColor = it(openColor) },
                        onIntent = ::apply,
                    )
                }
            }
        }
    }

    @Test
    fun `a tap on a color row opens its picker and closes the one that was open`() {
        composeRule.onNode(hexField).assertDoesNotExist()

        composeRule.onNodeWithText("Primary").performClick()
        composeRule.onNode(hexField).assertTextContains("#2FA8A0")

        composeRule.onNodeWithText("Accent").performScrollTo().performClick()
        composeRule.onNode(hexField).assertTextContains("#F2C38B")

        composeRule.onNodeWithText("Accent").performScrollTo().performClick()
        composeRule.onNode(hexField).assertDoesNotExist()
        assertEquals(emptyList(), sentColors)
    }

    @Test
    @Config(qualifiers = "ar-rEG")
    fun `the values have the digits of the phone`() {
        composeRule.onNodeWithText("٢٤ dp", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("١٤%", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `the picker shows the hex field, the sliders and the swatches in this order inside the Colors card`() {
        open("Primary")

        val picker = listOf(
            composeRule.onNode(hexField),
            slider("Hue"),
            slider("Saturation"),
            slider("Brightness"),
            composeRule.onNodeWithText("From this design"),
            swatch("teal, #2FA8A0"),
        )
        val tops = (picker + composeRule.onNodeWithText("Shape")).map { it.fetchSemanticsNode().positionInRoot.y }

        assertEquals(tops.sorted().distinct(), tops)
    }

    @Test
    fun `a screen reader hears the label and the value of each color slider`() {
        open("Primary")

        listOf("Hue, 176°", "Saturation, 72%", "Brightness, 66%").forEach {
            composeRule.onNodeWithContentDescription(it).assertExists()
        }
    }

    @Test
    fun `moving Brightness sends the new color and the hex field shows it without taking the focus`() {
        open("Primary")

        moveSlider("Brightness", 100f)

        val (name, hex) = sentColors.single()
        assertEquals("primary", name)
        assertEquals(1f, hexToHsv(hex).brightness)
        composeRule.onNode(hexField).assertTextContains(hex).assertIsNotFocused()
    }

    @Test
    fun `moving Hue sends the new color and the hex field shows it`() {
        open("Primary")

        moveSlider("Hue", 300f)

        val (name, hex) = sentColors.single()
        assertEquals("primary", name)
        assertEquals(300f, hexToHsv(hex).hue, absoluteTolerance = 1f)
        composeRule.onNode(hexField).assertTextContains(hex)
    }

    @Test
    fun `the other sliders stay when the color turns gray or black`() {
        open("Primary")
        val hue = position("Hue")
        val saturation = position("Saturation")
        assertNotEquals(0f, hue)

        moveSlider("Brightness", 0f)
        assertEquals("#000000", sentColors.last().second)
        assertEquals(hue, position("Hue"))
        assertEquals(saturation, position("Saturation"))

        moveSlider("Brightness", 60f)
        moveSlider("Saturation", 0f)
        assertEquals("#999999", sentColors.last().second)
        assertEquals(hue, position("Hue"))
        assertEquals(60f, position("Brightness"))

        moveSlider("Saturation", 50f)
        assertEquals(hue, hexToHsv(sentColors.last().second).hue, absoluteTolerance = 1f)
    }

    @Test
    fun `a valid hex value is sent in capitals and moves the sliders, and the typed text stays`() {
        open("Primary")

        composeRule.onNode(hexField).performTextReplacement("#00ff00")

        assertEquals(listOf("primary" to "#00FF00"), sentColors)
        assertEquals(120f, position("Hue"))
        assertEquals(100f, position("Saturation"))
        assertEquals(100f, position("Brightness"))
        composeRule.onNode(hexField).assertTextContains("#00ff00")
    }

    @Test
    fun `a tap on a swatch sends its color, selects it, and the hex field and the sliders follow`() {
        open("Primary")
        swatch("teal, #2FA8A0").assertIsSelected()

        swatch("soft orange, #F2C38B").performScrollTo().performClick()

        assertEquals(listOf("primary" to "#F2C38B"), sentColors)
        swatch("soft orange, #F2C38B").assertIsSelected()
        swatch("teal, #2FA8A0").assertIsNotSelected()
        composeRule.onNode(hexField).assertTextContains("#F2C38B").assertIsNotFocused()
        assertEquals(95f, position("Brightness"))
    }

    @Test
    fun `a text that is not a hex color sends nothing and is marked as wrong until it is right`() {
        open("Primary")
        val hue = position("Hue")

        composeRule.onNode(hexField).performTextReplacement("#12G")

        composeRule.onNodeWithText("Use #RRGGBB", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertEquals(emptyList(), sentColors)
        assertEquals(hue, position("Hue"))

        composeRule.onNode(hexField).performTextReplacement("#123456")

        composeRule.onNodeWithText("Use #RRGGBB", useUnmergedTree = true).assertDoesNotExist()
        assertEquals(listOf("primary" to "#123456"), sentColors)
    }

    @Test
    fun `an open picker shows the color that the recipe gets from outside`() {
        open("Primary")

        recipe = recipe.copy(tokens = recipe.tokens + ("primary" to TokenValue.Color("#00FF00")))

        composeRule.onNode(hexField).assertTextContains("#00FF00")
        assertEquals(120f, position("Hue"))
        assertEquals(100f, position("Saturation"))
        assertEquals(100f, position("Brightness"))
        assertEquals(emptyList(), sentColors)
    }

    @Test
    fun `two changes of the hex text in one frame keep the last text`() {
        open("Primary")
        val setText = composeRule.onNode(hexField).fetchSemanticsNode().config[SemanticsActions.SetText].action

        composeRule.runOnUiThread {
            setText?.invoke(AnnotatedString("#123456"))
            setText?.invoke(AnnotatedString("#12345"))
        }

        composeRule.onNode(hexField).assertTextContains("#12345")
        assertEquals(listOf("primary" to "#123456"), sentColors)
    }

    @Test
    fun `a color row opens with the spring of the theme, which goes a little too far and comes back`() {
        val positions = whilePrimaryOpens { top("Accent") }

        assertTrue(positions.first() < positions.last())
        assertTrue(positions.max() > positions.last())
    }

    @Test
    fun `the arrow of a color row points down, and turns until it points up while the row opens`() {
        val closed = arrowTipBelowCenter("Primary")

        val turning = whilePrimaryOpens { arrowTipBelowCenter("Primary") }

        val open = turning.last()
        assertTrue(closed > 0 && open < 0)
        assertTrue(turning.any { it != closed && it != open })
    }

    @Test
    fun `the heading of a row that opens is whole and visible after the open row above it closed`() {
        panelsHeight = PortraitPanelsHeight
        open("Background")
        composeRule.onNodeWithText("Accent").performScrollTo()

        open("Surface")

        val heading = composeRule.onNodeWithText("Surface").assertIsDisplayed().fetchSemanticsNode()
        assertEquals(heading.size.height.toFloat(), heading.boundsInRoot.height)
    }

    @Test
    fun `a heading that is in view stays where it is when its row opens and no row above it closes`() {
        panelsHeight = PortraitPanelsHeight
        composeRule.onNodeWithText("Surface").performScrollTo()
        val closedTop = top("Surface")

        open("Surface")

        assertEquals(closedTop, top("Surface"))
    }

    private fun <T> whilePrimaryOpens(measure: () -> T): List<T> {
        composeRule.mainClock.autoAdvance = false
        openColor = OpenColor("primary", "#2FA8A0")
        return List(FRAMES_UNTIL_OPEN) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            measure()
        }
    }

    private val hexField = hasSetTextAction() and hasText("Hex")

    private fun apply(action: DetailIntent) {
        val (name, value) = action as SetToken
        sentColors += name to (value as TokenValue.Color).hex
        recipe = recipe.copy(tokens = recipe.tokens + (name to value))
    }

    private fun open(label: String) {
        composeRule.onNodeWithText(label).performClick()
        composeRule.waitForIdle()
    }

    private fun swatch(description: String) = composeRule.onNodeWithContentDescription(description)

    private fun slider(label: String) = composeRule.onNode(hasContentDescription("$label, ", substring = true))

    private fun moveSlider(label: String, position: Float) {
        slider(label).performSemanticsAction(SemanticsActions.SetProgress) { it(position) }
        composeRule.waitForIdle()
    }

    private fun top(label: String): Float =
        composeRule.onNodeWithText(label).fetchSemanticsNode().boundsInRoot.top

    private fun arrowTipBelowCenter(label: String): Double {
        val row = composeRule.onNodeWithText(label).captureToImage().toPixelMap()
        val arrowCenter = row.width - with(composeRule.density) { 12.dp.roundToPx() }
        val background = row[row.width - 1, 0]
        val arrowPixels = (0..<row.height).filter { y -> row[arrowCenter, y] != background }
        return arrowPixels.average() - row.height / 2
    }

    private fun position(label: String): Float =
        slider(label).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
}
