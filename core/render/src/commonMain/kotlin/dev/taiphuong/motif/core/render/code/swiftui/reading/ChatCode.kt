package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.linesInStack
import dev.taiphuong.motif.core.render.code.swiftui.swiftText
import dev.taiphuong.motif.core.render.code.widestMessage
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

private const val GAP = 8

internal fun chatCode(placed: PlacedBlock, function: String): BlockCode {
    val messages = placed.block.lines.map { (writer, message) ->
        "Message(text: ${swiftText(message)}, isMine: ${writer == "me"}, maxWidth: ${placed.widestMessage()})"
    }
    return BlockCode(linesInStack(messages, GAP), listOf(function))
}

internal val messageInBubble = """
private struct Message: View {
    let text: String
    let isMine: Bool
    let maxWidth: CGFloat

    var body: some View {
        Text(text)
            .style(size: 15, lineHeight: 21)
            .foregroundStyle(isMine ? onPrimary : fillText)
            .lineLimit(4)
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background {
                if isMine { myMessageCorners.fill(primary) } else { messageCorners.fill(fillColor) }
            }
            .overlay { if !isMine { messageCorners.strokeBorder(textColor, lineWidth: borderWidth) } }
            .frame(maxWidth: maxWidth, alignment: isMine ? .trailing : .leading)
            .frame(maxWidth: .infinity, alignment: isMine ? .trailing : .leading)
    }
}
"""

internal val messageWithLine = """
private struct Message: View {
    let text: String
    let isMine: Bool
    let maxWidth: CGFloat

    var body: some View {
        Text(text)
            .style(size: 15, lineHeight: 21)
            .foregroundStyle(textColor)
            .multilineTextAlignment(isMine ? .trailing : .leading)
            .lineLimit(4)
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .padding(isMine ? .trailing : .leading, 4)
            .background(alignment: isMine ? .trailing : .leading) {
                Capsule(style: .circular).fill(isMine ? primary : accent).frame(width: 4)
            }
            .frame(maxWidth: maxWidth, alignment: isMine ? .trailing : .leading)
            .frame(maxWidth: .infinity, alignment: isMine ? .trailing : .leading)
    }
}
"""
