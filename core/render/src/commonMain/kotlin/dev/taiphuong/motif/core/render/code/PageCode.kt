package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.blocks.Frame
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.gapBetweenBlocks
import dev.taiphuong.motif.domain.design.blocks.pageParts
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import kotlin.math.roundToInt

private const val FREE_ROOM = "Spacer(Modifier.weight(1f))"

private class PlacedGroup(val rows: List<List<PlacedBlock>>, val panel: Frame?) {
    val top: Float = panel?.y ?: rows.first().minOf { it.frame.y }
    val bottom: Float = panel?.let { it.y + it.height } ?: rows.last().maxOf { it.frame.y + it.frame.height }
}

internal class PageCode(
    private val arrangement: BlockArrangement,
    private val page: BlockPage,
    private val tokens: DesignTokens,
    private val callsOf: (PlacedBlock) -> List<String>,
) {
    private val gap = gapBetweenBlocks(tokens.space.value.roundToInt()).roundToInt()

    fun lines(): List<String> {
        val blocks = page.blocks.iterator()
        val panels = page.panels.iterator()
        val parts = arrangement.pageParts()
        val intro = parts.intro.placed(blocks, panels)
        val middle = parts.middle.placed(blocks, panels)
        val closing = parts.closing.placed(blocks, panels)
        return if (arrangement.type == ComponentType.SCREEN) {
            screen(intro, middle, closing, parts.isMiddleCentered)
        } else {
            component(intro + middle + closing)
        }
    }

    private fun List<List<BlockRow>>.placed(
        blocks: Iterator<PlacedBlock>,
        panels: Iterator<Frame>,
    ): List<PlacedGroup> = map { rows ->
        PlacedGroup(
            rows = rows.map { row -> row.blocks.map { blocks.next() } },
            panel = if (rows.first().isOnPanel) panels.next() else null,
        )
    }

    private fun screen(
        intro: List<PlacedGroup>,
        middle: List<PlacedGroup>,
        closing: List<PlacedGroup>,
        isMiddleCentered: Boolean,
    ): List<String> {
        val roomAroundMiddle = when {
            intro.isNotEmpty() && closing.isNotEmpty() -> "Modifier.padding(vertical = $gap.dp)"
            intro.isNotEmpty() -> "Modifier.padding(top = $gap.dp)"
            closing.isNotEmpty() -> "Modifier.padding(bottom = $gap.dp)"
            else -> null
        }
        val middleLines = when {
            middle.isEmpty() -> listOf("Spacer(Modifier.height($gap.dp))")
            isMiddleCentered -> listOf(FREE_ROOM) + column(middle, roomAroundMiddle)
            else -> column(middle, roomAroundMiddle)
        }
        val modifier = """
            modifier = modifier
                .fillMaxSize()
                .background(Background)
                .verticalScroll(rememberScrollState())
                .wrapContentWidth()
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .padding(24.dp),
        """.trimIndent().lines()
        return linesInside(
            call = listOf("Column(") + modifier.indented() + ")",
            content = column(intro) + middleLines + FREE_ROOM + column(closing),
        )
    }

    private fun component(groups: List<PlacedGroup>): List<String> {
        val modifier = """
            modifier = modifier
                .width(${pageSizeOf(arrangement.type).width.roundToInt()}.dp)
                .background(Background)
                .padding(24.dp),
        """.trimIndent().lines()
        val arrangement = listOfNotNull(gapIn(groups)?.let { "verticalArrangement = Arrangement.spacedBy($it.dp)," })
        return linesInside(
            call = listOf("Column(") + (modifier + arrangement).indented() + ")",
            content = groups.flatMap(::group),
        )
    }

    private fun column(groups: List<PlacedGroup>, modifier: String? = null): List<String> {
        val content = groups.flatMap(::group)
        val spacing = gapIn(groups)?.let { "verticalArrangement = Arrangement.spacedBy($it.dp)" }
        val arguments = listOfNotNull(modifier, spacing)
        return if (arguments.isEmpty()) content else linesInside("Column(${arguments.joinToString()})", content)
    }

    private fun gapIn(groups: List<PlacedGroup>): Int? =
        groups.zipWithNext { above, below -> (below.top - above.bottom).roundToInt() }.firstOrNull()

    private fun group(group: PlacedGroup): List<String> {
        val rows = group.rows.flatMap(::row)
        return if (group.panel == null) rows else linesInside(panelCall(group.panel, page, tokens), rows)
    }

    private fun row(blocks: List<PlacedBlock>): List<String> {
        if (blocks.size == 1) return callsOf(blocks.single())
        val (first, second) = blocks.map { it.frame }
        val narrowest = minOf(first.width, second.width)
        val areEqual = first.width.roundToInt() == second.width.roundToInt()
        val content = blocks.flatMap { placed ->
            val isNarrow = !areEqual && placed.frame.width == narrowest
            val width = if (isNarrow) "width(${narrowest.roundToInt()}.dp)" else "weight(1f)"
            linesInside("Box(Modifier.$width)", callsOf(placed))
        }
        val arrangement = """
            horizontalArrangement = Arrangement.spacedBy(${(second.x - first.x - first.width).roundToInt()}.dp),
            verticalAlignment = Alignment.CenterVertically,
        """.trimIndent().lines()
        return linesInside(listOf("Row(") + arrangement.indented() + ")", content)
    }
}
