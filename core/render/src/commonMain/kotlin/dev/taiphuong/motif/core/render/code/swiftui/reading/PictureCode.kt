package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.sizeOfPicture
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

internal fun pictureCode(placed: PlacedBlock, vararg functions: String): BlockCode =
    BlockCode("Picture(emoji: ${placed.block.text(0)}, size: ${placed.sizeOfPicture()})", *functions)

internal fun sceneCode(placed: PlacedBlock): BlockCode =
    BlockCode("WideScene(emoji: ${placed.block.text(0)}, height: ${placed.frame.height.roundToInt()})", wideScene)

internal val pictureInCircle = """
private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.5))
            .frame(width: size, height: size)
            .background(accent, in: Circle())
            .overlay { Circle().strokeBorder(textColor, lineWidth: borderWidth) }
            .frame(maxWidth: .infinity)
    }
}
"""

internal val pictureInFlower = """
private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.46))
            .frame(width: size, height: size)
            .background(accent, in: Flower())
            .frame(maxWidth: .infinity)
    }
}
"""

internal val flower = """
private struct Flower: Shape {
    nonisolated func path(in rect: CGRect) -> Path {
        var path = Path()
        for degrees in stride(from: 0.0, to: 360, by: 2) {
            let angle = degrees * .pi / 180
            let radius = min(rect.width, rect.height) / 2 * (0.9 + 0.1 * cos(9 * angle))
            let point = CGPoint(x: rect.midX + radius * sin(angle), y: rect.midY - radius * cos(angle))
            if degrees == 0 { path.move(to: point) } else { path.addLine(to: point) }
        }
        path.closeSubpath()
        return path
    }
}
"""

internal val plainPicture = """
private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.72))
            .frame(height: size)
            .frame(maxWidth: .infinity)
    }
}
"""

private val wideScene = """
private struct WideScene: View {
    let emoji: String
    let height: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: height * 0.5))
            .frame(height: height)
            .frame(maxWidth: .infinity)
            .background { circles }
            .background {
                LinearGradient(colors: [primary, accent], startPoint: .topLeading, endPoint: .bottomTrailing)
            }
            .clipShape(corners)
            .overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }
    }

    private var circles: some View {
        GeometryReader { scene in
            Circle()
                .fill(accent.opacity(0.55))
                .frame(width: height * 1.24, height: height * 1.24)
                .position(x: scene.size.width * 0.86, y: height * 0.95)
            Circle()
                .fill(pageColor.opacity(0.22))
                .frame(width: height, height: height)
                .position(x: scene.size.width * 0.12, y: height * 0.12)
        }
    }
}
"""
