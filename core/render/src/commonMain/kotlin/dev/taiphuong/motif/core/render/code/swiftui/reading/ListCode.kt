package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.gapBetween
import dev.taiphuong.motif.core.render.code.gapInList
import dev.taiphuong.motif.core.render.code.swiftui.linesInStack
import dev.taiphuong.motif.core.render.code.swiftui.swiftText
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

private val argumentsOfItem = listOf("emoji", "title", "detail", "value")

internal fun listCode(placed: PlacedBlock, function: String): BlockCode =
    BlockCode(linesInStack(placed.block.items(), placed.gapInList()), listOf(function))

internal fun listWithLinesCode(placed: PlacedBlock): BlockCode {
    val items = placed.block.items().flatMap { listOf("Line()", it) }.drop(1)
    return BlockCode(
        calls = linesInStack(items, placed.gapBetween(items.size)),
        functions = listOfNotNull(itemBetweenLines, line.takeIf { items.size > 1 }),
    )
}

private fun Block.items(): List<String> = lines.map { row ->
    val arguments = argumentsOfItem.zip(row)
        .filter { (name, text) -> name == "title" || text.isNotEmpty() }
        .joinToString { (name, text) -> "$name: ${swiftText(text)}" }
    "Item($arguments)"
}

internal val itemWithSticker = item(
    emojiModifiers = """
                    .frame(width: 44, height: 44)
                    .background(accent, in: stickerCorners)""",
)

internal val itemOnCard = item(
    emojiModifiers = """
                    .frame(width: 32, height: 28)""",
    textColor = "fillText",
    quietText = "quietOnFill",
    itemModifiers = """
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(fillColor, in: cardCorners)
        .overlay { cardCorners.strokeBorder(textColor, lineWidth: borderWidth) }""",
)

private val itemBetweenLines = item(
    emojiModifiers = """
                    .frame(width: 32, height: 28)""",
    itemModifiers = """
        .padding(.vertical, 10)""",
)

private fun item(
    emojiModifiers: String,
    textColor: String = "textColor",
    quietText: String = "quietText",
    itemModifiers: String = "",
): String = """
private struct Item: View {
    var emoji = ""
    let title: String
    var detail = ""
    var value = ""

    var body: some View {
        HStack(spacing: 12) {
            if !emoji.isEmpty {
                Text(emoji)
                    .font(.system(size: 22))$emojiModifiers
            }
            VStack(alignment: .leading, spacing: 0) {
                Text(title)
                    .style(size: 15, weight: .bold, lineHeight: 20)
                    .foregroundStyle($textColor)
                    .lineLimit(2)
                if !detail.isEmpty {
                    Text(detail)
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle($quietText)
                        .lineLimit(1)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if !value.isEmpty {
                Text(value)
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle($textColor)
                    .multilineTextAlignment(.trailing)
                    .lineLimit(2)
            }
        }$itemModifiers
    }
}
"""

internal val line = """
private struct Line: View {
    var body: some View {
        lineColor.frame(height: 1)
    }
}
"""
