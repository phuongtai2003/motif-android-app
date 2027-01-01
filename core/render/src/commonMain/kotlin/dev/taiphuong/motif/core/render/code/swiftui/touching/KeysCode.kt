package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.KEY_GAP
import dev.taiphuong.motif.core.render.code.heightOfKeyRow
import dev.taiphuong.motif.core.render.code.swiftui.linesInStack
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.swiftArray
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun keysCode(placed: PlacedBlock, function: String): BlockCode {
    val height = placed.heightOfKeyRow()
    val calls = placed.block.lines.map { keys -> "KeyRow(keys: ${swiftArray(keys)}, height: $height)" }
    return BlockCode(linesInStack(calls, KEY_GAP), listOf(function, smallerWhilePressed))
}

internal val keysAsTiles = keys(
    textColor = "fillText",
    look = """
                .background(fillColor, in: keyCorners)
                .overlay { keyCorners.strokeBorder(textColor, lineWidth: borderWidth) }""",
)

internal val outlinedKeys = keys(
    textColor = "textColor",
    look = """
                .overlay { keyCorners.strokeBorder(textColor, lineWidth: outlineWidth) }""",
)

internal val roundKeys = keys(
    textColor = "onAccent",
    look = """
                .background(accent, in: Capsule(style: .circular))
                .overlay { Capsule(style: .circular).strokeBorder(textColor, lineWidth: borderWidth) }""",
)

private fun keys(textColor: String, look: String): String = """
private struct KeyRow: View {
    let keys: [String]
    let height: CGFloat

    var body: some View {
        HStack(spacing: 8) {
            ForEach(keys.indices, id: \.self) { index in
                if keys[index].isEmpty {
                    Color.clear.frame(height: height)
                } else {
                    Key(text: keys[index], height: height)
                }
            }
        }
    }
}

private struct Key: View {
    let text: String
    let height: CGFloat

    var body: some View {
        let isLong = text.utf16.count > 3
        Button {} label: {
            Text(text)
                .style(size: isLong ? 14 : 22, weight: .bold, lineHeight: isLong ? 17 : 28)
                .foregroundStyle($textColor)
                .multilineTextAlignment(.center)
                .lineLimit(2)
                .padding(.horizontal, 6)
                .frame(maxWidth: .infinity, minHeight: height)$look
        }
        .buttonStyle(SmallerWhilePressed())
    }
}
"""
