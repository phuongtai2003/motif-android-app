package dev.taiphuong.motif.core.render.code.swiftui

import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.code.circlesOf
import dev.taiphuong.motif.core.render.code.isBlurred
import dev.taiphuong.motif.core.render.code.isSeeThrough
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.Frame

internal fun panelPiece(tokens: DesignTokens): String = when {
    tokens.isBlurred() -> blurredPanel
    tokens.isSeeThrough() -> seeThroughPanel
    else -> opaquePanel
}

internal fun panelCall(panel: Frame, page: BlockPage, tokens: DesignTokens): String {
    if (!tokens.isSeeThrough()) return "Panel"
    val sizes = page.circlesOf(panel)
    val circles = listOfNotNull(
        sizes.accentSize?.let { "accentSize: $it" },
        sizes.primarySize?.let { "primarySize: $it" },
    )
    return if (circles.isEmpty()) "Panel" else "Panel(${circles.joinToString()})"
}

private val opaquePanel = """
private struct Panel<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: panelGap) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(panelPadding)
            .background(panelColor, in: corners)
            .overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }
    }
}
"""

private const val CIRCLES = """
    private var circles: some View {
        Color.clear
            .overlay(alignment: .topTrailing) {
                Circle().fill(accentCircle).frame(width: accentSize, height: accentSize)
            }
            .overlay(alignment: .bottomLeading) {
                Circle().fill(primaryCircle).frame(width: primarySize, height: primarySize)
            }
            .padding(.horizontal, -24)
            .padding(.vertical, -12)
    }
}
"""

private val seeThroughPanel = """
private struct Panel<Content: View>: View {
    var accentSize: CGFloat = 0
    var primarySize: CGFloat = 0
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: panelGap) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(panelPadding)
            .background(panelColor, in: corners)
            .overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }
            .background { circles }
    }
""" + CIRCLES

private val blurredPanel = """
private struct Panel<Content: View>: View {
    var accentSize: CGFloat = 0
    var primarySize: CGFloat = 0
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: panelGap) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(panelPadding)
            .background(panelColor, in: corners)
            .background {
                circles
                    .padding(40)
                    .background(pageColor)
                    .blur(radius: blurRadius)
                    .padding(-40)
                    .mask { corners }
                    .background(pageColor, in: corners)
            }
            .overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }
            .background { circles }
    }
""" + CIRCLES
