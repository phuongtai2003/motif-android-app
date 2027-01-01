package dev.taiphuong.motif.core.render

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.render.widget.clockAt
import dev.taiphuong.motif.core.render.widget.sampleDay
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.readableTokens
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.rule.withRandomLooks
import java.io.File
import kotlin.random.Random
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SHEETS_FOLDER_VARIABLE = "MOTIF_THEME_SHEETS"
private const val SHEET_TAG = "sheet"
private const val PNG_QUALITY = 100
private const val SEED = 9
private const val COMPONENTS_IN_ROW = 7

private val screenWidth = 360.dp
private val componentWidth = 200.dp
private val pageOfWidget = DpSize(358.dp, 734.dp)
private val gap = 16.dp
private val paper = Color(0xFFFCFAF0)

private val looksWithLeastRoom = listOf(
    BlockLook.HEADING_MARKER,
    BlockLook.TEXT_QUOTE,
    BlockLook.CAPTION_CHIP,
    BlockLook.BIG_VALUE_FILLED,
    BlockLook.TWO_SIDES_FILLED,
    BlockLook.LINES_MARKER,
    BlockLook.PICTURE_SCENE,
    BlockLook.LIST_CARDS,
    BlockLook.TABLE_HEADER,
    BlockLook.RING_THIN,
    BlockLook.STARS_NUMBER,
    BlockLook.BUTTON_SHADOW,
    BlockLook.SECOND_BUTTON_SOFT,
    BlockLook.CHOICE_JOINED,
).associateBy { it.kind }

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1540dp-h1740dp-xhdpi")
class ReadyMadeSheetsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var shownRecipes by mutableStateOf(emptyList<Recipe>())
    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun `three sheets for each theme are drawn when a folder is named`() {
        val path = System.getenv(SHEETS_FOLDER_VARIABLE).orEmpty()
        assumeTrue("$SHEETS_FOLDER_VARIABLE names no folder", path.isNotEmpty())
        val folder = File(path)
        require(folder.isAbsolute) { "$SHEETS_FOLDER_VARIABLE needs an absolute path, not \"$path\"." }
        folder.mkdirs()

        composeRule.setContent {
            key(shownRecipes) { SheetPicture(shownRecipes, Modifier.drawBehind { drawnFrame.intValue }) }
        }
        readyMadeByTheme.forEach { (theme, designs) ->
            drawSheet(recipesInRandomLooks(designs), folder.resolve("ready-made-$theme.png"))
            drawSheet(recipesWithLeastRoom(designs), folder.resolve("ready-made-$theme-wide.png"))
            val widgets = recipesInRandomLooks(readyMadeWidgetsByTheme.getValue(theme))
            drawSheet(widgets, folder.resolve("ready-made-$theme-widgets.png"))
        }
    }

    private fun drawSheet(recipes: List<Recipe>, file: File) {
        shownRecipes = recipes
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
        recipes.forEach { composeRule.onNodeWithTag(it.title).assertIsDisplayed() }
        val picture = composeRule.onNodeWithTag(SHEET_TAG).captureToImage().asAndroidBitmap()
        file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
    }
}

internal fun recipesInRandomLooks(designs: List<ReadyMade>): List<Recipe> {
    val random = Random(SEED + designs.first().theme.hashCode())
    val styles = presetsOfApp.styles.inTurn(designs.size, random)
    val tones = presetsOfApp.tones.inTurn(designs.size, random)
    return designs.zip(styles.zip(tones)) { design, (style, tone) ->
        design.toRecipe(design.blocks.withRandomLooks(style, random), randomTokens(style, tone, random))
    }
}

private fun <T> List<T>.inTurn(count: Int, random: Random): List<T> = List(count) { this[it % size] }.shuffled(random)

private fun randomTokens(style: StylePreset, tone: TonePreset, random: Random): Map<String, TokenValue> =
    defaultTokens + tone.palettes.random(random).colors + style.ranges.mapValues { (token, range) ->
        when (range) {
            is TokenSpec.Number -> TokenValue.Number((range.min..range.max).random(random))
            is TokenSpec.Option -> TokenValue.Option(range.options.random(random))
            TokenSpec.Color -> defaultTokens.getValue(token)
        }
    }

internal fun recipesWithLeastRoom(designs: List<ReadyMade>): List<Recipe> = designs.map { design ->
    val tokens = defaultTokens + ("font" to TokenValue.Option("mono")) + ("space" to TokenValue.Number(24))
    design.toRecipe(design.blocks.withLooks(looksWithLeastRoom), tokens)
}

private fun BlockArrangement.withLooks(looks: Map<BlockKind, BlockLook>) = copy(
    looks = looks.filterKeys {
        it in kinds
    },
)

private fun ReadyMade.toRecipe(blocks: BlockArrangement, tokens: Map<String, TokenValue>) =
    Recipe(ARRANGED_TEMPLATE, title, emptyMap(), readableTokens(tokens), tags = listOf(theme), blocks)

@Composable
private fun SheetPicture(recipes: List<Recipe>, modifier: Modifier = Modifier) {
    val (screens, components) = recipes.partition { it.blocks?.type == ComponentType.SCREEN }
    Column(
        modifier = modifier.testTag(SHEET_TAG).fillMaxWidth().background(paper).padding(gap),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        DesignRow(screens, screenWidth)
        components.chunked(COMPONENTS_IN_ROW).forEach { DesignRow(it, componentWidth) }
    }
}

@Composable
private fun DesignRow(recipes: List<Recipe>, width: Dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
        recipes.forEach { NamedDesign(it, width) }
    }
}

@Composable
private fun NamedDesign(recipe: Recipe, width: Dp) {
    val blocks = checkNotNull(recipe.blocks)
    val size = if (blocks.widget == null) designPageSize(blocks.type) else pageOfWidget
    Column(Modifier.width(width).testTag(recipe.title), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CompositionLocalProvider(LocalDesignMoves provides false, LocalClock provides clockAt(sampleDay)) {
            LiveDesign(
                recipe = recipe,
                size = size,
                modifier = Modifier.size(width, size.height * (width / size.width)).clip(RoundedCornerShape(16.dp)),
            )
        }
        Text(recipe.title)
    }
}
