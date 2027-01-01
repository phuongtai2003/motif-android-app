package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.swiftArray
import dev.taiphuong.motif.core.render.code.swiftui.wrappingRow
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun choiceInRowsCode(block: Block): BlockCode =
    BlockCode("Choice(words: ${block.words()})", choiceInRows, smallerWhilePressed)

internal fun choiceOfChipsCode(block: Block): BlockCode =
    BlockCode("Choice(words: ${block.words()})", choiceOfChips, wrappingRow, smallerWhilePressed)

internal fun joinedChoiceCode(placed: PlacedBlock): BlockCode = BlockCode(
    "Choice(words: ${placed.block.words()}${placed.heightWhenStretched()})",
    joinedChoice,
    smallerWhilePressed,
)

private fun Block.words(): String = swiftArray(lines.first())

private val joinedChoice = """
private struct Choice: View {
    let words: [String]
    var height: CGFloat = 46
    @State var pickedIndex = 0

    var body: some View {
        HStack(spacing: 0) {
            ForEach(words.indices, id: \.self) { index in
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    Text(words[index])
                        .style(size: 13, weight: .bold, lineHeight: 18)
                        .foregroundStyle(isPicked ? onPrimary : fillText)
                        .lineLimit(1)
                        .padding(.horizontal, 4)
                        .frame(maxWidth: .infinity, minHeight: height - 8)
                        .background(isPicked ? primary : Color.clear, in: pickedCorners)
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
        .padding(4)
        .background(fillColor, in: choiceCorners)
        .overlay { choiceCorners.strokeBorder(textColor, lineWidth: outlineWidth) }
    }
}
"""

private val choiceOfChips = """
private struct Choice: View {
    let words: [String]
    @State var pickedIndex = 0

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    Text(words[index])
                        .style(size: 13, weight: .bold, lineHeight: 18)
                        .foregroundStyle(isPicked ? onPrimary : fillText)
                        .lineLimit(1)
                        .padding(.horizontal, 16)
                        .frame(minHeight: 40)
                        .background(isPicked ? primary : fillColor, in: chipCorners)
                        .overlay { if !isPicked { chipCorners.strokeBorder(textColor, lineWidth: outlineWidth) } }
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""

private val choiceInRows = """
private struct Choice: View {
    let words: [String]
    @State var pickedIndex = 0

    var body: some View {
        VStack(spacing: 0) {
            ForEach(words.indices, id: \.self) { index in
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    HStack(spacing: 14) {
                        Circle()
                            .strokeBorder(textColor, lineWidth: outlineWidth)
                            .frame(width: 24, height: 24)
                            .overlay { if isPicked { Circle().fill(primary).frame(width: 13, height: 13) } }
                        Text(words[index])
                            .style(size: 16, lineHeight: 24)
                            .foregroundStyle(textColor)
                            .lineLimit(1)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .frame(minHeight: 44)
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
    }
}
"""
