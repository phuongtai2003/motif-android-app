package dev.taiphuong.motif.core.render.code.swiftui.reading

internal val plainParagraph = """
private struct Paragraph: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(textColor)
            .lineLimit(6)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""

internal val quote = """
private struct Paragraph: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(textColor)
            .lineLimit(6)
            .padding(.vertical, 4)
            .padding(.leading, 18)
            .background(alignment: .leading) { Capsule(style: .circular).fill(accent).frame(width: 4) }
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}
"""
