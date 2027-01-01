package dev.taiphuong.motif.core.render.code.compose

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.code.PlacedGroup
import dev.taiphuong.motif.core.render.code.PlacedPage
import dev.taiphuong.motif.core.render.code.PlacedRow
import dev.taiphuong.motif.core.render.code.gapBetweenGroups
import dev.taiphuong.motif.core.render.code.indented
import dev.taiphuong.motif.core.render.code.linesInside
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import kotlin.math.roundToInt

private const val FREE_ROOM = "Spacer(Modifier.weight(1f))"

internal class PageCode(
    private val type: ComponentType,
    private val placed: PlacedPage,
    private val tokens: DesignTokens,
    private val callsOf: (PlacedBlock) -> List<String>,
) {
    fun lines(): List<String> = if (type == ComponentType.SCREEN) screen() else component()

    private fun screen(): List<String> {
        val roomAroundMiddle = placed.edgesOfMiddleWithGap?.let { "Modifier.padding($it = ${placed.gap}.dp)" }
        val middleLines = when {
            placed.middle.isEmpty() -> listOf("Spacer(Modifier.height(${placed.gap}.dp))")
            placed.isMiddleCentered -> listOf(FREE_ROOM) + column(placed.middle, roomAroundMiddle)
            else -> column(placed.middle, roomAroundMiddle)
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
            content = column(placed.intro) + middleLines + FREE_ROOM + column(placed.closing),
        )
    }

    private fun component(): List<String> {
        val groups = placed.intro + placed.middle + placed.closing
        val modifier = """
            modifier = modifier
                .width(${pageSizeOf(type).width.roundToInt()}.dp)
                .background(Background)
                .padding(24.dp),
        """.trimIndent().lines()
        val arrangement =
            listOfNotNull(groups.gapBetweenGroups()?.let { "verticalArrangement = Arrangement.spacedBy($it.dp)," })
        return linesInside(
            call = listOf("Column(") + (modifier + arrangement).indented() + ")",
            content = groups.flatMap(::group),
        )
    }

    private fun column(groups: List<PlacedGroup>, modifier: String? = null): List<String> {
        val content = groups.flatMap(::group)
        val spacing = groups.gapBetweenGroups()?.let { "verticalArrangement = Arrangement.spacedBy($it.dp)" }
        val arguments = listOfNotNull(modifier, spacing)
        return if (arguments.isEmpty()) content else linesInside("Column(${arguments.joinToString()})", content)
    }

    private fun group(group: PlacedGroup): List<String> {
        val rows = group.rows.flatMap(::row)
        return if (group.panel == null) rows else linesInside(panelCall(group.panel, placed.page, tokens), rows)
    }

    private fun row(row: PlacedRow): List<String> {
        if (row.blocks.size == 1) return callsOf(row.blocks.single())
        val content = row.blocks.flatMap { block ->
            val width = row.widthOfNarrow(block)?.let { "width($it.dp)" } ?: "weight(1f)"
            linesInside("Box(Modifier.$width)", callsOf(block))
        }
        val arrangement = """
            horizontalArrangement = Arrangement.spacedBy(${row.gap}.dp),
            verticalAlignment = Alignment.CenterVertically,
        """.trimIndent().lines()
        return linesInside(listOf("Row(") + arrangement.indented() + ")", content)
    }
}
