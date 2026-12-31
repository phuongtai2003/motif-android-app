package dev.taiphuong.motif.core.render.blocks

import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

internal enum class BlocksStyle(
    val surfaceAlpha: Int = 100,
    val blur: Int = 0,
    val radius: Int,
    val borderWidth: Int = 0,
    val space: Int,
    val font: String = "sans",
) {
    MINIMAL(radius = 12, space = 20),
    PLAYFUL(radius = 32, space = 18),
    PLAYFUL_WITH_BORDER(radius = 30, borderWidth = 3, space = 18),
    BRUTALIST(radius = 2, borderWidth = 4, space = 16),
    EDITORIAL(radius = 3, space = 28, font = "serif"),
    RETRO(radius = 8, borderWidth = 2, space = 18, font = "mono"),
    GLASS(surfaceAlpha = 20, blur = 24, radius = 28, borderWidth = 1, space = 20),
    FUTURISTIC(surfaceAlpha = 45, blur = 16, radius = 14, borderWidth = 1, space = 18),
}

internal data class BlocksPalette(
    val bg: String,
    val surface: String,
    val primary: String,
    val accent: String,
    val text: String,
)

internal val midnight = BlocksPalette("#1B1333", "#2C214D", "#C7A0FF", "#C2683A", "#F3EDFF")
internal val warm = BlocksPalette("#FFF4EC", "#FFFFFF", "#C8452B", "#F2A541", "#2B1712")
internal val cool = BlocksPalette("#D6F1EC", "#FFFFFF", "#0B7A75", "#5B7FF0", "#0C2B2A")
internal val pastel = BlocksPalette("#FBEFF5", "#FFFFFF", "#8E7CC3", "#F7B7C8", "#33293F")

private class SampleLook(val style: BlocksStyle, val palette: BlocksPalette, vararg val looks: BlockLook)

