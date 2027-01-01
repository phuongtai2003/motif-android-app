package dev.taiphuong.motif.core.render.code.swiftui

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

private const val FREE_ROOM = "Spacer(minLength: 0)"

internal class SwiftUiPage(
    private val type: ComponentType,
    private val placed: PlacedPage,
    private val tokens: DesignTokens,
    private val callsOf: (PlacedBlock) -> List<String>,
) {
    fun lines(): List<String> = if (type == ComponentType.SCREEN) screen() else component()

    private fun screen(): List<String> {
        val middleLines = when {
            placed.middle.isEmpty() -> listOf("Spacer(minLength: ${placed.gap})")
            placed.isMiddleCentered -> listOf(FREE_ROOM) + middle() + FREE_ROOM
            else -> middle() + FREE_ROOM
        }
        val column = linesInside(
            call = "VStack(alignment: .leading, spacing: 0)",
            content = column(placed.intro) + middleLines + column(placed.closing),
        )
        val modifiers = listOf(
            ".padding(24)",
            ".frame(maxWidth: 360, minHeight: page.size.height)",
            ".frame(maxWidth: .infinity)",
        )
        return listOf("GeometryReader { page in") +
            linesInside("ScrollView", column + modifiers).indented() +
            "}" +
            ".background(pageColor)"
    }

    private fun component(): List<String> {
        val groups = placed.intro + placed.middle + placed.closing
        return linesInside(
            call = "VStack(alignment: .leading, spacing: ${groups.gapBetweenGroups() ?: 0})",
            content = groups.flatMap(::group),
        ) + listOf(
            ".padding(24)",
            ".frame(width: ${pageSizeOf(type).width.roundToInt()})",
            ".background(pageColor)",
        )
    }

    private fun middle(): List<String> {
        val lines = column(placed.middle)
        val edges = placed.edgesOfMiddleWithGap ?: return lines
        return lines.withModifier(".padding(.$edges, ${placed.gap})")
    }

    private fun column(groups: List<PlacedGroup>): List<String> {
        val content = groups.flatMap(::group)
        val gap = groups.gapBetweenGroups() ?: return content
        return linesInside("VStack(alignment: .leading, spacing: $gap)", content)
    }

    private fun group(group: PlacedGroup): List<String> {
        val rows = group.rows.flatMap(::row)
        return if (group.panel == null) rows else linesInside(panelCall(group.panel, placed.page, tokens), rows)
    }

    private fun row(row: PlacedRow): List<String> {
        if (row.blocks.size == 1) return callsOf(row.blocks.single())
        val content = row.blocks.flatMap { block ->
            val width = row.widthOfNarrow(block)
            if (width == null) callsOf(block) else callsOf(block).withModifier(".frame(width: $width)")
        }
        return linesInside("HStack(spacing: ${row.gap})", content)
    }

    private fun List<String>.withModifier(modifier: String): List<String> =
        this + if (last() == "}") modifier else "    $modifier"
}
