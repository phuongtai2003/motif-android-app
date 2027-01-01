package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.gapBetween
import dev.taiphuong.motif.core.render.code.swiftui.linesInStack
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.swiftText
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun checklistCode(placed: PlacedBlock, function: String): BlockCode {
    val items = placed.block.lines.map { (text, state) ->
        "CheckItem(text: ${swiftText(text)}, isDone: ${state == "done"})"
    }
    return BlockCode(
        calls = linesInStack(items, placed.gapBetween(items.size)),
        functions = listOf(function + checkBox, checkMark, smallerWhilePressed),
    )
}

internal val itemWithBox = checkItem(shape = "boxCorners", textModifiers = ".foregroundStyle(textColor)")

internal val itemWithCircle = checkItem(
    shape = "Circle()",
    textModifiers = """.strikethrough(isDone)
                    .foregroundStyle(isDone ? quietText : textColor)""",
)

private fun checkItem(shape: String, textModifiers: String): String = """
private struct CheckItem: View {
    let text: String
    @State var isDone: Bool

    var body: some View {
        Button { isDone.toggle() } label: {
            HStack(spacing: 14) {
                CheckBox(isDone: isDone, shape: $shape)
                Text(text)
                    .style(size: 16, lineHeight: 24)
                    $textModifiers
                    .multilineTextAlignment(.leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.vertical, 8)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityValue(isDone ? "On" : "Off")
        .accessibilityAddTraits(.isToggle)
    }
}
"""

private val checkBox = """
private struct CheckBox<Outline: InsettableShape>: View {
    let isDone: Bool
    let shape: Outline

    var body: some View {
        ZStack {
            if isDone {
                shape.fill(primary)
                CheckMark()
                    .stroke(onPrimary, style: StrokeStyle(lineWidth: 2.6, lineCap: .round, lineJoin: .round))
                    .frame(width: 14, height: 14)
            } else {
                shape.strokeBorder(textColor, lineWidth: outlineWidth)
            }
        }
        .frame(width: 24, height: 24)
    }
}
"""

private val checkMark = """
private struct CheckMark: Shape {
    nonisolated func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.width * 0.08, y: rect.height * 0.55))
        path.addLine(to: CGPoint(x: rect.width * 0.38, y: rect.height * 0.85))
        path.addLine(to: CGPoint(x: rect.width * 0.95, y: rect.height * 0.2))
        return path
    }
}
"""
