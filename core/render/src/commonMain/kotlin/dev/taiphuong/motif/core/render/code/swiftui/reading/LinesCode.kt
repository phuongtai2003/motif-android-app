package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun linesCode(block: Block, function: String): BlockCode = BlockCode(
    "CenteredLines(first: ${block.text(0)}, large: ${block.text(1)}, last: ${block.text(2)})",
    function + quietLine,
)

internal val largeLine = """
private struct CenteredLines: View {
    let first: String
    let large: String
    let last: String

    var body: some View {
        VStack(spacing: 10) {
            QuietLine(text: first)
            Text(large)
                .style(size: 26, weight: .bold, lineHeight: 34)
                .foregroundStyle(primaryText)
                .multilineTextAlignment(.center)
                .lineLimit(3)
            QuietLine(text: last)
        }
        .frame(maxWidth: .infinity)
    }
}
"""

internal val markedLine = """
private struct CenteredLines: View {
    let first: String
    let large: String
    let last: String

    var body: some View {
        VStack(spacing: 10) {
            QuietLine(text: first)
            ViewThatFits(in: .horizontal) {
                MarkedLine(text: large)
                MarkedLine(text: large, maxWidth: .infinity)
            }
            QuietLine(text: last)
        }
        .frame(maxWidth: .infinity)
    }
}

private struct MarkedLine: View {
    let text: String
    var maxWidth: CGFloat?

    var body: some View {
        Text(text)
            .style(size: 26, weight: .bold, lineHeight: 34)
            .foregroundStyle(onPrimary)
            .multilineTextAlignment(.center)
            .lineLimit(3)
            .frame(maxWidth: maxWidth)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            .background(primary, in: markerCorners)
    }
}
"""

private val quietLine = """
private struct QuietLine: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 17, lineHeight: 26)
            .foregroundStyle(quietText)
            .multilineTextAlignment(.center)
            .lineLimit(2)
    }
}
"""
