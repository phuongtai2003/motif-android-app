package dev.taiphuong.motif.core.render.code.swiftui.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun starsCode(block: Block, function: String): BlockCode =
    BlockCode("Stars(picked: ${block.text(0)})", function, star, smallerWhilePressed)

internal val onlyStars = stars(size = 36, height = 40)

internal val starsWithNumber = stars(
    size = 26,
    height = 52,
    number = """
            Text(picked)
                .style(size: 40, weight: .bold, lineHeight: 48)
                .tracking(-0.4)
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.trailing, 6)""",
)

private fun stars(size: Int, height: Int, number: String = ""): String = """
private struct Stars: View {
    @State var picked: String

    var body: some View {
        HStack(spacing: 8) {$number
            ForEach(1...5, id: \.self) { star in
                let isFull = Double(star) - 0.5 <= Double(picked) ?? 0
                Button { picked = String(star) } label: {
                    Star()
                        .fill(isFull ? primary : emptyStar)
                        .stroke(isFull ? primary : emptyStar, style: StrokeStyle(lineWidth: 4, lineJoin: .round))
                        .frame(width: $size, height: $size)
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityLabel(String(star))
                .accessibilityAddTraits(picked == String(star) ? .isSelected : [])
            }
        }
        .frame(maxWidth: .infinity, minHeight: $height, alignment: .leading)
    }
}
"""

private val star = """
private struct Star: Shape {
    nonisolated func path(in rect: CGRect) -> Path {
        var path = Path()
        for index in 0..<10 {
            let angle = CGFloat(index) * .pi / 5
            let radius = index.isMultiple(of: 2) ? rect.width / 2 : rect.width * 0.24
            let point = CGPoint(x: rect.midX + radius * sin(angle), y: rect.height * 0.525 - radius * cos(angle))
            if index == 0 { path.move(to: point) } else { path.addLine(to: point) }
        }
        path.closeSubpath()
        return path
    }
}
"""
