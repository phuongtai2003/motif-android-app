package dev.taiphuong.motif.core.render.code.swiftui.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun progressCode(block: Block, vararg functions: String): BlockCode {
    val hasTexts = block.value(1).isNotEmpty() || block.value(2).isNotEmpty()
    val texts = if (hasTexts) ", start: ${block.text(1)}, end: ${block.text(2)}" else ""
    return BlockCode("ProgressRow(percent: ${block.value(0)}$texts)", *functions)
}

internal val wavePath = """
private func wavePath(
    from start: CGPoint,
    width: CGFloat,
    waveLength: CGFloat,
    waveHeight: CGFloat,
    turn: CGFloat = 0
) -> Path {
    var path = Path()
    let steps = max(Int(width / 2), 1)
    for step in 0...steps {
        let x = width * CGFloat(step) / CGFloat(steps)
        let angle = 2 * .pi * (x / waveLength - turn)
        let point = CGPoint(x: start.x + x, y: start.y + waveHeight * sin(angle))
        if step == 0 { path.move(to: point) } else { path.addLine(to: point) }
    }
    return path
}
"""

internal val progressBar = progress(
    """
            GeometryReader { track in
                progressCorners
                    .fill(primary)
                    .frame(width: track.size.width * max(CGFloat(percent) / 100, 0.02))
            }
            .frame(height: 14)
            .background(trackColor, in: progressCorners)
    """,
)

internal val progressInPieces = progress(
    """
            HStack(spacing: 5) {
                ForEach(0..<8, id: \.self) { index in
                    pieceCorners.fill(index * 100 < percent * 8 ? primary : trackColor)
                }
            }
            .frame(height: 16)
    """,
)

internal val progressWave = progress(
    """
            Canvas { context, size in
                let line = StrokeStyle(lineWidth: 5, lineCap: .round, lineJoin: .round)
                let start = CGPoint(x: 2.5, y: size.height / 2)
                let waveWidth = max((size.width - 5) * CGFloat(percent) / 100 - 2.5, 1)
                let wave = wavePath(from: start, width: waveWidth, waveLength: 26, waveHeight: 4.5)
                var rest = Path()
                rest.move(to: CGPoint(x: start.x + waveWidth + 12, y: start.y))
                rest.addLine(to: CGPoint(x: size.width - 2.5, y: start.y))
                if start.x + waveWidth + 12 < size.width - 2.5 {
                    context.stroke(rest, with: .color(trackColor), style: line)
                }
                context.stroke(wave, with: .color(primary), style: line)
            }
            .frame(height: 16)
    """,
)

private fun progress(bar: String): String = """
private struct ProgressRow: View {
    let percent: Int
    var start = ""
    var end = ""

    var body: some View {
        VStack(spacing: 8) {
            if !start.isEmpty || !end.isEmpty {
                HStack(spacing: 8) {
                    Text(start)
                        .style(size: 13, weight: .bold, lineHeight: 18)
                        .foregroundStyle(textColor)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Text(end)
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(quietText)
                        .frame(maxWidth: .infinity, alignment: .trailing)
                }
                .lineLimit(1)
            }
            ${bar.trim()}
        }
    }
}
"""
