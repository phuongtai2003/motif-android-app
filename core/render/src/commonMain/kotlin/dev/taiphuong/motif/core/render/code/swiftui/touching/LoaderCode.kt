package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun loaderCode(block: Block, vararg functions: String): BlockCode =
    BlockCode("Loader(text: ${block.text(0)})", *functions)

internal val loaderRing = loader(
    """
                let ring = Circle().inset(by: 4.5)
                ring
                    .stroke(trackColor, lineWidth: 9)
                    .overlay {
                        ring
                            .trim(to: 100 / 360)
                            .stroke(primary, style: StrokeStyle(lineWidth: 9, lineCap: .round))
                            .rotationEffect(.degrees(360 * turn - 90))
                    }
                    .frame(width: 68, height: 68)
    """,
)

internal val loaderDots = loader(
    """
                HStack(spacing: 10) {
                    ForEach(0..<3, id: \.self) { index in
                        let angle = 2 * .pi * (turn - 0.15 * Double(index))
                        let jump = max(sin(angle), 0)
                        Circle()
                            .fill(primary)
                            .frame(width: 18, height: 18)
                            .offset(y: -10 * jump)
                    }
                }
                .frame(height: 34)
    """,
)

internal val loaderWave = loader(
    """
                Canvas { context, size in
                    let wave = wavePath(
                        from: CGPoint(x: 7, y: size.height / 2),
                        width: size.width - 14,
                        waveLength: 44,
                        waveHeight: 9,
                        turn: turn
                    )
                    let line = StrokeStyle(lineWidth: 7, lineCap: .round, lineJoin: .round)
                    context.stroke(wave, with: .color(primary), style: line)
                }
                .frame(height: 34)
    """,
)

private fun loader(picture: String): String = """
private struct Loader: View {
    let text: String

    var body: some View {
        VStack(spacing: 14) {
            TimelineView(.animation) { timeline in
                let seconds = timeline.date.timeIntervalSinceReferenceDate
                let turn = seconds.truncatingRemainder(dividingBy: 1.4) / 1.4
                ${picture.trim()}
            }
            Text(text)
                .style(size: 15, weight: .bold, lineHeight: 20)
                .foregroundStyle(textColor)
                .multilineTextAlignment(.center)
                .lineLimit(2)
        }
        .frame(maxWidth: .infinity)
    }
}
"""
