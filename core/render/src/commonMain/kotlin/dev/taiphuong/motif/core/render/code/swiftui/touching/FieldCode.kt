package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun fieldCode(placed: PlacedBlock, function: String): BlockCode =
    BlockCode("Field(hint: ${placed.block.text(0)}${placed.heightWhenStretched()})", function)

internal val outlinedField = field(
    color = "quietText",
    padding = 18,
    look = ".overlay { fieldCorners.strokeBorder(textColor, lineWidth: outlineWidth) }",
)

internal val filledField = field(
    color = "quietOnFill",
    padding = 18,
    look = """.background(fillColor, in: fieldCorners)
            .overlay { fieldCorners.strokeBorder(textColor, lineWidth: borderWidth) }""",
)

internal val fieldWithLine = field(
    color = "quietText",
    padding = 2,
    look = ".overlay(alignment: .bottom) { textColor.frame(height: 2) }",
)

private fun field(color: String, padding: Int, look: String): String = """
private struct Field: View {
    let hint: String
    var height: CGFloat = 52

    var body: some View {
        Text(hint)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle($color)
            .lineLimit(1)
            .padding(.horizontal, $padding)
            .frame(maxWidth: .infinity, minHeight: height, alignment: .leading)
            $look
    }
}
"""
