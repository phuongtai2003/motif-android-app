package dev.taiphuong.motif.core.render.code.swiftui.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.numbers
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

internal fun barsCode(placed: PlacedBlock, function: String): BlockCode = BlockCode(
    "Bars(numbers: ${placed.block.numbersInSwift()}, height: ${placed.frame.height.roundToInt()})",
    function,
    heightsOfBars,
)

internal fun Block.numbersInSwift(): String = "[${numbers().joinToString()}]"

private val heightsOfBars = """
private func heightsOf(_ numbers: [CGFloat]) -> [CGFloat] {
    let ground = min(numbers.min() ?? 0, 0)
    let span = (numbers.max() ?? 0) - ground
    return numbers.map { number in span > 0 ? max((number - ground) / span, 0.05) : 0.05 }
}
"""

internal val solidBars = """
private struct Bars: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        let heights = heightsOf(numbers)
        let highest = heights.firstIndex(of: heights.max() ?? 1)
        HStack(alignment: .bottom, spacing: 8) {
            ForEach(heights.indices, id: \.self) { index in
                barCorners
                    .fill(index == highest ? primary : accent)
                    .overlay { barCorners.strokeBorder(textColor, lineWidth: borderWidth) }
                    .frame(height: height * heights[index])
                    .frame(maxWidth: 64)
            }
        }
        .frame(maxWidth: .infinity)
    }
}
"""

internal val slimBars = """
private struct Bars: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        let heights = heightsOf(numbers)
        HStack(spacing: 4) {
            ForEach(heights.indices, id: \.self) { index in
                Capsule(style: .circular)
                    .fill(primary)
                    .frame(height: height * heights[index])
                    .frame(width: 12, height: height, alignment: .bottom)
                    .background(trackColor, in: Capsule(style: .circular))
                    .frame(maxWidth: 64)
            }
        }
        .frame(maxWidth: .infinity)
    }
}
"""

internal val barsAsSteps = """
private struct Bars: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        let heights = heightsOf(numbers)
        HStack(alignment: .bottom, spacing: 0) {
            ForEach(heights.indices, id: \.self) { index in
                primary
                    .opacity(index.isMultiple(of: 2) ? 1 : 0.78)
                    .frame(height: height * heights[index])
                    .frame(maxWidth: 64)
            }
        }
        .frame(maxWidth: .infinity)
    }
}
"""
