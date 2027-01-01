package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.navigationItems
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.swiftText
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun navigationCode(placed: PlacedBlock, function: String): BlockCode {
    val items = placed.block.navigationItems().joinToString { "(${swiftText(it.icon)}, ${swiftText(it.name)})" }
    return BlockCode(
        "NavigationRow(items: [$items]${placed.heightWhenStretched()})",
        function,
        smallerWhilePressed,
    )
}

internal val navigationWithPill = navigation(
    item = """
                    VStack(spacing: 0) {
                        Text(item.icon)
                            .style(size: 19, lineHeight: 23)
                            .foregroundStyle(isPicked ? onPrimary : fillText)
                            .frame(minWidth: 56, minHeight: 32)
                            .background(isPicked ? primary : Color.clear, in: Capsule(style: .circular))
                        Text(item.name)
                            .style(size: 12, weight: isPicked ? .bold : .medium, lineHeight: 18)
                            .foregroundStyle(fillText)
                    }
                    .lineLimit(1)
                    .padding(.vertical, 6)
                    .frame(maxWidth: .infinity, minHeight: height)
    """,
    look = """
        .padding(.horizontal, 4)
        .background(fillColor, in: navigationCorners)
        .overlay { navigationCorners.strokeBorder(textColor, lineWidth: borderWidth) }""",
)

internal val navigationWithLine = navigation(
    item = """
                    VStack(spacing: 0) {
                        Capsule(style: .circular)
                            .fill(isPicked ? primary : Color.clear)
                            .frame(width: 36, height: 4)
                        Text(item.icon)
                            .style(size: 19, lineHeight: 23)
                            .frame(minHeight: 32)
                        Text(item.name)
                            .style(size: 12, weight: isPicked ? .bold : .medium, lineHeight: 18)
                    }
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .padding(.vertical, 6)
                    .frame(maxWidth: .infinity, minHeight: height)
    """,
    look = """
        .padding(.horizontal, 4)""",
)

internal val floatingNavigation = navigation(
    item = """
                    HStack(spacing: 6) {
                        Text(item.icon)
                            .style(size: 21, lineHeight: 25)
                        if isPicked {
                            Text(item.name)
                                .style(size: 13, weight: .bold, lineHeight: 18)
                        }
                    }
                    .foregroundStyle(isPicked ? onPrimary : fillText)
                    .lineLimit(1)
                    .padding(.horizontal, isPicked ? 16 : 0)
                    .frame(maxWidth: isPicked ? nil : .infinity, minHeight: 50)
                    .background(isPicked ? primary : Color.clear, in: Capsule(style: .circular))
    """,
    itemModifiers = """
                .layoutPriority(isPicked ? 1 : 0)""",
    look = """
        .padding(.horizontal, 8)
        .frame(minHeight: height)
        .background(fillColor, in: Capsule(style: .circular))
        .overlay { Capsule(style: .circular).strokeBorder(textColor, lineWidth: borderWidth) }""",
)

private fun navigation(item: String, itemModifiers: String = "", look: String): String = """
private struct NavigationRow: View {
    let items: [(icon: String, name: String)]
    var height: CGFloat = 68
    @State var pickedIndex = 0

    var body: some View {
        HStack(spacing: 0) {
            ForEach(items.indices, id: \.self) { index in
                let item = items[index]
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    ${item.trim()}
                }
                .buttonStyle(SmallerWhilePressed())$itemModifiers
                .accessibilityLabel(item.name.isEmpty ? item.icon : item.name)
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }$look
    }
}
"""