private val sampleLooks = mapOf(
    "Drum Room" to SampleLook(
        BlocksStyle.PLAYFUL_WITH_BORDER,
        BlocksPalette("#0E4467", "#195A83", "#6FD0F5", "#6C63E0", "#EFF9FF"),
        BlockLook.KEYS_OUTLINED,
    ),
    "Harbor Lift" to SampleLook(
        BlocksStyle.MINIMAL,
        BlocksPalette("#141414", "#282828", "#F2F2F2", "#8C8C8C", "#F5F5F5"),
        BlockLook.BIG_VALUE_COLORED,
        BlockLook.KEYS_ROUND,
    ),
    "Night Train" to SampleLook(
        BlocksStyle.GLASS,
        midnight,
        BlockLook.HEADING_LARGE,
        BlockLook.TWO_SIDES_LINE,
        BlockLook.TABLE_HEADER,
    ),
    "Karaoke Night" to SampleLook(
        BlocksStyle.EDITORIAL,
        BlocksPalette("#14061F", "#280F3D", "#FF3D9A", "#2E6BFF", "#FDF2FF"),
        BlockLook.LINES_LARGE,
        BlockLook.PLAYER_SOUND,
        BlockLook.CAPTION_CAPITALS,
    ),
    "Moon Sleep" to SampleLook(
        BlocksStyle.MINIMAL,
        BlocksPalette("#0A1C24", "#15303B", "#5CC9BE", "#A9762F", "#E8F6F6"),
        BlockLook.RING_THICK,
        BlockLook.BARS_SLIM,
        BlockLook.LIST_LINES,
    ),
    "Ramen Timer" to SampleLook(
        BlocksStyle.PLAYFUL,
        warm,
        BlockLook.PICTURE_SCENE,
        BlockLook.PROGRESS_WAVE,
    ),
    "Garden Chat" to SampleLook(
        BlocksStyle.RETRO,
        BlocksPalette("#DDF5E8", "#FFFFFF", "#6DBB9A", "#FFC9A3", "#21382E"),
        BlockLook.HEADING_LARGE,
        BlockLook.CHAT_BUBBLES,
    ),
    "Third Quarter" to SampleLook(
        BlocksStyle.BRUTALIST,
        BlocksPalette("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
        BlockLook.TWO_SIDES_FILLED,
        BlockLook.CURVE_AREA,
        BlockLook.BUTTON_SHADOW,
        BlockLook.CAPTION_CHIP,
    ),
    "High Water" to SampleLook(
        BlocksStyle.PLAYFUL,
        BlocksPalette("#EAF2F8", "#FFFFFF", "#1F6FB2", "#3BB7B0", "#10222F"),
        BlockLook.HEADING_LARGE,
        BlockLook.PICTURE_FLOWER,
        BlockLook.BIG_VALUE_COLORED,
        BlockLook.CURVE_AREA,
        BlockLook.STARS_NUMBER,
        BlockLook.TAGS_FILLED,
        BlockLook.BUTTON_FILLED,
    ),
    "Lisbon Bag" to SampleLook(
        BlocksStyle.MINIMAL,
        BlocksPalette("#EFE8DC", "#FBF7EF", "#6B7A3A", "#B5653A", "#2A2418"),
        BlockLook.HEADING_COLORED,
        BlockLook.CHECKLIST_CIRCLES,
        BlockLook.PROGRESS_STEPS,
    ),
    "Biscuit Alert" to SampleLook(
        BlocksStyle.PLAYFUL_WITH_BORDER,
        BlocksPalette("#DDF5E8", "#FFFFFF", "#6DBB9A", "#FFC9A3", "#21382E"),
        BlockLook.PICTURE_FLOWER,
        BlockLook.TAGS_FILLED,
    ),
    "Ring Ring" to SampleLook(
        BlocksStyle.BRUTALIST,
        BlocksPalette("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
        BlockLook.BUTTON_SHADOW,
        BlockLook.SECOND_BUTTON_UNDERLINED,
    ),
    "Leaf Finder" to SampleLook(
        BlocksStyle.MINIMAL,
        BlocksPalette("#E3CDB6", "#F7EBDD", "#96472B", "#C98A2B", "#33201A"),
        BlockLook.FIELD_LINE,
    ),
    "Porch Light" to SampleLook(
        BlocksStyle.FUTURISTIC,
        BlocksPalette("#0E4467", "#195A83", "#6FD0F5", "#6C63E0", "#EFF9FF"),
    ),
    "Hive Bar" to SampleLook(
        BlocksStyle.PLAYFUL,
        warm,
        BlockLook.NAVIGATION_FLOATING,
    ),
    "Rainy Bus Songs" to SampleLook(
        BlocksStyle.EDITORIAL,
        BlocksPalette("#EFE8DC", "#FBF7EF", "#6B7A3A", "#B5653A", "#2A2418"),
        BlockLook.LIST_LINES,
        BlockLook.HEADING_LARGE,
    ),
    "Beam Count" to SampleLook(
        BlocksStyle.RETRO,
        cool,
        BlockLook.BARS_SOLID,
    ),
    "Warm Oven" to SampleLook(
        BlocksStyle.MINIMAL,
        midnight,
        BlockLook.LOADER_WAVE,
    ),
    "Bell Day" to SampleLook(
        BlocksStyle.PLAYFUL,
        pastel,
        BlockLook.CALENDAR_CIRCLE,
    ),
    "Quiet Branch" to SampleLook(
        BlocksStyle.MINIMAL,
        BlocksPalette("#3B1613", "#5A2620", "#FF8A4C", "#D93A3A", "#FFEFE2"),
        BlockLook.PICTURE_CIRCLE,
    ),
)

internal val sampleRecipes: List<Recipe> = sampleBlocks.map { sample ->
    val sampleLook = sampleLooks.getValue(sample.title)
    val looks = sampleLook.looks.associateBy { it.kind }
    arrangedRecipe(sample.arrangement.copy(looks = looks), sampleLook.style, sampleLook.palette, sample.title)
}

internal fun arrangedRecipe(
    arrangement: BlockArrangement,
    style: BlocksStyle,
    palette: BlocksPalette,
    title: String = "Sample",
): Recipe = Recipe(
    template = "arranged",
    title = title,
    slots = emptyMap(),
    tokens = mapOf(
        "bg" to TokenValue.Color(palette.bg),
        "surface" to TokenValue.Color(palette.surface),
        "primary" to TokenValue.Color(palette.primary),
        "accent" to TokenValue.Color(palette.accent),
        "text" to TokenValue.Color(palette.text),
        "surfaceAlpha" to TokenValue.Number(style.surfaceAlpha),
        "blur" to TokenValue.Number(style.blur),
        "radius" to TokenValue.Number(style.radius),
        "borderWidth" to TokenValue.Number(style.borderWidth),
        "space" to TokenValue.Number(style.space),
        "font" to TokenValue.Option(style.font),
    ),
    tags = emptyList(),
    blocks = arrangement,
)
