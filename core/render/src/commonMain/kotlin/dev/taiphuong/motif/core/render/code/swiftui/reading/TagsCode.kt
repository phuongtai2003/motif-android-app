package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.swiftArray
import dev.taiphuong.motif.core.render.code.swiftui.wrappingRow
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun tagsCode(block: Block, function: String): BlockCode =
    BlockCode("Tags(words: ${swiftArray(block.lines.first())})", function, wrappingRow)

internal val outlinedTags = tags(
    color = "textColor",
    shape = ".overlay { tagCorners.strokeBorder(textColor, lineWidth: outlineWidth) }",
)

internal val filledTags = tags(color = "onAccent", shape = ".background(accent, in: tagCorners)")

private fun tags(color: String, shape: String): String = """
private struct Tags: View {
    let words: [String]

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                Text(words[index])
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle($color)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    $shape
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""
