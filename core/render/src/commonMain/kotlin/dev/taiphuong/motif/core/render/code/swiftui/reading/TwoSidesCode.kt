package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.sizeOfSides
import dev.taiphuong.motif.core.render.code.stretchedHeight
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

private val argumentsOfSides = listOf("firstName", "first", "secondName", "second")

internal fun twoSidesCode(placed: PlacedBlock, countNumberLines: CountLines, function: String): BlockCode {
    val texts = argumentsOfSides.mapIndexed { index, name -> "$name: ${placed.block.text(index)}" }
    val size = "size: ${placed.sizeOfSides(countNumberLines)}"
    val height = placed.stretchedHeight()?.let { "height: $it" }
    val arguments = (texts + listOfNotNull(size, height)).joinToString()
    return BlockCode("TwoSides($arguments)", function)
}

private fun twoSides(height: Int, sides: String): String = """
private struct TwoSides: View {
    let firstName: String
    let first: String
    let secondName: String
    let second: String
    let size: CGFloat
    @ScaledMetric var height: CGFloat = $height

    var body: some View {$sides
        .frame(height: height)
    }
}
"""

private val twoSidesWithLine = twoSides(
    height = 90,
    sides = """
        HStack(spacing: 0) {
            Side(name: firstName, number: first, size: size)
            lineColor.frame(width: 1.5)
            Side(name: secondName, number: second, size: size)
        }""",
)

private val side = """
private struct Side: View {
    let name: String
    let number: String
    let size: CGFloat

    var body: some View {
        VStack(spacing: 0) {
            Text(name)
                .style(size: 13, weight: .bold, lineHeight: 18)
                .foregroundStyle(quietText)
            Text(number)
                .style(size: size, weight: .bold, lineHeight: 56)
                .tracking(-0.4)
                .foregroundStyle(textColor)
                .minimumScaleFactor(0.5)
        }
        .lineLimit(1)
        .padding(.horizontal, 8)
        .frame(maxWidth: .infinity)
    }
}
"""

private val twoFilledSides = twoSides(
    height = 118,
    sides = """
        HStack(spacing: 10) {
            Side(name: firstName, number: first, size: size, color: onPrimary, fill: primary)
            Side(name: secondName, number: second, size: size, color: onAccent, fill: accent)
        }""",
)

private val filledSide = """
private struct Side: View {
    let name: String
    let number: String
    let size: CGFloat
    let color: Color
    let fill: Color

    var body: some View {
        VStack(spacing: 0) {
            Text(name)
                .style(size: 13, weight: .bold, lineHeight: 18)
            Text(number)
                .style(size: size, weight: .bold, lineHeight: 56)
                .tracking(-0.4)
                .minimumScaleFactor(0.5)
        }
        .foregroundStyle(color)
        .lineLimit(1)
        .padding(.horizontal, 8)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(fill, in: cardCorners)
        .overlay { cardCorners.strokeBorder(textColor, lineWidth: borderWidth) }
    }
}
"""

internal val sidesWithLine = twoSidesWithLine + side

internal val filledSides = twoFilledSides + filledSide
