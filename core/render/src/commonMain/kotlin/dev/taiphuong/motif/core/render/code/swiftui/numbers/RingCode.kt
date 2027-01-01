package dev.taiphuong.motif.core.render.code.swiftui.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.isSmallRing
import dev.taiphuong.motif.core.render.code.sizeOfGauge
import dev.taiphuong.motif.core.render.code.sizeOfRing
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun ringCode(placed: PlacedBlock, large: String, small: String): BlockCode {
    val size = placed.sizeOfRing()
    return if (placed.isSmallRing()) {
        BlockCode(ringCall("SmallRing", placed.block, size), small, ringLine)
    } else {
        BlockCode(ringCall("Ring", placed.block, size), large, ringLine)
    }
}

internal fun gaugeCode(placed: PlacedBlock): BlockCode =
    BlockCode(ringCall("Ring", placed.block, placed.sizeOfGauge()), gauge)

private fun ringCall(name: String, block: Block, size: Int): String {
    val caption = if (block.value(1).isEmpty()) "" else "caption: ${block.text(1)}, "
    return "$name(percent: ${block.value(0)}, ${caption}size: $size)"
}

private val ringLine = """
private struct RingLine: View {
    let percent: Int
    let lineWidth: CGFloat
    let lineCap: CGLineCap

    var body: some View {
        let ring = Circle().inset(by: lineWidth / 2)
        ring
            .stroke(trackColor, lineWidth: lineWidth)
            .overlay {
                ring
                    .trim(to: CGFloat(percent) / 100)
                    .stroke(primary, style: StrokeStyle(lineWidth: lineWidth, lineCap: lineCap))
                    .rotationEffect(.degrees(-90))
            }
    }
}
"""

internal val thinRing = largeRing(line = "lineWidth: 10, lineCap: .round", textWidth = "size * 0.62")
internal val thickRing = largeRing(
    line = "lineWidth: 26, lineCap: .butt",
    textWidth = "(size - 2 * 26) * 0.75",
    captionModifier = """
                        .minimumScaleFactor(0.7)""",
)
internal val smallThinRing = smallRing(line = "lineWidth: 8, lineCap: .round")
internal val smallThickRing = smallRing(line = "lineWidth: 12, lineCap: .butt")

private fun largeRing(line: String, textWidth: String, captionModifier: String = ""): String = """
private struct Ring: View {
    let percent: Int
    var caption = ""
    let size: CGFloat

    var body: some View {
        let label = "\(percent)%"
        ZStack {
            RingLine(percent: percent, $line)
            VStack(spacing: 0) {
                Text(label)
                    .style(size: size * 0.22, weight: .bold, lineHeight: size * 0.26)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
                if !caption.isEmpty {
                    Text(caption)
                        .style(size: 13, lineHeight: 16)
                        .foregroundStyle(quietText)
                        .multilineTextAlignment(.center)
                        .lineLimit(2)$captionModifier
                }
            }
            .frame(maxWidth: $textWidth)
            .dynamicTypeSize(...DynamicTypeSize.large)
        }
        .frame(width: size, height: size)
        .frame(maxWidth: .infinity)
    }
}
"""

private const val CAPTION_BELOW_RING = """
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle(quietText)
                    .lineLimit(1)
            }"""

private fun smallRing(line: String): String = """
private struct SmallRing: View {
    let percent: Int
    var caption = ""
    let size: CGFloat

    var body: some View {
        let label = "\(percent)%"
        VStack(spacing: 6) {
            ZStack {
                RingLine(percent: percent, $line)
                Text(label)
                    .style(size: size * 0.22, weight: .bold, lineHeight: size * 0.26)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
                    .frame(maxWidth: size * 0.62)
            }
            .frame(width: size, height: size)$CAPTION_BELOW_RING
        }
        .frame(maxWidth: .infinity)
    }
}
"""

private val gauge = """
private struct Ring: View {
    let percent: Int
    var caption = ""
    let size: CGFloat

    var body: some View {
        let label = "\(percent)%"
        let line = StrokeStyle(lineWidth: size / 11, lineCap: .round)
        VStack(spacing: 6) {
            ZStack(alignment: .bottom) {
                HalfRing(percent: 100).stroke(trackColor, style: line)
                HalfRing(percent: percent).stroke(primary, style: line)
                Text(label)
                    .style(size: size * 0.18, weight: .bold, lineHeight: size * 0.2)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
            }
            .frame(width: size, height: size * 0.5545)$CAPTION_BELOW_RING
        }
        .frame(maxWidth: .infinity)
    }
}

private struct HalfRing: Shape {
    let percent: Int

    nonisolated func path(in rect: CGRect) -> Path {
        let line = rect.width / 11
        let height = (rect.height - line) * 2
        let oval = CGRect(x: line / 2, y: line / 2, width: rect.width - line, height: height)
        return Path(ellipseIn: oval).trimmedPath(from: 0.5, to: 0.5 + CGFloat(percent) / 200)
    }
}
"""
