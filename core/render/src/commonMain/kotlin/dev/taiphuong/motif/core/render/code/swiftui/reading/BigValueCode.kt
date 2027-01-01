package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.sizeOfBigValue
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun bigValueCode(
    placed: PlacedBlock,
    isCentered: Boolean,
    countNumberLines: CountLines,
    function: String,
): BlockCode {
    val block = placed.block
    val arguments = listOfNotNull(
        "value: ${block.text(0)}",
        "caption: ${block.text(1)}".takeIf { block.value(1).isNotEmpty() },
        "size: ${placed.sizeOfBigValue(countNumberLines)}",
        "isCentered: true".takeIf { isCentered },
    )
    return BlockCode("BigValue(${arguments.joinToString()})", function)
}

internal val plainBigValue = bigValue(valueColor = "textColor")

internal val coloredBigValue = bigValue(valueColor = "primaryText")

internal val filledBigValue = bigValue(
    valueColor = "onPrimary",
    captionColor = "onPrimary",
    modifiers = """
        .padding(.horizontal, 20)
        .padding(.vertical, 18)
        .background(primary, in: corners)
        .overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }""",
)

private fun bigValue(valueColor: String, captionColor: String = "quietText", modifiers: String = ""): String = """
private struct BigValue: View {
    let value: String
    var caption = ""
    let size: CGFloat
    var isCentered = false

    var body: some View {
        VStack(alignment: isCentered ? .center : .leading, spacing: 4) {
            Text(value)
                .style(size: size, weight: .bold, lineHeight: size * 1.18)
                .tracking(size * -0.022)
                .foregroundStyle($valueColor)
                .lineLimit(1)
                .minimumScaleFactor(0.5)
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle($captionColor)
                    .multilineTextAlignment(isCentered ? .center : .leading)
                    .lineLimit(2)
            }
        }
        .frame(maxWidth: .infinity, alignment: isCentered ? .center : .leading)$modifiers
    }
}
"""
