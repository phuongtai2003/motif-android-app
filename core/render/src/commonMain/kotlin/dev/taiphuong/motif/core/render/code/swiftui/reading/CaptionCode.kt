package dev.taiphuong.motif.core.render.code.swiftui.reading

internal val plainCaption = """
private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 13, lineHeight: 18)
            .foregroundStyle(quietText)
            .lineLimit(2)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""

internal val captionInCapitals = """
private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 11.5, weight: .bold, lineHeight: 18)
            .tracking(1.1)
            .textCase(.uppercase)
            .foregroundStyle(quietText)
            .lineLimit(2)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""

internal val captionChip = """
private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 13, weight: .bold, lineHeight: 18)
            .foregroundStyle(onAccent)
            .lineLimit(1)
            .padding(.horizontal, 12)
            .padding(.vertical, 5)
            .background(accent, in: Capsule(style: .circular))
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""
