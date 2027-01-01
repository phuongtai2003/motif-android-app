package dev.taiphuong.motif.feature.detail.impl

import android.content.ClipboardManager
import android.os.Looper
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.rememberLifecycleOwner
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.PromptSegment
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.domain.design.usecase.ShuffleDesign
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.remix.RemixDesign
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.AddToCollection
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.CancelRemix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.OpenAiModels
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Remix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLook
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLooksLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetPanelLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTemplateLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTokenLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ShowVersion
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Shuffle
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ToggleSave
import dev.taiphuong.motif.feature.detail.impl.component.panel.BlocksPanel
import dev.taiphuong.motif.feature.detail.impl.component.prompt.phraseBoxes
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

private const val FRAMES_INTO_ANIMATION = 8
private const val CUTOUT_WIDTH = 100
private const val HALF_OPEN_WINDOW = "w701dp-h841dp-xhdpi"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DetailScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var state by mutableStateOf(DetailUiState())
    private val intents = mutableListOf<DetailIntent>()
    private var backTaps = 0
    private var backsOutsideDetail = 0
    private var timesLeft = 0
    private lateinit var colors: ColorScheme
    private val engine = FakeModelEngine()

    @Test
    fun `the design is drawn with its texts and its play button toggles`() {
        show(musicCard())

        composeRule.onNodeWithText("Tidal Glass").assertIsDisplayed()
        composeRule.onNodeWithText("Slow Harbor").assertIsDisplayed()
        composeRule.onNodeWithText("Evening Mix").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Play").performClick()

        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    @Test
    fun `a sampler_01 design shows its texts and its button can be checked`() {
        showRecipe(
            "sampler_01",
            mapOf(
                "title" to "Weekend Plans",
                "body" to "Two bikes and a ferry.",
                "action" to "Count me in",
            ),
        )

        composeRule.onNodeWithText("Weekend Plans").assertIsDisplayed()
        composeRule.onNodeWithText("Two bikes and a ferry.").assertIsDisplayed()

        composeRule.onNodeWithText("Count me in").assertIsOff().performClick().assertIsOn()
    }

    @Test
    fun `a cta_button_01 design shows both labels as buttons`() {
        showRecipe("cta_button_01", mapOf("label" to "Get started", "secondary" to "Maybe later"))

        composeRule.onNodeWithText("Get started").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithText("Maybe later").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    fun `without a design the not found text is shown and no design`() {
        show(DetailUiState(isLoading = false))

        composeRule.onNodeWithText("This design no longer exists").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    @Test
    fun `Detail leaves without a not found text when its design is gone before it opens`() {
        showWithViewModel(FakeDesignRepository(emptyList()))
        composeRule.waitForIdle()

        assertEquals(1, timesLeft)
        composeRule.onNodeWithText("This design no longer exists").assertDoesNotExist()
    }

    @Test
    fun `Detail leaves without a not found text when its design goes while it is open`() {
        val designs = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass")))
        showWithViewModel(designs)
        composeRule.waitForIdle()
        assertEquals(0, timesLeft)

        designs.setDesigns(emptyList())
        composeRule.waitForIdle()

        assertEquals(1, timesLeft)
        composeRule.onNodeWithText("This design no longer exists").assertDoesNotExist()
    }

    @Test
    fun `the not found text stands on an opaque card under a sticker`() {
        show(DetailUiState(isLoading = false))
        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        val text = bounds(hasText("This design no longer exists"))

        assertEquals(colors.surfaceContainer, pixels.colorLeftOf(text, distance = 8.dp))
        assertEquals(colors.primaryContainer, pixels.colorAbove(text, distance = 64.dp))
    }

    @Test
    fun `the top bar has Back, the title, Save, Add to collection and Expand in this order above the design`() {
        show(musicCard())
        val bar = listOf(hasContentDescription("Back"), title, save, addToCollection, hasContentDescription("Expand"))

        bar.forEach {
            composeRule.onNode(it).assertIsDisplayed()
            assertTrue(bounds(it).bottom <= bounds(hasText("Phone")).top)
        }
        bar.zipWithNext { first, second -> assertTrue(bounds(first).right <= bounds(second).left) }
    }

    @Test
    fun `Save is a switch with its state, and a tap on it asks to save`() {
        show(musicCard())
        composeRule.onNode(save).assertIsOff().assert(hasStateDescription("Not saved")).performClick()

        state = state.copy(design = state.design?.copy(isSaved = true))
        composeRule.onNode(save).assertIsOn().assert(hasStateDescription("Saved")).performClick()

        assertEquals(listOf<DetailIntent>(ToggleSave, ToggleSave), intents)
    }

    @Test
    fun `a tap on Add to collection asks for the sheet`() {
        show(musicCard())

        composeRule.onNode(addToCollection).performClick()

        assertEquals(listOf<DetailIntent>(AddToCollection), intents)
    }

    @Test
    fun `Save on a saved design in a collection asks first, and only Remove takes the mark away`() {
        show(musicCardInOneCollection())

        composeRule.onNode(save).performClick()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(emptyList(), intents)

        composeRule.onNode(save).performClick()
        composeRule.onNodeWithText("It also leaves its collection.").assertIsDisplayed()
        composeRule.onNodeWithText("Remove").performClick()

        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf<DetailIntent>(ToggleSave), intents)
    }

    @Test
    fun `Save on a changed design in a collection saves without a question`() {
        show(musicCardInOneCollection().withToken("radius", TokenValue.Number(31)))

        composeRule.onNode(save).assertIsOff().performClick()

        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf<DetailIntent>(ToggleSave), intents)
    }

    @Test
    fun `the open question stays when the screen is made again`() {
        state = musicCardInOneCollection()
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme { Content(state) }
        }
        composeRule.onNode(save).performClick()

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNode(isDialog()).assertIsDisplayed()
    }

    @Test
    fun `each message shows in a snackbar in place of the one before`() {
        val designs = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass")))
        val viewModel = showWithViewModel(designs)
        val texts = mapOf(
            DetailMessage.SAVED to "Saved",
            DetailMessage.SAVED_AS_NEW to "Saved as a new design",
            DetailMessage.REMOVED_FROM_SAVED to "Removed from saved",
            DetailMessage.COULD_NOT_SAVE to "Couldn't save",
            DetailMessage.EVERYTHING_LOCKED to "Everything is locked",
        )
        val causes = mapOf<DetailMessage, () -> Unit>(
            DetailMessage.SAVED to { viewModel.onIntent(ToggleSave) },
            DetailMessage.SAVED_AS_NEW to {
                viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
                viewModel.onIntent(ToggleSave)
            },
            DetailMessage.REMOVED_FROM_SAVED to { viewModel.onIntent(ToggleSave) },
            DetailMessage.COULD_NOT_SAVE to {
                designs.failsWrites = true
                viewModel.onIntent(ToggleSave)
            },
            DetailMessage.EVERYTHING_LOCKED to {
                TokenPanel.entries.forEach { viewModel.onIntent(SetPanelLocked(it, isLocked = true)) }
                viewModel.onIntent(Shuffle)
            },
        )

        DetailMessage.entries.forEach { message ->
            composeRule.runOnUiThread(causes.getValue(message))

            composeRule.onNodeWithText(texts.getValue(message)).assertIsDisplayed()
            (texts - message).values.forEach { composeRule.onNodeWithText(it).assertDoesNotExist() }
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `on a narrow phone the top bar cuts nothing`() = assertTopBarIsNotCut()

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `on a narrow phone the top bar cuts nothing at the largest font size`() {
        RuntimeEnvironment.setFontScale(2f)
        assertTopBarIsNotCut()
    }

    private fun assertTopBarIsNotCut() {
        val longTitle = hasText("Sunday Market")
        show(musicCard().copy(design = sampleDesign(1, "Sunday Market")))

        val layout = textLayout(longTitle)
        val barHeight = with(composeRule.density) { TopAppBarDefaults.TopAppBarExpandedHeight.toPx() }
        assertTrue(layout.size.height <= barHeight, "The title is ${layout.size.height} px high in $barHeight px")
        assertFalse(layout.didOverflowHeight || layout.breaksInsideWord())
        assertTrue(bounds(longTitle).right <= bounds(save).left)
        assertTrue(bounds(hasContentDescription("Expand")).right <= screen().right)
    }

    @Test
    fun `a tap on Back goes back`() {
        showWithViewModel()

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForIdle()

        assertEquals(1, backTaps)
    }

    @Test
    @Config(qualifiers = "w344dp-h900dp-xhdpi")
    fun `in a narrow pane there is Back too, and all four buttons have 48 dp each`() {
        val back = hasContentDescription("Back")
        show(musicCard())

        composeRule.onNode(back).assertIsDisplayed()
        composeRule.onNode(save).assertIsDisplayed()
        composeRule.onNode(addToCollection).assertIsDisplayed()
        composeRule.onNode(expand).assertIsDisplayed()
        composeRule.assertControlsHaveRoomForAFinger(back or save or addToCollection or expand)
    }

    @Test
    fun `without a design there is Back and nothing to save, to collect or to expand`() {
        show(DetailUiState(isLoading = false))

        composeRule.onNodeWithContentDescription("Back").assertIsDisplayed()
        composeRule.onNode(save).assertDoesNotExist()
        composeRule.onNode(addToCollection).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Expand").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xhdpi")
    fun `the bar, the sizes and the prompt stay clear of a cutout at the side`() {
        show(musicCard())
        setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(CUTOUT_WIDTH, 0, CUTOUT_WIDTH, 0))
        composeRule.waitForIdle()

        assertTrue(bounds(hasContentDescription("Back")).left >= CUTOUT_WIDTH)
        assertTrue(bounds(hasText("Phone")).left >= CUTOUT_WIDTH)
        assertTrue(bounds(hasContentDescription("Expand")).right <= screen().right - CUTOUT_WIDTH)
        assertTrue(bounds(promptText).right <= screen().right - CUTOUT_WIDTH)
    }

    @Test
    fun `on a phone the design is above the prompt`() {
        show(musicCard())

        assertTrue(bounds(play).bottom <= bounds(promptHeading).top)
    }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun `in a wide window the design is left of the prompt`() {
        show(musicCard())

        assertTrue(bounds(play).right <= bounds(promptHeading).left)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xhdpi")
    fun `on a phone in landscape the design is left of the prompt`() {
        show(musicCard())
        composeRule.onNode(promptHeading).performScrollTo()

        assertTrue(bounds(play).right <= bounds(promptHeading).left)
        assertTrue(bounds(play).bottom <= bounds(hasText("Phone")).top)
    }

    @Test
    @Config(qualifiers = HALF_OPEN_WINDOW)
    fun `half open, the top bar, the design and the size switch end above the fold`() {
        val fold = foldInTheMiddle()

        show(musicCard(), tabletopFold = fold)

        val aboveFold = listOf(hasContentDescription("Back"), title, save, expand, play, hasText("Phone"))
        aboveFold.forEach { assertTrue(touchBounds(it).bottom <= fold.top) }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun `half open in a narrow window, the size switch ends above the fold and the panels start below it`() {
        val fold = foldInTheMiddle()

        show(musicCard(), tabletopFold = fold)

        assertEquals(fold.top, touchBounds(hasText("Phone")).bottom)
        assertTrue(bounds(promptHeading).top >= fold.bottom)
    }

    @Test
    @Config(qualifiers = HALF_OPEN_WINDOW)
    fun `half open, every panel starts below the fold`() {
        val fold = foldInTheMiddle()

        show(musicCard(), tabletopFold = fold)

        val headings = TokenPanel.entries.map { hasText(textOf(it.heading)) }
        (listOf(promptHeading) + headings).forEach {
            composeRule.onNode(it).performScrollTo()
            assertTrue(bounds(it).top >= fold.bottom)
        }
    }

    @Test
    @Config(qualifiers = HALF_OPEN_WINDOW)
    fun `half open, no control lies on a hinge that hides a strip, also after a scroll`() {
        val hinge = foldInTheMiddle(height = 40)
        show(musicCard(), tabletopFold = hinge)

        composeRule.onNode(slider("Corner radius")).performScrollTo()

        val controls = composeRule.onAllNodes(hasClickAction() or slider).fetchSemanticsNodes()
        assertEquals(emptyList(), controls.map { it.boundsInRoot }.filter { !it.isEmpty && it.overlaps(hinge) })
    }

    @Test
    @Config(qualifiers = HALF_OPEN_WINDOW)
    fun `half open, an expanded design is laid out as without a fold`() {
        var fold by mutableStateOf<Rect?>(null)
        state = musicCard().copy(isExpanded = true)
        composeRule.setContent {
            MotifTheme { Content(state, tabletopFold = fold) }
        }
        val withoutFold = listOf(play, hasText("Phone")).map { bounds(it) }

        fold = foldInTheMiddle()

        assertEquals(withoutFold, listOf(play, hasText("Phone")).map { bounds(it) })
    }

    @Test
    @Config(qualifiers = HALF_OPEN_WINDOW)
    fun `without a fold, a window of that size has the design left of the prompt`() {
        show(musicCard())

        assertTrue(bounds(play).right <= bounds(promptHeading).left)
    }

    @Test
    @Config(qualifiers = HALF_OPEN_WINDOW)
    fun `half open, the open keyboard puts the design beside the panels, and the hex field keeps the focus`() {
        show(musicCard(), tabletopFold = foldInTheMiddle())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performClick()

        openKeyboard(height = 600)

        composeRule.onNodeWithText("Hex").assertIsFocused().assertIsDisplayed()
        assertTrue(bounds(play).right <= bounds(hasText("Hex")).left)
    }

    @Test
    @Config(qualifiers = HALF_OPEN_WINDOW)
    fun `a pane that does not start at the top of the window still ends its size switch above the fold`() {
        val fold = foldInTheMiddle()
        composeRule.setContent {
            MotifTheme {
                Content(
                    state = musicCard(),
                    tabletopFold = fold,
                    modifier = Modifier.padding(start = 80.dp, top = 80.dp),
                )
            }
        }

        assertEquals(fold.top, touchBounds(hasText("Phone")).bottom)
    }

    private fun foldInTheMiddle(height: Int = 0): Rect {
        val window = composeRule.activity.window.decorView
        val top = (window.height / 2).toFloat()
        return Rect(0f, top, window.width.toFloat(), top + height)
    }

    private fun touchBounds(matcher: SemanticsMatcher): Rect =
        composeRule.onNode(matcher).fetchSemanticsNode().touchBoundsInRoot

    @Test
    fun `a tap on a size asks for that size`() {
        show(musicCard())

        composeRule.onNodeWithText("Tablet").performClick()

        assertEquals(listOf<DetailIntent>(SelectSize(DesignSize.TABLET)), intents)
    }

    @Test
    fun `a widget has no sizes to pick`() {
        show(widgetState)

        composeRule.onNodeWithText("Tablet").assertDoesNotExist()
        composeRule.onNodeWithText("Foldable").assertDoesNotExist()
    }

    @Test
    fun `the size of the state is the selected one`() {
        show(musicCard().copy(size = DesignSize.TABLET))

        composeRule.onNodeWithText("Tablet").assertIsSelected()
        composeRule.onNodeWithText("Phone").assertIsNotSelected()
    }

    @Test
    fun `a tap on Expand asks to expand, and a tap on Collapse asks to collapse`() {
        show(musicCard())

        composeRule.onNodeWithContentDescription("Expand").performClick()
        state = state.copy(isExpanded = true)
        composeRule.onNodeWithContentDescription("Collapse").performClick()

        assertEquals(listOf<DetailIntent>(SetExpanded(true), SetExpanded(false)), intents)
    }

    @Test
    fun `a screen reader hears Expand and Collapse as plain buttons with no checked state`() {
        show(musicCard())

        assertIsPlainButton("Expand")
        state = state.copy(isExpanded = true)
        assertIsPlainButton("Collapse")
    }

    private fun assertIsPlainButton(description: String) {
        val semantics = composeRule.onNodeWithContentDescription(description).fetchSemanticsNode().config
        assertEquals(Role.Button, semantics[SemanticsProperties.Role])
        assertFalse(SemanticsProperties.ToggleableState in semantics)
    }

    @Test
    fun `an expanded design is larger, has no prompt beside it and keeps its own state`() {
        show(musicCard())
        val collapsedHeight = bounds(play).height
        composeRule.onNode(play).performClick()

        state = state.copy(isExpanded = true)

        composeRule.onNode(promptHeading).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Expand").assertDoesNotExist()
        assertTrue(bounds(hasContentDescription("Pause")).height > collapsedHeight)
    }

    @Test
    fun `on a phone the panels slide out below the sizes on Expand and back in on Collapse`() {
        assertMovesSmoothly { bounds(hasText("Phone")).top }
    }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun `in a wide window the panels slide out at the side on Expand and back in on Collapse`() {
        assertMovesSmoothly { bounds(play).center.x }
    }

    private fun assertMovesSmoothly(stagePosition: () -> Float) {
        show(musicCard())
        val collapsed = stagePosition()

        val whileExpanding = duringAnimation(isExpanded = true, stagePosition)
        val expanded = stagePosition()
        val whileCollapsing = duringAnimation(isExpanded = false, stagePosition)

        assertTrue(whileExpanding > collapsed && whileExpanding < expanded)
        assertTrue(whileCollapsing > collapsed && whileCollapsing < expanded)
        assertEquals(collapsed, stagePosition())
    }

    private fun duringAnimation(isExpanded: Boolean, measure: () -> Float): Float {
        composeRule.mainClock.autoAdvance = false
        composeRule.runOnUiThread { state = state.copy(isExpanded = isExpanded) }
        repeat(FRAMES_INTO_ANIMATION) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
        }
        composeRule.onNode(promptHeading).assertExists()
        val measured = measure()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        return measured
    }

    @Test
    fun `Back collapses an expanded design and does not leave`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetExpanded(true))
        show(viewModel)

        pressBack()

        assertFalse(viewModel.state.value.isExpanded)
        assertEquals(0, backsOutsideDetail)
    }

    @Test
    fun `Back is left to the app when the design is not expanded`() {
        val viewModel = viewModel()
        show(viewModel)
        val shown = viewModel.state.value

        pressBack()

        assertEquals(shown, viewModel.state.value)
        assertEquals(1, backsOutsideDetail)
    }

    @Test
    fun `Back is left to the app while an expanded design leaves the screen`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetExpanded(true))
        composeRule.setContent {
            BackHandler { backsOutsideDetail++ }
            val leavingOwner = rememberLifecycleOwner(maxLifecycle = Lifecycle.State.CREATED)
            CompositionLocalProvider(LocalLifecycleOwner provides leavingOwner) {
                MotifTheme { DetailScreen(viewModel, onNavigate = {}, onGoBack = {}, onLeaveMissingDesign = {}) }
            }
        }
        composeRule.onNodeWithContentDescription("Collapse").assertIsDisplayed()

        pressBack()

        assertTrue(viewModel.state.value.isExpanded)
        assertEquals(1, backsOutsideDetail)
    }

    @Test
    fun `Back with changes asks, from the button and from the phone, and a tap beside the question stays`() {
        val viewModel = showWithChanges()
        val changed = viewModel.state.value

        listOf({ composeRule.onNodeWithContentDescription("Back").performClick() }, { pressBack() }).forEach { goBack ->
            goBack()
            composeRule.onNodeWithText("Keep your changes?").assertIsDisplayed()
            composeRule.onNodeWithText("Motif saves them as a new design in Library.").assertIsDisplayed()
            tapBesideQuestion()
            composeRule.onNode(isDialog()).assertDoesNotExist()
        }

        assertEquals(changed, viewModel.state.value)
        assertEquals(0, backTaps + backsOutsideDetail)
    }

    @Test
    fun `Discard goes back and saves nothing`() {
        val designs = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass")))
        showWithChanges(designs)

        pressBack()
        composeRule.onNodeWithText("Discard").performClick()
        composeRule.waitForIdle()

        assertEquals(1, backTaps)
        assertEquals(emptyList(), savedIds(designs))
    }

    @Test
    fun `Save as new saves a copy and goes back`() {
        val designs = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass")))
        showWithChanges(designs)

        pressBack()
        composeRule.onNodeWithText("Save as new").performClick()
        composeRule.waitForIdle()

        assertEquals(1, backTaps)
        assertEquals(listOf(DesignId(2)), savedIds(designs))
    }

    @Test
    fun `Save as new that fails stays with the changes and shows a message`() {
        val designs = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass")))
        val viewModel = showWithChanges(designs)
        val changed = viewModel.state.value
        designs.failsWrites = true

        pressBack()
        composeRule.onNodeWithText("Save as new").performClick()

        composeRule.onNodeWithText("Couldn't save").assertIsDisplayed()
        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(changed, viewModel.state.value)
        assertEquals(0, backTaps)
    }

    @Test
    fun `Back with changes closes the expanded view before it asks`() {
        val viewModel = showWithChanges()
        viewModel.onIntent(SetExpanded(true))
        composeRule.waitForIdle()

        pressBack()
        assertFalse(viewModel.state.value.isExpanded)
        composeRule.onNode(isDialog()).assertDoesNotExist()

        pressBack()
        composeRule.onNodeWithText("Keep your changes?").assertIsDisplayed()
    }

    private fun showWithChanges(
        designs: FakeDesignRepository = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass"))),
    ): DetailViewModel = showWithViewModel(designs).also {
        it.onIntent(SetToken("radius", TokenValue.Number(31)))
        composeRule.waitForIdle()
    }

    private fun savedIds(designs: FakeDesignRepository) =
        runBlocking { designs.observeSavedDesigns().first() }.map { it.id }

    private fun tapBesideQuestion() = composeRule.runOnUiThread {
        listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP).forEach { action ->
            ShadowDialog.getLatestDialog().onTouchEvent(MotionEvent.obtain(0, 0, action, -50f, -50f, 0))
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h500dp-xhdpi")
    fun `the panels are scrolled where they were after Expand and Collapse`() {
        show(musicCard())
        val top = bounds(remixHeading).top
        composeRule.onNode(firstColorRow).performScrollTo()
        val scrolledTop = bounds(firstColorRow).top
        assertTrue(bounds(remixHeading).top < top)

        state = state.copy(isExpanded = true)
        composeRule.waitForIdle()
        state = state.copy(isExpanded = false)

        assertEquals(scrolledTop, bounds(firstColorRow).top)
    }

    @Test
    @Config(qualifiers = "w412dp-h500dp-xhdpi")
    fun `the panels are scrolled where they were after the activity is created again`() {
        state = musicCard()
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme { Content(state) }
        }
        composeRule.onNode(firstColorRow).performScrollTo()
        val scrolledTop = bounds(firstColorRow).top

        restoration.emulateSavedInstanceStateRestore()

        assertEquals(scrolledTop, bounds(firstColorRow).top)
    }

    @Test
    @Config(qualifiers = "w412dp-h1200dp-xxhdpi")
    fun `a touched phrase is read as selected, a second touch ends that, and another phrase takes over`() {
        showWithViewModel()
        assertEquals(null, promptState())

        touchPrompt("very rounded corners (32px)")
        assertEquals("Selected: very rounded corners (32px)", promptState())

        touchPrompt("very rounded corners (32px)")
        assertEquals(null, promptState())

        touchPrompt("very rounded corners (32px)")
        touchPrompt("teal (#2FA8A0)")
        assertEquals("Selected: teal (#2FA8A0)", promptState())
    }

    @Test
    fun `a phrase is found at its new place after the prompt became shorter`() {
        show(musicCard())
        val segments = state.prompt?.segments.orEmpty()

        state = state.copy(prompt = CompiledPrompt(listOf(segments.first(), phrases().last())))
        touchPrompt("a springy press animation")

        assertEquals(listOf<DetailIntent>(TogglePhrase("pressEase")), intents)
    }

    @Test
    fun `a touch on plain words in the line below a phrase asks for its token`() {
        show(musicCard())
        val phrase = PromptSegment.Phrase("very rounded corners (32px)", "radius")
        val before = PromptSegment.Plain("Design a music player card with ")
        val after = PromptSegment.Plain(" and plain words".repeat(20))
        state = state.copy(prompt = CompiledPrompt(listOf(before, phrase, after)))
        val belowPhrase = with(composeRule.density) { Offset(0f, 20.dp.toPx()) }

        touchPrompt(before.text.length) { center + belowPhrase }

        assertEquals(listOf<DetailIntent>(TogglePhrase("radius")), intents)
    }

    @Test
    @Config(qualifiers = "w412dp-h1200dp-xxhdpi")
    fun `a touch at the first and at the last character of a phrase asks for its token`() {
        show(musicCard())
        val start = promptLayout().layoutInput.text.indexOf("very rounded corners (32px)")

        touchPrompt(start) { centerLeft + Offset(1f, 0f) }
        touchPrompt(start + "very rounded corners (32px)".lastIndex) { centerRight - Offset(1f, 0f) }

        assertEquals(listOf<DetailIntent>(TogglePhrase("radius"), TogglePhrase("radius")), intents)
    }

    @Test
    fun `a touch on the prompt beside the phrases does nothing`() {
        show(musicCard())
        val layout = promptLayout()
        val endOfLastLine = layout.getBoundingBox(layout.layoutInput.text.lastIndex)

        touchPrompt("Put it on")
        composeRule.onNode(promptText).performTouchInput { click(endOfLastLine.centerRight + Offset(20f, 0f)) }

        assertEquals(emptyList(), intents)
    }

    @Test
    @Config(qualifiers = "w412dp-h1200dp-xxhdpi")
    fun `a swipe that starts on a phrase scrolls the panels and selects nothing`() {
        show(musicCard())
        composeRule.onNode(promptHeading).performScrollTo()
        val phraseStart = promptLayout().layoutInput.text.indexOf("very rounded")
        scrollPromptTo(phraseStart)
        val top = promptTop()
        val phrase = promptLayout().getBoundingBox(phraseStart).center

        composeRule.onNode(promptText).performTouchInput { swipe(phrase, phrase - Offset(0f, 200f)) }

        assertTrue(promptTop() < top)
        assertEquals(emptyList(), intents)
    }

    @Test
    fun `the prompt has one accessibility action for each phrase, and running one asks for its token`() {
        show(musicCard())
        val phrases = phrases()

        val phraseActions = composeRule.onNode(promptText).fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(phrases.map { it.text }, phraseActions.map { it.label })

        composeRule.runOnUiThread { phraseActions.forEach { assertTrue(it.action()) } }
        assertEquals<List<DetailIntent>>(phrases.map { TogglePhrase(it.token) }, intents)
    }

    @Test
    @Config(qualifiers = "w412dp-h2920dp-xhdpi")
    fun `a phrase is filled with the color of its group, and each phrase of the highlighted token with primary`() {
        show(musicCard().copy(highlightedToken = "primary"))

        val expected = phrases().map { phrase ->
            val panel = tokenLabels.getValue(phrase.token).panel
            if (phrase.token == "primary") {
                colors.primary to colors.onPrimary
            } else {
                panel.containerColor(colors) to panel.contentColor(colors)
            }
        }
        assertEquals(2, expected.count { it.first == colors.primary })
        assertEquals(expected, phraseColors())
    }

    @Test
    fun `Copy puts the prompt on the clipboard as it is shown`() {
        show(musicCard())

        scrollPromptTo(index = 0)
        composeRule.onNodeWithText("Copy").performClick()
        assertTrue(musicCard03.responsivePrompt in clipboardText())
        assertEquals(state.prompt?.text, clipboardText())

        state = musicCard(includeScreenSizes = false)
        composeRule.onNodeWithText("Copy").performClick()
        assertFalse(musicCard03.responsivePrompt in clipboardText())
        assertEquals(state.prompt?.text, clipboardText())
    }

    @Test
    fun `Include screen sizes is checked in the menu of Copy, and each tap on it flips it with the menu still open`() {
        show(musicCard())
        composeRule.onNode(includeScreenSizes).assertDoesNotExist()

        scrollPromptTo(index = 0)
        composeRule.onNodeWithContentDescription("More copy options").performClick()
        composeRule.onNode(includeScreenSizes).assertIsSelected().performClick()
        state = musicCard(includeScreenSizes = false)
        composeRule.onNode(includeScreenSizes).assertIsNotSelected().performClick()

        assertEquals(listOf<DetailIntent>(SetIncludeScreenSizes(false), SetIncludeScreenSizes(true)), intents)
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `on a narrow phone the heading and Copy are each on one line at the largest font size`() {
        assertPromptHeadingFits()
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun `in the narrowest side panel the heading and Copy are each on one line at the largest font size`() {
        assertPromptHeadingFits()
    }

    private fun assertPromptHeadingFits() {
        RuntimeEnvironment.setFontScale(2f)
        show(musicCard())

        listOf(promptHeading, hasText("Copy")).forEach {
            assertEquals(1, textLayout(it).lineCount)
        }
    }

    @Test
    fun `every token of the template has one labeled control and no other token has one`() {
        val colors = listOf("Background", "Surface", "Primary", "Accent", "Text")
        val shape = listOf("Surface opacity, 14%", "Corner radius, 32 dp", "Blur, 24 dp", "Spacing, 20 dp")
        val border = "Border width, 2 dp"
        val templates = mapOf(
            musicCard03 to shape,
            musicCard03.copy(id = "sampler_01", tokens = musicCard03.tokens + borderWidth) to shape + border,
            musicCard03.copy(id = "cta_button_01", tokens = musicCard03.tokens - "blur" + borderWidth, prompt = "") to
                shape - "Blur, 24 dp" + border,
        )
        show(musicCard())

        templates.forEach { (manifest, sliders) ->
            state = musicCard().withManifest(manifest)

            colors.forEach {
                composeRule.onNodeWithText(it).performScrollTo().assertIsDisplayed().assertHasClickAction()
            }
            assertEquals(sliders, sliderDescriptions())
            composeRule.onNodeWithText("Font").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Press").performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun `every slider has the range of its token`() {
        val tokens = musicCard03.tokens + borderWidth + ("pressEase" to TokenValue.Option("smooth"))
        val manifest = musicCard03.copy(tokens = tokens)
        show(musicCard().withManifest(manifest))

        val ranges = composeRule.onAllNodes(slider).fetchSemanticsNodes().map {
            it.config[SemanticsProperties.ProgressBarRangeInfo].range
        }

        val numbers = tokenLabels.keys.map { sharedTokens.getValue(it) }.filterIsInstance<TokenSpec.Number>()
        assertEquals(numbers.map { it.min.toFloat()..it.max.toFloat() }, ranges)
        assertEquals("Press duration, 220 ms", sliderDescriptions().last())
    }

    @Test
    fun `a drag sends each new whole number once while the finger is still down`() {
        show(musicCard())

        composeRule.onNode(slider("Corner radius")).performScrollTo().performTouchInput {
            down(center)
            repeat(40) { moveBy(Offset(-3f, 0f)) }
        }

        val sent = intents.map { (it as SetToken).value as TokenValue.Number }.map { it.value }
        assertTrue(sent.size > 3)
        assertTrue(intents.all { (it as SetToken).name == "radius" })
        assertEquals(sent.distinct(), sent)
        composeRule.onNode(slider("Corner radius")).performTouchInput { up() }
        assertEquals(sent.size, intents.size)
    }

    @Test
    fun `steps smaller than a whole number add up, so a screen reader can move the border width`() {
        val manifest = musicCard03.copy(tokens = musicCard03.tokens + borderWidth)
        show(musicCard().withManifest(manifest))

        repeat(3) {
            composeRule.onNode(slider("Border width")).performSemanticsAction(SemanticsActions.SetProgress) { action ->
                val current = composeRule.onNode(slider("Border width")).fetchSemanticsNode()
                    .config[SemanticsProperties.ProgressBarRangeInfo].current
                action(current + 0.2f)
            }
        }

        assertEquals(listOf<DetailIntent>(SetToken("borderWidth", TokenValue.Number(3))), intents)
    }

    @Test
    fun `the press duration is shown unless the press is a spring`() {
        show(musicCard())
        composeRule.onNode(slider("Press duration")).assertDoesNotExist()

        scrollPanelsToEnd()
        composeRule.onNodeWithText("Linear").performClick()
        assertEquals(listOf<DetailIntent>(SetToken("pressEase", TokenValue.Option("linear"))), intents)

        state = musicCard().withToken("pressEase", TokenValue.Option("linear"))
        composeRule.onNode(slider("Press duration")).assertExists()

        state = musicCard()
        composeRule.onNode(slider("Press duration")).assertDoesNotExist()
    }

    @Test
    fun `a tap on a font asks for it, and the font of the recipe is the selected one`() {
        show(musicCard())
        composeRule.onNodeWithText("Sans").performScrollTo().assertIsSelected()

        composeRule.onNodeWithText("Serif").performClick()
        assertEquals(listOf<DetailIntent>(SetToken("font", TokenValue.Option("serif"))), intents)

        state = musicCard().withToken("font", TokenValue.Option("serif"))
        composeRule.onNodeWithText("Serif").assertIsSelected()
        composeRule.onNodeWithText("Sans").assertIsNotSelected()
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `on a narrow phone no choice is cut at the largest font size, also while it is selected`() {
        assertNoChoiceIsCut()
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun `in the narrowest side panel no choice is cut at the largest font size, also while it is selected`() {
        assertNoChoiceIsCut()
    }

    private fun assertNoChoiceIsCut() {
        RuntimeEnvironment.setFontScale(2f)
        show(musicCard())

        mapOf(
            "Phone" to DesignSize.PHONE,
            "Foldable" to DesignSize.FOLDABLE,
            "Tablet" to DesignSize.TABLET,
        ).forEach { (label, size) ->
            state = musicCard().copy(size = size)
            assertNotCut(label)
        }
        mapOf("Sans" to "sans", "Serif" to "serif", "Mono" to "mono").forEach { (label, font) ->
            state = musicCard().withToken("font", TokenValue.Option(font))
            assertNotCut(label)
        }
        mapOf("Spring" to "spring", "Smooth" to "smooth", "Linear" to "linear").forEach { (label, ease) ->
            state = musicCard().withToken("pressEase", TokenValue.Option(ease))
            assertNotCut(label)
        }
    }

    private fun assertNotCut(label: String) {
        composeRule.onNodeWithText(label).assertIsSelected()
        assertFalse(textLayout(hasText(label)).hasVisualOverflow, "$label is cut")
    }

    @Test
    @Config(qualifiers = "w412dp-h4800dp-xhdpi")
    fun `each group is an opaque card with a sticker in the color of the group`() {
        show(musicCard())
        val pixels = composeRule.onRoot().captureToImage().toPixelMap()

        TokenPanel.entries.forEach { panel ->
            val heading = bounds(hasText(textOf(panel.heading)))
            assertEquals(panel.containerColor(colors), pixels.colorLeftOf(heading, distance = 20.dp))
            assertEquals(colors.surfaceContainer, pixels.colorLeftOf(heading, distance = 40.dp))
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h2920dp-xhdpi")
    fun `a number and a hex value stand in a pill of the secondary color`() {
        show(musicCard())
        val pixels = composeRule.onRoot().captureToImage().toPixelMap()

        listOf("32 dp", "#0E2A33").forEach { value ->
            val text = composeRule.onNodeWithText(value, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertEquals(colors.secondaryContainer, pixels.colorLeftOf(text, distance = 4.dp))
        }
    }

    private fun PixelMap.colorLeftOf(bounds: Rect, distance: Dp): Color {
        val pixelsLeft = with(composeRule.density) { distance.toPx() }
        return this[(bounds.left - pixelsLeft).roundToInt(), bounds.center.y.roundToInt()]
    }

    private fun PixelMap.colorAbove(bounds: Rect, distance: Dp): Color {
        val pixelsAbove = with(composeRule.density) { distance.toPx() }
        return this[bounds.center.x.roundToInt(), (bounds.top - pixelsAbove).roundToInt()]
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `on a narrow phone no label breaks inside a word and no value breaks at the largest font size`() {
        assertLabelsAndValuesFit()
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-xhdpi")
    fun `in the narrowest side panel no label breaks inside a word and no value breaks at the largest font size`() {
        assertLabelsAndValuesFit()
    }

    private fun assertLabelsAndValuesFit() {
        RuntimeEnvironment.setFontScale(2f)
        show(musicCard().withToken("pressEase", TokenValue.Option("smooth")))
        composeRule.onNodeWithText("Primary").performScrollTo().performSemanticsAction(SemanticsActions.Expand)

        val tokens = musicCard03.tokens.keys.map { textOf(tokenLabels.getValue(it).label) }
        (tokens + listOf("Hue", "Saturation", "Brightness")).forEach {
            assertFalse(textLayouts(it).any { layout -> layout.breaksInsideWord() }, "$it breaks inside a word")
        }
        listOf("#0E2A33", "#FFFFFF", "#2FA8A0", "#F2C38B", "14%", "32 dp", "24 dp", "20 dp", "220 ms").forEach {
            assertTrue(textLayouts(it).all { layout -> layout.lineCount == 1 }, "$it breaks")
        }
    }

    private fun textLayouts(text: String): List<TextLayoutResult> {
        val nodes = composeRule.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(nodes.isNotEmpty(), "$text is not shown")
        return nodes.map { it.textLayout() }
    }

    private fun TextLayoutResult.breaksInsideWord(): Boolean =
        (0..<lineCount - 1).any { line -> !layoutInput.text[getLineEnd(line) - 1].isWhitespace() }

    @Test
    fun `the open color editor is still open after Expand and Collapse`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()

        state = state.copy(isExpanded = true)
        composeRule.onNodeWithText("Hex").assertDoesNotExist()
        state = state.copy(isExpanded = false)

        composeRule.onNodeWithText("Hex").assertExists()
    }

    @Test
    fun `the open color editor is still open after the activity is created again`() {
        state = musicCard()
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme { Content(state) }
        }
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Hex").assertExists()
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `half typed hex text stays when the screen is made again in a wide window`() {
        state = musicCard()
        var screenWidth = 412.dp
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme { Content(state, modifier = Modifier.width(screenWidth)) }
        }
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performTextReplacement("#0E")

        screenWidth = 800.dp
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Hex").assertTextContains("#0E")
    }

    @Test
    fun `half typed hex text stays after Expand and Collapse`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performTextReplacement("#0E")

        state = state.copy(isExpanded = true)
        composeRule.onNodeWithText("Hex").assertDoesNotExist()
        state = state.copy(isExpanded = false)

        composeRule.onNodeWithText("Hex").assertTextContains("#0E")
    }

    @Test
    fun `the hue of a gray stays when the screen is made again`() {
        state = musicCard().withToken("primary", TokenValue.Color("#999999"))
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme { Content(state) }
        }
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNode(slider("Hue")).performSemanticsAction(SemanticsActions.SetProgress) { it(200f) }
        composeRule.onNode(slider("Hue")).assert(hasStateDescription("200°"))

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNode(slider("Hue")).assert(hasStateDescription("200°"))
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `the whole hex field is in view while the keyboard is open`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performClick()
        val keyboardHeight = 600

        openKeyboard(keyboardHeight)

        composeRule.waitForIdle()
        val field = composeRule.onNodeWithText("Hex").fetchSemanticsNode()
        assertEquals(field.size.height.toFloat(), field.boundsInRoot.height)
        assertTrue(field.boundsInRoot.bottom <= screen().bottom - keyboardHeight)
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `the error of a wrong hex value is in view while the keyboard is open`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performClick()
        openKeyboard(height = 600)

        composeRule.onNodeWithText("Hex").performTextReplacement("#12")

        composeRule.onNodeWithText("Use #RRGGBB", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun `on a phone in landscape only the design and the hex field stay above the keyboard`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performClick()
        val keyboardHeight = with(composeRule.density) { 242.dp.roundToPx() }
        val barAndSizes = listOf(hasContentDescription("Back"), hasText("Phone"))

        openKeyboard(keyboardHeight)

        composeRule.waitForIdle()
        val field = composeRule.onNodeWithText("Hex").fetchSemanticsNode()
        assertEquals(field.size.height.toFloat(), field.boundsInRoot.height)
        assertTrue(field.boundsInRoot.bottom <= screen().bottom - keyboardHeight)
        composeRule.onNode(play).assertIsDisplayed()
        barAndSizes.forEach { composeRule.onNode(it).assertDoesNotExist() }

        closeKeyboard()

        barAndSizes.forEach { composeRule.onNode(it).assertIsDisplayed() }
    }

    @Test
    fun `on a phone the design fills the stage with the keyboard closed and open`() {
        assertDesignFillsStage()
    }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun `in a wide window the design fills the stage with the keyboard closed and open`() {
        assertDesignFillsStage()
    }

    private fun assertDesignFillsStage() {
        show(musicCard())
        val background = Color(0xFF0E2A33)
        assertEquals(background, colorAtStageEdge())

        openKeyboard(height = 500)

        assertEquals(background, colorAtStageEdge())
    }

    private fun colorAtStageEdge(): Color {
        val edge = with(composeRule.density) { 18.dp.roundToPx() }
        return composeRule.onRoot().captureToImage().toPixelMap()[edge, bounds(play).center.y.roundToInt()]
    }

    private fun openKeyboard(height: Int) = setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, height))

    private fun closeKeyboard() = setInsets(WindowInsetsCompat.Type.ime(), Insets.NONE, isVisible = false)

    private fun setInsets(type: Int, size: Insets, isVisible: Boolean = true) = composeRule.runOnUiThread {
        val insets = WindowInsetsCompat.Builder().setInsets(type, size).setVisible(type, isVisible).build()
        ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
    }

    @Test
    @Config(qualifiers = "w412dp-h5000dp-xhdpi")
    fun `every control has a touch target of at least 48 dp that it shares with no other control`() {
        val musicCard = musicCard()
        show(musicCard.copy(swatches = musicCard.recipe!!.distinctColors()))
        composeRule.onNodeWithText("Primary").performClick()

        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    @Config(qualifiers = "w412dp-h4800dp-xhdpi")
    fun `each row has a lock with its name and state, and a tap on it asks for the other state`() {
        show(musicCardWithEveryRow())

        rowLocks().forEach { composeRule.onNode(it).assertIsLock("Not locked").assertIsOff().performClick() }
        assertEquals(tokenLabels.keys.map<String, DetailIntent> { SetTokenLocked(it, isLocked = true) }, intents)

        intents.clear()
        state = state.copy(lockedTokens = tokenLabels.keys)
        rowLocks().forEach { composeRule.onNode(it).assertIsLock("Locked").assertIsOn().performClick() }
        assertEquals(tokenLabels.keys.map<String, DetailIntent> { SetTokenLocked(it, isLocked = false) }, intents)
    }

    @Test
    fun `the slider of a locked row still changes its value`() {
        show(musicCard().copy(lockedTokens = setOf("radius")))

        composeRule.onNode(slider("Corner radius")).performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }

        assertEquals(listOf<DetailIntent>(SetToken("radius", TokenValue.Number(20))), intents)
    }

    @Test
    @Config(qualifiers = "w412dp-h4800dp-xhdpi")
    fun `each panel heading has a lock with its name, and a tap on it asks to lock the panel`() {
        show(musicCard())

        listOf("Lock Colors", "Lock Shape", "Lock Type", "Lock Motion").forEach {
            composeRule.onNodeWithContentDescription(it).assertIsLock("Not locked").assertIsOff().performClick()
        }

        assertEquals(TokenPanel.entries.map<TokenPanel, DetailIntent> { SetPanelLocked(it, isLocked = true) }, intents)
    }

    @Test
    @Config(qualifiers = "w412dp-h4800dp-xhdpi")
    fun `the lock of a panel is on when each of its rows is locked, and a tap on it then asks to open the panel`() {
        show(musicCard().copy(lockedTokens = setOf("bg", "surface", "primary", "accent", "text", "radius")))

        composeRule.onNodeWithContentDescription("Lock Shape").assertIsLock("Not locked").assertIsOff()
        composeRule.onNodeWithContentDescription("Lock Colors").assertIsLock("Locked").assertIsOn().performClick()

        assertEquals(listOf<DetailIntent>(SetPanelLocked(TokenPanel.COLORS, isLocked = false)), intents)
    }

    @Test
    @Config(qualifiers = "w412dp-h4800dp-xhdpi")
    fun `each lock has a touch target of at least 48 dp that it shares with no slider and no other control`() {
        show(musicCardWithEveryRow())

        composeRule.assertControlsHaveRoomForAFinger()
        val locks = composeRule.onAllNodes(hasContentDescription("Lock ", substring = true)).fetchSemanticsNodes()
        val sliders = composeRule.onAllNodes(slider).fetchSemanticsNodes().map { it.boundsInRoot.withRoomForAFinger() }
        assertEquals(emptyList(), locks.map { it.touchBoundsInRoot }.filter { lock -> sliders.any(lock::overlaps) })
    }

    @Test
    fun `the first panel names the template and has a lock that is on, and a tap on it asks to open it`() {
        show(musicCard())

        val name = bounds(hasText("Music player card"))
        assertTrue(bounds(templateHeading).bottom <= name.top)
        assertTrue(name.bottom <= bounds(promptHeading).top)
        composeRule.onNode(templateLock).assertIsLock("Locked").assertIsOn().performClick()

        assertEquals(listOf<DetailIntent>(SetTemplateLocked(false)), intents)
    }

    @Test
    fun `an open template lock reads as not locked`() {
        show(musicCard().copy(isTemplateLocked = false))

        composeRule.onNode(templateLock).assertIsLock("Not locked").assertIsOff()
    }

    @Test
    fun `a design made of blocks has a panel with its kinds in their order instead of the template`() {
        show(brothBuddyState)

        composeRule.onNode(templateHeading).assertDoesNotExist()
        val kinds = listOf("Blocks", "Progress", "Picture", "Heading", "Text", "Stepper", "Button").map {
            composeRule.onAllNodesWithText(it).onFirst().fetchSemanticsNode().positionInRoot.y
        }
        assertEquals(kinds.sorted(), kinds)
        listOf("Caption", "Table", "Second button").forEach { composeRule.onNodeWithText(it).assertDoesNotExist() }
        composeRule.onNodeWithText("Joined").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNodeWithContentDescription("Lock looks").assertIsLock("Not locked").assertIsOff()
            .performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf(SetLook(BlockLook.STEPPER_JOINED), SetLooksLocked(true)), intents)
    }

    @Test
    fun `the panel of a month offers no scene, which it has no room for`() {
        val month = checkNotNull(readWidget("art: 🐢\nlabel: Slow and steady", WidgetKind.MONTH))

        composeRule.setContent {
            MotifTheme { BlocksPanel(month, isLocked = false, onLockedChange = {}, onLookSelect = {}) }
        }

        composeRule.onNodeWithText("Flower").assertExists()
        composeRule.onNodeWithText("Scene").assertDoesNotExist()
    }

    private fun Rect.withRoomForAFinger(): Rect {
        val missingHeight = with(composeRule.density) { 48.dp.toPx() } - height
        return Rect(left, top - missingHeight / 2, right, bottom + missingHeight / 2)
    }

    private fun SemanticsNodeInteraction.assertIsLock(stateName: String): SemanticsNodeInteraction =
        assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assert(hasStateDescription(stateName))

    private fun rowLocks(): List<SemanticsMatcher> =
        tokenLabels.values.map { hasContentDescription("Lock ${textOf(it.label)}") }

    private fun musicCardWithEveryRow(): DetailUiState = musicCard()
        .withManifest(musicCard03.copy(tokens = musicCard03.tokens + borderWidth))
        .withToken("pressEase", TokenValue.Option("smooth"))

    @Test
    fun `the item in the menu of Copy has a touch target of at least 48 dp`() {
        show(musicCard())

        scrollPromptTo(index = 0)
        composeRule.onNodeWithContentDescription("More copy options").performClick()

        composeRule.assertControlsHaveRoomForAFinger(hasClickAction() and hasAnyAncestor(isPopup()))
    }

    @Test
    fun `a tap on Shuffle asks for new values, and the button has 48 dp`() {
        show(musicCard())
        composeRule.assertControlsHaveRoomForAFinger(shuffle)

        composeRule.onNode(shuffle).performClick()

        assertEquals(listOf<DetailIntent>(Shuffle), intents)
    }

    @Test
    fun `at the end of the panels Shuffle is still in view and below the last row`() {
        assertLastRowEndsAboveShuffle()
    }

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun `on a phone in landscape the last row scrolls clear of Shuffle too`() {
        assertLastRowEndsAboveShuffle()
    }

    private fun assertLastRowEndsAboveShuffle() {
        show(musicCard())

        scrollPanelsToEnd()

        composeRule.onNode(shuffle).assertIsDisplayed()
        composeRule.onNodeWithText("Linear").assertIsDisplayed()
        assertTrue(touchBounds(hasText("Linear")).bottom <= touchBounds(shuffle).top)
    }

    @Test
    fun `on a phone Shuffle shows with an expanded design and covers no other control`() {
        assertShuffleIsClearWhileExpanded()
    }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun `in a wide window Shuffle shows with an expanded design and covers no other control`() {
        assertShuffleIsClearWhileExpanded()
    }

    private fun assertShuffleIsClearWhileExpanded() {
        show(musicCard().copy(isExpanded = true))

        composeRule.onNode(shuffle).assertIsDisplayed()
        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun `in a low window Shuffle is as wide as its icon and keeps its name`() {
        show(musicCard())

        composeRule.onNode(shuffle).assertIsDisplayed().assertWidthIsEqualTo(56.dp)
    }

    @Test
    fun `Shuffle shows only once there is a design`() {
        show(DetailUiState(isLoading = true))
        composeRule.onNode(shuffle).assertDoesNotExist()

        state = DetailUiState(isLoading = false)
        composeRule.onNode(shuffle).assertDoesNotExist()

        state = musicCard()
        composeRule.onNode(shuffle).assertIsDisplayed()
    }

    @Test
    fun `Shuffle is gone while the keyboard is open`() {
        show(musicCard())

        openKeyboard(height = 600)
        composeRule.onNode(shuffle).assertDoesNotExist()

        closeKeyboard()
        composeRule.onNode(shuffle).assertIsDisplayed()
    }

    @Test
    fun `Send and the button start the typed wish and drop the focus, and an empty field can't start`() {
        show(musicCard().copy(remix = RemixUiState(hasModel = true)))
        composeRule.onNode(remixButton).assertIsNotEnabled()
        composeRule.onNode(wishField).performImeAction()
        assertEquals(emptyList(), intents)

        state = state.copy(remix = RemixUiState(text = "like a rainy evening", hasModel = true))
        composeRule.onNode(wishField).performClick().assertIsFocused().performImeAction()
        composeRule.onNode(wishField).assertIsNotFocused()
        composeRule.onNode(remixButton).assertIsEnabled().performClick()

        assertEquals(List<DetailIntent>(2) { Remix("like a rainy evening") }, intents)
    }

    @Test
    fun `the field takes at most 100 characters`() {
        showWithViewModel(models = gemma())

        composeRule.onNode(wishField).performTextInput("a".repeat(120))

        composeRule.onNode(hasSetTextAction()).assertTextEquals("a".repeat(100))
    }

    @Test
    fun `a tap on a wish asks for its words, and without a model the button asks for the AI models`() {
        show(musicCard().copy(remix = RemixUiState(hasModel = true)))
        composeRule.mainClock.advanceTimeBy(500)

        composeRule.onNodeWithText("More playful").performScrollTo().performClick()
        state = remixWithoutModel
        composeRule.onNodeWithText("Open AI models").performScrollTo().performClick()

        assertEquals(listOf(Remix("more playful"), OpenAiModels), intents)
    }

    @Test
    fun `a late tap on Cancel starts no other remix, and the wish in its place takes a tap after half a second`() {
        show(twoVersionsWorking)
        val cancel = bounds(hasText("Cancel")).center
        composeRule.mainClock.autoAdvance = false
        state = twoVersions.copy(remix = RemixUiState(hasModel = true))
        composeRule.waitForIdle()
        repeat(2) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onNodeWithText("Cancel").assertDoesNotExist()

        tap(cancel)
        assertEquals(emptyList(), intents)

        composeRule.mainClock.advanceTimeBy(500)
        tap(cancel)
        assertEquals(1, intents.filterIsInstance<Remix>().size)
    }

    private fun tap(position: Offset) {
        composeRule.onAllNodes(isRoot()).onFirst().performTouchInput { click(position) }
        repeat(3) { composeRule.mainClock.advanceTimeByFrame() }
    }

    @Test
    fun `a typed wish after another remix brings the row with its new version into view`() {
        engine.queueReplies(EngineReply.Text("corners: 4", stats = null), EngineReply.Text("font: serif", stats = null))
        engine.replyMillis = 500
        val viewModel = showWithViewModel(models = gemma())
        viewModel.onIntent(Remix("calmer"))
        waitForVersions(viewModel, count = 2)
        composeRule.onNode(wishField).performScrollTo().performClick()
        composeRule.onNode(wishField).performTextInput("like a rainy evening")
        openKeyboard(with(composeRule.density) { 300.dp.roundToPx() })
        composeRule.waitForIdle()

        composeRule.onNode(wishField).performImeAction()
        closeKeyboard()
        composeRule.onNodeWithText("Cancel").assertIsDisplayed()
        waitForVersions(viewModel, count = 3)

        val version = composeRule.onNodeWithContentDescription("like a rainy evening, version 3 of 3")
            .fetchSemanticsNode()
        assertEquals(version.size.height.toFloat(), version.boundsInRoot.height)
    }

    private fun waitForVersions(viewModel: DetailViewModel, count: Int) {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            shadowOf(Looper.getMainLooper()).idle()
            viewModel.state.value.versions.size == count
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `a version reads its name and its place, and a tap on it asks for it`() {
        show(fourVersions)

        composeRule.onNodeWithContentDescription("Darker, version 4 of 4").assertIsSelected()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
        composeRule.onNodeWithContentDescription("By hand, version 3 of 4").assertIsNotSelected().performClick()

        assertEquals(listOf<DetailIntent>(ShowVersion(DesignId(3))), intents)
    }

    @Test
    fun `a failed remix brings its error into view above Shuffle`() {
        show(twoVersionsWorking)

        state = remixTooSlow
        composeRule.waitForIdle()

        val error = hasText("That took too long. Try again.")
        composeRule.onNode(error, useUnmergedTree = true).assertIsDisplayed()
        val errorBottom = composeRule.onNode(error, useUnmergedTree = true).fetchSemanticsNode().run {
            positionInRoot.y + size.height
        }
        assertTrue(errorBottom <= bounds(shuffle).top)
    }

    @Test
    fun `while Gemma works only Cancel, the sizes, Expand and Back take a tap, and the panels still scroll`() {
        show(twoVersions)
        scrollPanelsToEnd()
        val smooth = bounds(hasText("Smooth")).center
        tap(smooth)
        assertEquals(listOf<DetailIntent>(SetToken("pressEase", TokenValue.Option("smooth"))), intents)
        intents.clear()
        state = twoVersionsWorking
        composeRule.waitForIdle()
        scrollPanelsToEnd()
        tap(smooth)
        assertEquals(emptyList(), intents)
        composeRule.onNode(remixHeading).performScrollTo()
        listOf(save, addToCollection, shuffle, hasContentDescription("Original, version 1 of 2")).forEach {
            composeRule.onNode(it).assertIsNotEnabled()
        }
        composeRule.onNode(hasText("Blocks")).assertDoesNotExist()
        composeRule.onNode(firstColorRow).assertDoesNotExist()
        val headingTop = bounds(remixHeading).top
        val waitingPanel = with(composeRule.density) { Offset(48.dp.toPx(), screen().bottom - 48.dp.toPx()) }

        composeRule.onAllNodes(isRoot()).onFirst().performTouchInput {
            swipe(waitingPanel, waitingPanel - Offset(0f, 300f))
        }

        assertTrue(bounds(remixHeading).top < headingTop)
        assertEquals(emptyList(), intents)
        composeRule.onNodeWithText("Cancel").performClick()
        assertEquals(listOf<DetailIntent>(CancelRemix), intents)
    }

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun `on a phone in landscape a sent wish brings Cancel and the progress into view above Shuffle`() =
        assertWorkingIsInViewAfterSend(keyboardHeight = 242.dp)

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `on a small phone a sent wish brings Cancel and the progress into view above Shuffle`() =
        assertWorkingIsInViewAfterSend(keyboardHeight = 260.dp)

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `at the largest font size a sent wish brings Cancel and the progress into view above Shuffle`() {
        RuntimeEnvironment.setFontScale(2f)
        assertWorkingIsInViewAfterSend(keyboardHeight = 300.dp)
    }

    private fun assertWorkingIsInViewAfterSend(keyboardHeight: Dp) {
        engine.replyMillis = 60_000
        showWithViewModel(models = gemma())
        composeRule.onNode(wishField).performScrollTo().performClick()
        composeRule.onNode(wishField).performTextInput("like a rainy evening")
        openKeyboard(with(composeRule.density) { keyboardHeight.roundToPx() })
        composeRule.waitForIdle()

        composeRule.onNode(wishField).performImeAction()
        closeKeyboard()
        composeRule.waitForIdle()

        listOf(hasText("Cancel"), hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).forEach {
            val part = composeRule.onNode(it).fetchSemanticsNode()
            assertEquals(part.size.height.toFloat(), part.boundsInRoot.height)
            assertTrue(part.boundsInRoot.bottom <= bounds(shuffle).top)
        }
    }

    @Test
    fun `Back from the phone while Gemma works stops the remix and leaves`() {
        engine.replyMillis = 60_000
        val viewModel = showWithViewModel(models = gemma())
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithText("Calmer").performScrollTo().performClick()
        composeRule.onNodeWithText("Making it “calmer”").assertIsDisplayed()

        pressBack()
        composeRule.waitForIdle()

        assertFalse(viewModel.state.value.remix.isWorking)
        assertEquals(listOf(1, 0), listOf(backTaps, backsOutsideDetail))
    }

    private fun scrollPanelsToEnd() {
        val panels = hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
        composeRule.onNode(panels).performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy ->
            scrollBy(0f, Float.MAX_VALUE)
        }
    }

    private val borderWidth = "borderWidth" to TokenValue.Number(2)
    private val slider = SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)

    private fun slider(label: String) = slider and hasContentDescription("$label, ", substring = true)

    private fun sliderDescriptions(): List<String> = composeRule.onAllNodes(slider).fetchSemanticsNodes()
        .map { it.config[SemanticsProperties.ContentDescription].single() }

    private fun DetailUiState.withToken(name: String, value: TokenValue): DetailUiState =
        copy(recipe = recipe?.copy(tokens = recipe.tokens + (name to value)))

    private fun DetailUiState.withManifest(manifest: TemplateManifest): DetailUiState =
        copy(manifest = manifest, recipe = design?.recipe?.copy(template = manifest.id)?.resolved(manifest))

    private val title = hasText("Tidal Glass")
    private val save = hasContentDescription("Save")
    private val addToCollection = hasContentDescription("Add to collection")
    private val expand = hasContentDescription("Expand")
    private val shuffle = hasContentDescription("Shuffle")
    private val wishField = hasSetTextAction()
    private val remixButton = hasContentDescription("Remix")
    private val remixHeading = hasText("Remix")
    private val templateHeading = hasText("Template")
    private val templateLock = hasContentDescription("Lock template")
    private val play = hasContentDescription("Play")
    private val promptHeading = hasText("Prompt")
    private val promptText = hasText("Design a music player card", substring = true)
    private val includeScreenSizes = hasText("Include screen sizes")
    private val firstColorRow = hasText("Background")

    private fun bounds(matcher: SemanticsMatcher): Rect =
        composeRule.onNode(matcher).fetchSemanticsNode().boundsInRoot

    private fun screen(): Rect = composeRule.onAllNodes(isRoot()).onFirst().fetchSemanticsNode().boundsInRoot

    private fun pressBack() = composeRule.runOnUiThread {
        composeRule.activity.onBackPressedDispatcher.onBackPressed()
    }

    private fun textOf(resource: StringResource): String = runBlocking { getString(resource) }

    private fun clipboardText(): String {
        composeRule.waitForIdle()
        val clipboard = composeRule.activity.getSystemService(ClipboardManager::class.java)
        return clipboard.primaryClip?.getItemAt(0)?.text.toString()
    }

    private fun musicCard(includeScreenSizes: Boolean = true): DetailUiState {
        val design = sampleDesign(1, "Tidal Glass")
        return DetailUiState(
            design = design,
            recipe = design.recipe.resolved(musicCard03),
            manifest = musicCard03,
            prompt = compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes),
            includeScreenSizes = includeScreenSizes,
            isLoading = false,
        )
    }

    private fun musicCardInOneCollection(): DetailUiState {
        val musicCard = musicCard()
        return musicCard.copy(design = musicCard.design?.copy(isSaved = true, collectionCount = 1))
    }

    private fun showRecipe(template: String, slots: Map<String, String>) {
        val recipe = Recipe(template, title = "Quiet Orchard", slots = slots, tokens = emptyMap(), tags = emptyList())
        show(DetailUiState(design = Design(DesignId(1), recipe), recipe = recipe, isLoading = false))
    }

    private fun promptLayout(): TextLayoutResult = textLayout(promptText)

    private fun textLayout(matcher: SemanticsMatcher): TextLayoutResult =
        composeRule.onNode(matcher).fetchSemanticsNode().textLayout()

    private fun SemanticsNode.textLayout(): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.single()
    }

    private fun touchPrompt(text: String) =
        touchPrompt(promptLayout().layoutInput.text.indexOf(text)) { center }

    private fun touchPrompt(index: Int, position: Rect.() -> Offset) {
        scrollPromptTo(index)
        val character = promptLayout().getBoundingBox(index)
        composeRule.onNode(promptText).performTouchInput { click(character.position()) }
    }

    private fun scrollPromptTo(index: Int) {
        val character = promptTop() + promptLayout().getBoundingBox(index).center.y
        val middle = bounds(hasScrollAction()).center.y
        composeRule.onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy ->
            scrollBy(0f, character - middle)
        }
        composeRule.waitForIdle()
    }

    private fun promptTop(): Float = composeRule.onNode(promptText).fetchSemanticsNode().positionInRoot.y

    private fun phrases(): List<PromptSegment.Phrase> =
        state.prompt?.segments.orEmpty().filterIsInstance<PromptSegment.Phrase>()

    private fun promptState(): String? =
        composeRule.onNode(promptText).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    private fun phraseColors(): List<Pair<Color, Color>> {
        val layout = promptLayout()
        val pixels = composeRule.onNode(promptText).captureToImage().toPixelMap()
        return layout.layoutInput.text.spanStyles.map { phrase ->
            val box = layout.phraseBoxes(TextRange(phrase.start, phrase.end)).first()
            val aboveLetters = box.topCenter + Offset(0f, 3f)
            pixels[aboveLetters.x.roundToInt(), aboveLetters.y.roundToInt()] to phrase.item.color
        }
    }

    private fun viewModel(
        designs: FakeDesignRepository = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass"))),
        models: FakeModelRepository = FakeModelRepository(),
    ): DetailViewModel {
        val templates = FakeTemplateRepository()
        val rateDesign = RateDesign(designs, FakeCollectionRepository(), templates, FakeTasteRepository())
        val remixDesign = RemixDesign(ModelSession(engine, models), designs, templates)
        return DetailViewModel(
            designs,
            templates,
            ShuffleDesign(templates),
            FindOtherDesigns(templates),
            rateDesign,
            remixDesign,
            models,
            DetailNavKey(DesignId(1)),
        )
    }

    private fun showWithViewModel(
        designs: FakeDesignRepository = FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass"))),
        models: FakeModelRepository = FakeModelRepository(),
    ): DetailViewModel = viewModel(designs, models).also { show(it) }

    private fun gemma() = FakeModelRepository(listOf(arrangingModel), allModels = listOf(arrangingModel))

    private fun show(viewModel: DetailViewModel) = composeRule.setContent {
        BackHandler { backsOutsideDetail++ }
        MotifTheme {
            DetailScreen(
                viewModel = viewModel,
                onNavigate = {},
                onGoBack = { backTaps++ },
                onLeaveMissingDesign = { timesLeft++ },
            )
        }
    }

    private fun show(shown: DetailUiState, tabletopFold: Rect? = null) {
        state = shown
        composeRule.setContent {
            BackHandler { backsOutsideDetail++ }
            MotifTheme {
                colors = MaterialTheme.colorScheme
                Content(state, tabletopFold)
            }
        }
    }

    @Composable
    private fun Content(
        state: DetailUiState,
        tabletopFold: Rect? = null,
        modifier: Modifier = Modifier,
    ) = DetailContent(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        tabletopFold = tabletopFold,
        onIntent = intents::add,
        modifier = modifier,
    )
}
