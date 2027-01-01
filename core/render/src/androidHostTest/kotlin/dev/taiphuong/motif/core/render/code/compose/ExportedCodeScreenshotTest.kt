package dev.taiphuong.motif.core.render.code.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.core.render.blocks.rememberCountLines
import dev.taiphuong.motif.core.render.blocks.withFontOf
import dev.taiphuong.motif.core.render.code.ExportedDesign
import dev.taiphuong.motif.core.render.code.exportedDesigns
import dev.taiphuong.motif.core.render.designTextStyle
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.guessLinesInWidestFont
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.blocks.placeBlocks
import exported.biscuit.BiscuitAlert
import exported.brutalist.Brutalist
import exported.cta.CallToActionButtonPair
import exported.glass.Glass
import exported.hive.HiveBar
import exported.karaoke.KaraokeNight
import exported.moon.MoonSleep
import exported.music.MusicPlayerCard
import exported.playful.Playful
import exported.retro.Retro
import exported.sampler.SampleCard
import exported.special.CashX
import exported.water.HighWater
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

private const val GAP = 40
private const val TEMPLATE_WIDTH = 360
private const val TEMPLATE_HEIGHT = 450

private val exportedCode: Map<String, @Composable () -> Unit> = mapOf(
    "playful" to { Playful() },
    "glass" to { Glass() },
    "brutalist" to { Brutalist() },
    "retro" to { Retro() },
    "special" to { CashX() },
    "karaoke" to { KaraokeNight() },
    "moon" to { MoonSleep() },
    "water" to { HighWater() },
    "biscuit" to { BiscuitAlert() },
    "hive" to { HiveBar() },
    "cta" to { CallToActionButtonPair() },
    "music" to { MusicPlayerCard() },
    "sampler" to { SampleCard() },
)

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ExportedCodeScreenshotTest(private val design: ExportedDesign) {
    private val widthDp = design.recipe.blocks?.let { pageSizeOf(it.type).width.toInt() } ?: TEMPLATE_WIDTH

    init {
        val windowWidth = 2 * widthDp + GAP
        val windowHeight = design.fullHeight(guessLinesInWidestFont)
        val orientation = if (windowWidth > windowHeight) "land" else "port"
        RuntimeEnvironment.setQualifiers("w${windowWidth}dp-h${windowHeight}dp-$orientation-xhdpi")
    }

    @get:Rule
    val composeRule = createComposeRule()

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun `the exported code looks like the app and has the same texts in the same order`() {
        composeRule.setContent { AppBesideExportedCode() }
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()

        composeRule.onRoot().captureRoboImage("src/screenshots/androidHostTest/exported.${design.name}.png")
        assertEquals(textsIn("app"), textsIn("exported"))
    }

    @Composable
    private fun AppBesideExportedCode() {
        val heightDp = design.fullHeightInItsFont()
        Row(
            modifier = Modifier.fillMaxSize().background(Color.White).drawBehind { drawnFrame.intValue },
            horizontalArrangement = Arrangement.spacedBy(GAP.dp),
        ) {
            Box(Modifier.size(widthDp.dp, heightDp.dp).testTag("app")) {
                DesignView(design.recipe, highlightedToken = null, Modifier.fillMaxSize())
            }
            Box(Modifier.size(widthDp.dp, heightDp.dp).testTag("exported")) { exportedCode.getValue(design.name)() }
        }
    }

    private fun textsIn(tag: String): List<String> = composeRule
        .onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Text) and hasAnyAncestor(hasTestTag(tag)),
            useUnmergedTree = true,
        )
        .fetchSemanticsNodes()
        .map { node -> node.config[SemanticsProperties.Text].joinToString("") }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun designs(): List<Array<Any>> = exportedDesigns.map { arrayOf(it) }
    }
}

private fun ExportedDesign.fullHeight(countLines: CountLines): Int {
    val arrangement = recipe.blocks ?: return TEMPLATE_HEIGHT
    val size = pageSizeOf(arrangement.type)
    val space = recipe.toDesignTokens().space.value.roundToInt()
    val page = placeBlocks(arrangement, space, size.width, size.height, countLines)
    return ceil(size.height / minOf(page.scale, 1f)).toInt()
}

@Composable
private fun ExportedDesign.fullHeightInItsFont(): Int {
    val textStyle = designTextStyle.withFontOf(recipe.toDesignTokens())
    var height = 0
    CompositionLocalProvider(LocalTextStyle provides textStyle) { height = fullHeight(rememberCountLines()) }
    return height
}
