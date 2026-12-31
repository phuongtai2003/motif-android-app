package dev.taiphuong.motif.core.render.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.core.render.LocalDesignMoves
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.fitIntoPage
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Recipe

private const val SHEET_COLUMNS = 4
private const val SHEET_CELL_WIDTH = 360
private const val SHEET_CELL_HEIGHT = 300

internal class BlocksPicture(
    val name: String,
    val widthDp: Int,
    val heightDp: Int,
    val density: Float,
    val content: @Composable (Modifier) -> Unit,
) {
    override fun toString(): String = name
}

private val exampleLines = mapOf(
    BlockKind.HEADING to "title: Rest the eggs in ice water",
    BlockKind.TEXT to "text: Two minutes are enough. The shell comes off in one piece.",
    BlockKind.CAPTION to "label: Session 4, take 2",
    BlockKind.BIG_VALUE to "big: 2.4 m | High tide",
    BlockKind.TWO_SIDES to "versus: Owls | 58 | Foxes | 55",
    BlockKind.LINES to
        "lines: We left the light on | and danced until the milk was cold | the neighbors sang along",
    BlockKind.PICTURE to "art: 🍜",
    BlockKind.LIST to "item: 🥁 | Kick | Deep and dry | 100\nitem: 🔔 | Hi-hat | Soft, every eighth | 50",
    BlockKind.CHECKLIST to "check: Passport and tickets | done\ncheck: Swimsuit | open",
    BlockKind.TABLE to
        "cells: Coach | Berth | Platform\ncells: 14 | 32, lower | 19\ncells: 15 | 7, upper | 19",
    BlockKind.TAGS to "tags: Duet | Slow | Key of G",
    BlockKind.CHAT to "them: The tomatoes are red.\nme: How many?",
    BlockKind.BARS to "bars: 12 18 9 22 31 54 47",
    BlockKind.CURVE to "curve: 2 5 4 8 7 11 9 14 12",
    BlockKind.RING to "ring: 82 | 7 h 12 min",
    BlockKind.PROGRESS to "progress: 60 | 3 of 5 packed | Friday",
    BlockKind.PLAYER to "player: 46 | 1:32 | 3:20",
    BlockKind.STARS to "stars: 4",
    BlockKind.BUTTON to "button: Play the loop",
    BlockKind.SECOND_BUTTON to "link: New beat",
    BlockKind.FIELD to "input: Write to Grandma",
    BlockKind.SWITCH to "switch: Light until sunrise | on",
    BlockKind.SLIDER to "slider: Tempo | 64",
    BlockKind.STEPPER to "stepper: Eggs | 4",
    BlockKind.KEYS to "keys: 1 | 2 | 3\nkeys: 4 | 5 | 6",
    BlockKind.CHOICE to "choice: Day | Week | Month",
    BlockKind.CALENDAR to "days: May | 14",
    BlockKind.NAVIGATION to "nav: 🐝 Hives | 🍯 Honey | 🌼 Blooms",
    BlockKind.LOADER to "loader: Heating the oven",
)

private val narrowLines = mapOf(
    BlockKind.RING to "ring: 82 | 7 h || title: Sleep",
    BlockKind.CALENDAR to "days: May | 14 || text: The bells ring at noon.",
)

private val longTexts = """
    title: The complete plan for the summer party at the old harbor warehouse
    text: Everybody brings one thing to eat and one thing to sit on. The music starts when the first boat is back, and it stops when the last neighbor asks for quiet.
    item: 🥗 | Potato salad without mayonnaise | Enough for twenty-five people | Magdalena
    item: 🪑 | Folding chairs from the school | They need them back on Monday | Sebastian
    item: 🎺 | The brass band from upstairs | Only until ten in the evening | Wilhelmina
    check: Ask the harbor master about the key | done
    check: Buy ice, more than last year | open
    button: Send the plan to everybody
    link: Change it once more
""".trimIndent()

