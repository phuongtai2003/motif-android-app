package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun stepperCode(block: Block, function: String): BlockCode {
    val number = block.value(1)
    val least = if (number.startsWith("-")) ", least: $number" else ""
    return BlockCode("Counter(name: ${block.text(0)}$least, number: $number)", function, smallerWhilePressed)
}

internal val stepperWithRoundButtons = stepper(
    signColor = "onPrimary",
    buttonLook = """
                .background(primary, in: Circle())""",
)

internal val joinedStepper = stepper(
    signColor = "textColor",
    rowLook = """
            .overlay { stepperCorners.strokeBorder(textColor, lineWidth: outlineWidth) }""",
)

private fun stepper(signColor: String, rowLook: String = "", buttonLook: String = ""): String = """
private struct Counter: View {
    let name: String
    var least = 0
    @State var number: Int

    var body: some View {
        HStack(spacing: 10) {
            Text(name)
                .style(size: 16, weight: .medium, lineHeight: 24)
                .frame(maxWidth: .infinity, alignment: .leading)
            HStack(spacing: 0) {
                StepButton(sign: "minus", name: "Minus") { number = max(number - 1, least) }
                Text(String(number))
                    .style(size: 20, weight: .bold, lineHeight: 26)
                    .minimumScaleFactor(0.5)
                    .frame(width: 48)
                StepButton(sign: "plus", name: "Plus") { number += 1 }
            }$rowLook
        }
        .foregroundStyle(textColor)
        .lineLimit(1)
        .frame(minHeight: 48)
    }
}

private struct StepButton: View {
    let sign: String
    let name: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: sign)
                .font(.system(size: 22, weight: .semibold))
                .foregroundStyle($signColor)
                .frame(width: 44, height: 44)$buttonLook
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(name)
    }
}
"""
