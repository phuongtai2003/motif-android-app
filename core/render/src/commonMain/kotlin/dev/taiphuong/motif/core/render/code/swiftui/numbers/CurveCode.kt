package dev.taiphuong.motif.core.render.code.swiftui.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

internal fun curveCode(placed: PlacedBlock, vararg functions: String): BlockCode = BlockCode(
    "Curve(numbers: ${placed.block.numbersInSwift()}, height: ${placed.frame.height.roundToInt()})",
    *functions,
    pointsOfCurve,
)

private val pointsOfCurve = """
private func pointsOf(_ numbers: [CGFloat], in size: CGSize) -> [CGPoint] {
    let lowest = numbers.min() ?? 0
    let span = (numbers.max() ?? 0) - lowest
    let room: CGFloat = 8
    let step = (size.width - 2 * room) / CGFloat(numbers.count - 1)
    return numbers.indices.map { index in
        let part = span > 0 ? (numbers[index] - lowest) / span * 0.92 : 0
        return CGPoint(x: room + step * CGFloat(index), y: room + (size.height - 2 * room) * (1 - part))
    }
}
"""

internal val smoothPath = """
private func smoothPath(through points: [CGPoint]) -> Path {
    var path = Path()
    path.move(to: points[0])
    for (from, to) in zip(points, points.dropFirst()) {
        let middle = (from.x + to.x) / 2
        path.addCurve(to: to, control1: CGPoint(x: middle, y: from.y), control2: CGPoint(x: middle, y: to.y))
    }
    return path
}
"""

internal val curveLine = """
private struct Curve: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        Canvas { context, size in
            let line = smoothPath(through: pointsOf(numbers, in: size))
            let style = StrokeStyle(lineWidth: 5, lineCap: .round, lineJoin: .round)
            context.stroke(line, with: .color(primary), style: style)
        }
        .frame(height: height)
    }
}
"""

internal val curveWithArea = """
private struct Curve: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        Canvas { context, size in
            let points = pointsOf(numbers, in: size)
            let line = smoothPath(through: points)
            var area = line
            area.addLine(to: CGPoint(x: points[points.count - 1].x, y: size.height))
            area.addLine(to: CGPoint(x: points[0].x, y: size.height))
            area.closeSubpath()
            let colors = Gradient(colors: [accent.opacity(0.75), accent.opacity(0.12)])
            let bottom = CGPoint(x: 0, y: size.height)
            context.fill(area, with: .linearGradient(colors, startPoint: .zero, endPoint: bottom))
            let style = StrokeStyle(lineWidth: 5, lineCap: .round, lineJoin: .round)
            context.stroke(line, with: .color(primary), style: style)
        }
        .frame(height: height)
    }
}
"""

internal val curveWithDots = """
private struct Curve: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        Canvas { context, size in
            let points = pointsOf(numbers, in: size)
            for (from, to) in zip(points, points.dropFirst()) {
                var line = Path()
                line.move(to: from)
                line.addLine(to: to)
                context.stroke(line, with: .color(lineColor), style: StrokeStyle(lineWidth: 2, lineCap: .round))
            }
            for point in points {
                let dot = CGRect(x: point.x - 7, y: point.y - 7, width: 14, height: 14)
                context.fill(Path(ellipseIn: dot), with: .color(primary))
            }
        }
        .frame(height: height)
    }
}
"""