internal val blocksPictures: List<BlocksPicture> =
    listOf(
        lookSheet("looks_to_read", kindsBetween(BlockKind.HEADING, BlockKind.CHAT), BlocksStyle.PLAYFUL, warm),
        lookSheet("looks_with_numbers", kindsBetween(BlockKind.BARS, BlockKind.STARS), BlocksStyle.MINIMAL, cool),
        lookSheet("looks_to_touch", kindsBetween(BlockKind.BUTTON, BlockKind.LOADER), BlocksStyle.PLAYFUL, pastel),
        lookSheet("looks_side_by_side", narrowLines.keys, BlocksStyle.PLAYFUL, warm, narrowLines),
    ) +
        sampleRecipes.map { recipe ->
            val size = pageSizeOf(checkNotNull(recipe.blocks).type)
            val name = "sample_${recipe.title.lowercase().replace(' ', '_')}"
            designPicture(name, recipe, size.width.toInt(), size.height.toInt(), density = 2f)
        } +
        listOf(
            sizePicture("size_phone", widthDp = 412, heightDp = 915, density = 2f),
            sizePicture("size_foldable", widthDp = 670, heightDp = 840, density = 1.5f),
            sizePicture("size_tablet", widthDp = 1280, heightDp = 800, density = 1.5f),
            sizePicture("size_turned_phone", widthDp = 800, heightDp = 360, density = 2f),
            BlocksPicture("grid_cells", widthDp = 392, heightDp = 249, density = 2f) { GridCells(it) },
            longTextsPicture("long_texts_serif", BlocksStyle.EDITORIAL, pastel, BlockLook.LIST_STICKERS),
            longTextsPicture("long_texts_mono", BlocksStyle.RETRO, cool, BlockLook.LIST_CARDS),
        )

private fun designPicture(name: String, recipe: Recipe, widthDp: Int, heightDp: Int, density: Float) =
    BlocksPicture(name, widthDp, heightDp, density) { modifier ->
        CompositionLocalProvider(LocalDesignMoves provides false) {
            DesignView(recipe, highlightedToken = null, modifier.fillMaxSize())
        }
    }

private fun sizePicture(name: String, widthDp: Int, heightDp: Int, density: Float): BlocksPicture =
    designPicture(name, sampleRecipes.first { it.title == "Night Train" }, widthDp, heightDp, density)

private fun longTextsPicture(name: String, style: BlocksStyle, palette: BlocksPalette, listLook: BlockLook) =
    designPicture(
        name = name,
        recipe = arrangedRecipe(
            arrangement = checkNotNull(readBlocks(longTexts, ComponentType.SCREEN))
                .copy(looks = mapOf(BlockKind.LIST to listLook))
                .fitIntoPage(),
            style = style,
            palette = palette,
        ),
        widthDp = 360,
        heightDp = 740,
        density = 2f,
    )

private fun kindsBetween(first: BlockKind, last: BlockKind): Set<BlockKind> =
    BlockKind.entries.filter { it in first..last }.toSet()

private fun lookSheet(
    name: String,
    kinds: Set<BlockKind>,
    style: BlocksStyle,
    palette: BlocksPalette,
    lines: Map<BlockKind, String> = exampleLines,
): BlocksPicture {
    val looks = BlockLook.entries.filter { it.kind in kinds }
    val rows = (looks.size + SHEET_COLUMNS - 1) / SHEET_COLUMNS
    return BlocksPicture(
        name = name,
        widthDp = SHEET_COLUMNS * SHEET_CELL_WIDTH,
        heightDp = rows * SHEET_CELL_HEIGHT,
        density = 1.5f,
    ) { modifier ->
        FlowRow(modifier.fillMaxSize().background(Color.White), maxItemsInEachRow = SHEET_COLUMNS) {
            looks.forEach { look -> LookCell(look, style, palette, lines.getValue(look.kind)) }
        }
    }
}

@Composable
private fun LookCell(look: BlockLook, style: BlocksStyle, palette: BlocksPalette, lines: String) {
    val arrangement = readBlocks(lines, ComponentType.LIST)
        ?.let { BlockArrangement(it.type, it.rows, looks = mapOf(look.kind to look)) }
    Column(Modifier.size(SHEET_CELL_WIDTH.dp, SHEET_CELL_HEIGHT.dp)) {
        Text(look.name, Modifier.padding(horizontal = 24.dp, vertical = 4.dp), Color.Black, fontSize = 13.sp)
        CompositionLocalProvider(LocalDesignMoves provides false) {
            DesignView(
                recipe = arrangedRecipe(checkNotNull(arrangement), style, palette),
                highlightedToken = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun GridCells(modifier: Modifier) {
    Row(modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Ramen Timer", "Ring Ring").forEach { title ->
            DesignPreview(sampleRecipes.first { it.title == title }, Modifier.width(180.dp))
        }
    }
}
