package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.heightOfWeek
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.daysInMonth
import dev.taiphuong.motif.domain.design.blocks.emptyDaysBefore

internal fun calendarCode(placed: PlacedBlock, function: String): BlockCode {
    val block = placed.block
    val month = block.value(0)
    val arguments = listOf(
        "month: ${block.text(0)}",
        "firstColumn: ${emptyDaysBefore(month)}",
        "days: ${daysInMonth(month)}",
        "picked: ${block.value(1)}",
        "rowHeight: ${placed.heightOfWeek()}",
    )
    return BlockCode("MonthDays(${arguments.joinToString()})", function, smallerWhilePressed)
}

internal val calendarWithCircles = calendar(
    textColor = "textColor",
    dayLook = """
                .frame(maxWidth: .infinity, minHeight: height)
                .background { if isPicked { Circle().fill(primary) } }""",
)

internal val calendarWithTiles = calendar(
    textColor = "fillText",
    dayLook = """
                .frame(maxWidth: .infinity, minHeight: height - 3)
                .background(isPicked ? primary : fillColor, in: dayCorners)
                .padding(.vertical, 1.5)""",
)

private fun calendar(textColor: String, dayLook: String): String = """
private struct MonthDays: View {
    let month: String
    let firstColumn: Int
    let days: Int
    @State var picked: Int
    let rowHeight: CGFloat
    private let weekdays = ["M", "T", "W", "T", "F", "S", "S"]

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(month)
                .style(size: 20, weight: .bold, lineHeight: 26)
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.vertical, 2)
            HStack(spacing: 0) {
                ForEach(weekdays.indices, id: \.self) { column in
                    Text(weekdays[column])
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(quietText)
                        .lineLimit(1)
                        .frame(maxWidth: .infinity)
                }
            }
            .frame(minHeight: 24, alignment: .top)
            ForEach(Array(stride(from: 1 - firstColumn, through: days, by: 7)), id: \.self) { monday in
                HStack(spacing: 3) {
                    ForEach(monday..<monday + 7, id: \.self) { day in
                        if day >= 1 && day <= days {
                            Day(number: day, isPicked: day == picked, height: rowHeight) { picked = day }
                        } else {
                            Color.clear.frame(height: rowHeight)
                        }
                    }
                }
            }
        }
    }
}

private struct Day: View {
    let number: Int
    let isPicked: Bool
    let height: CGFloat
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(String(number))
                .style(size: 14, weight: isPicked ? .bold : .regular, lineHeight: 20)
                .foregroundStyle(isPicked ? onPrimary : $textColor)
                .lineLimit(1)
                .minimumScaleFactor(0.5)$dayLook
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityAddTraits(isPicked ? .isSelected : [])
    }
}
"""
