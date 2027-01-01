package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.stretchedHeight
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun buttonCode(placed: PlacedBlock, function: String): BlockCode = BlockCode(
    "MainButton(text: ${placed.block.text(0)}${placed.heightWhenStretched()}) {}",
    function,
    smallerWhilePressed,
)

internal fun PlacedBlock.heightWhenStretched(): String = stretchedHeight()?.let { ", height: $it" }.orEmpty()

internal val filledButton = mainButton(
    height = 52,
    textColor = "onPrimary",
    look = """
                .frame(maxWidth: .infinity, minHeight: height)
                .background(primary, in: buttonCorners)
                .overlay { buttonCorners.strokeBorder(textColor, lineWidth: borderWidth) }""",
)

internal val outlinedButton = mainButton(
    height = 52,
    textColor = "textColor",
    look = """
                .frame(maxWidth: .infinity, minHeight: height)
                .overlay { buttonCorners.strokeBorder(textColor, lineWidth: outlineWidth) }""",
)

internal val buttonWithShadow = mainButton(
    height = 58,
    textColor = "onPrimary",
    look = """
                .frame(maxWidth: .infinity, minHeight: height - 6)
                .background(primary, in: buttonCorners)
                .overlay { buttonCorners.strokeBorder(textColor, lineWidth: outlineWidth) }
                .background { buttonCorners.fill(textColor).offset(x: 6, y: 6) }
                .padding([.trailing, .bottom], 6)""",
)

private fun mainButton(height: Int, textColor: String, look: String): String = """
private struct MainButton: View {
    let text: String
    var height: CGFloat = $height
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 16, weight: .bold, lineHeight: 22)
                .foregroundStyle($textColor)
                .lineLimit(1)
                .padding(.horizontal, 14)$look
        }
        .buttonStyle(SmallerWhilePressed())
    }
}
"""
