package dev.taiphuong.motif.core.render.code.swiftui.reading

internal val largeTitle = titleIn("textColor")
internal val coloredTitle = titleIn("primaryText")

private fun titleIn(color: String): String = """
private struct Title: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 30, weight: .bold, lineHeight: 36)
            .tracking(-0.4)
            .foregroundStyle($color)
            .lineLimit(3)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""

internal val markedTitle = """
private struct Title: View {
    let text: String

    var body: some View {
        ViewThatFits(in: .horizontal) {
            MarkedTitle(text: text)
            MarkedTitle(text: text, maxWidth: .infinity)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct MarkedTitle: View {
    let text: String
    var maxWidth: CGFloat?

    var body: some View {
        Text(text)
            .style(size: 30, weight: .bold, lineHeight: 36)
            .tracking(-0.4)
            .foregroundStyle(onPrimary)
            .lineLimit(2)
            .frame(maxWidth: maxWidth, alignment: .leading)
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(primary, in: markerCorners)
    }
}
"""
