package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun secondButtonCode(placed: PlacedBlock, function: String): BlockCode = BlockCode(
    "SecondButton(text: ${placed.block.text(0)}${placed.heightWhenStretched()}) {}",
    function,
    smallerWhilePressed,
)

internal val softSecondButton = secondButton(
    height = 48,
    textModifiers = ".foregroundStyle(fillText)",
    look = """
                .background(fillColor, in: buttonCorners)
                .overlay { buttonCorners.strokeBorder(textColor, lineWidth: borderWidth) }""",
)

internal val underlinedSecondButton = secondButton(
    height = 34,
    textModifiers = """.underline()
                .foregroundStyle(textColor)""",
)

private fun secondButton(height: Int, textModifiers: String, look: String = ""): String = """
private struct SecondButton: View {
    let text: String
    var height: CGFloat = $height
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 15, weight: .bold, lineHeight: 22)
                $textModifiers
                .lineLimit(1)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, minHeight: height)$look
        }
        .buttonStyle(SmallerWhilePressed())
    }
}
"""
