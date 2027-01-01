package dev.taiphuong.motif.core.render.code.swiftui.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun playerCode(block: Block, function: String): BlockCode = BlockCode(
    "Player(percent: ${block.value(0)}, now: ${block.text(1)}, length: ${block.text(2)})",
    function,
    playButton,
    smallerWhilePressed,
)

private val playButton = """
private struct PlayButton: View {
    @State private var isPlaying = false

    var body: some View {
        Button { isPlaying.toggle() } label: {
            Canvas { context, size in
                var mark = Path()
                if isPlaying {
                    mark.addRect(CGRect(x: size.width * 0.12, y: 0, width: size.width * 0.26, height: size.height))
                    mark.addRect(CGRect(x: size.width * 0.62, y: 0, width: size.width * 0.26, height: size.height))
                } else {
                    mark.move(to: CGPoint(x: size.width * 0.18, y: 0))
                    mark.addLine(to: CGPoint(x: size.width, y: size.height / 2))
                    mark.addLine(to: CGPoint(x: size.width * 0.18, y: size.height))
                    mark.closeSubpath()
                }
                context.fill(mark, with: .color(onPrimary))
            }
            .frame(width: 22, height: 22)
            .frame(width: 60, height: 60)
            .background(primary, in: Circle())
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(isPlaying ? "Pause" : "Play")
    }
}
"""

internal val playerWithBar = player(
    """
                GeometryReader { track in
                    Capsule(style: .circular)
                        .fill(primary)
                        .frame(width: track.size.width * max(CGFloat(percent) / 100, 0.02))
                }
                .frame(height: 8)
                .background(trackColor, in: Capsule(style: .circular))
                .padding(.vertical, 13)
    """,
)

internal val playerWithSound = player("SoundWave(percent: percent)") + """
private struct SoundWave: View {
    let percent: Int
    private let heights = [6, 11, 18, 9, 14, 20, 12, 7, 16, 10, 19, 13, 8, 15, 6, 17, 11, 14, 8, 12, 18, 7, 10, 6]

    var body: some View {
        HStack(spacing: 3) {
            ForEach(heights.indices, id: \.self) { index in
                Capsule(style: .circular)
                    .fill(index * 100 < percent * heights.count ? primary : textColor.opacity(0.25))
                    .frame(height: 34 * CGFloat(heights[index]) / 20)
            }
        }
        .frame(height: 34)
    }
}
"""

private fun player(bar: String): String = """
private struct Player: View {
    let percent: Int
    let now: String
    let length: String

    var body: some View {
        HStack(spacing: 14) {
            PlayButton()
            VStack(spacing: 0) {
                ${bar.trim()}
                HStack {
                    Text(now).style(size: 13, lineHeight: 18)
                    Spacer()
                    Text(length).style(size: 13, lineHeight: 18)
                }
                .foregroundStyle(quietText)
                .lineLimit(1)
            }
        }
        .frame(minHeight: 64)
    }
}
"""
