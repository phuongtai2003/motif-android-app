package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.stretchedHeight
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

private const val HEIGHT_WITHOUT_GAP = 48

internal fun sliderCode(placed: PlacedBlock, function: String): BlockCode {
    val gap = placed.stretchedHeight()?.let { ", gap: ${it - HEIGHT_WITHOUT_GAP}" }.orEmpty()
    return BlockCode("ValueSlider(name: ${placed.block.text(0)}, percent: ${placed.block.value(1)}$gap)", function)
}

internal val sliderWithThumb = slider(
    """
                ZStack(alignment: .leading) {
                    trackColor
                        .overlay(alignment: .leading) { primary.frame(width: track.size.width * part) }
                        .clipShape(Capsule(style: .circular))
                        .overlay { Capsule(style: .circular).strokeBorder(textColor, lineWidth: borderWidth) }
                        .frame(height: 10)
                    Circle()
                        .fill(primary)
                        .padding(3)
                        .background(thumbEdge, in: Circle())
                        .frame(width: 28, height: 28)
                        .offset(x: (track.size.width - 28) * part)
                }
                .frame(height: 30)
    """,
)

internal val sliderAsBlock = slider(
    """
                trackColor
                    .overlay(alignment: .leading) { primary.frame(width: track.size.width * part) }
                    .clipShape(sliderCorners)
                    .overlay { sliderCorners.strokeBorder(textColor, lineWidth: borderWidth) }
                    .padding(.vertical, 1)
    """,
)

private fun slider(track: String): String = """
private struct ValueSlider: View {
    let name: String
    let percent: Int
    var gap: CGFloat = 8

    var body: some View {
        let label = "\(percent)%"
        VStack(spacing: gap) {
            HStack(spacing: 8) {
                Text(name)
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Text(label)
                    .style(size: 13, weight: .bold, lineHeight: 18)
            }
            .foregroundStyle(textColor)
            .lineLimit(1)
            GeometryReader { track in
                let part = CGFloat(percent) / 100
                ${track.trim()}
            }
            .frame(height: 30)
        }
    }
}
"""
