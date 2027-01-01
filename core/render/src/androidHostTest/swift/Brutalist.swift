import SwiftUI

private let pageColor = Color(hex: 0xFFD8C2)
private let panelColor = Color(hex: 0x3A150A)
private let textColor = Color(hex: 0x3A150A)
private let quietText = Color(hex: 0x714A3B)
private let primary = Color(hex: 0xC2410C)
private let onPrimary = Color(hex: 0xF5F5F5)
private let accent = Color(hex: 0xE8587A)
private let onAccent = Color(hex: 0x111111)
private let fillColor = Color(hex: 0x3A150A)
private let fillText = Color(hex: 0xF5F5F5)
private let quietOnFill = Color(hex: 0xBBACA7)
private let corners = RoundedRectangle(cornerRadius: 2, style: .circular)
private let headerCorners = RoundedRectangle(cornerRadius: 1, style: .circular)
private let boxCorners = RoundedRectangle(cornerRadius: 0.8, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)
private let textColorOnPanel = Color(hex: 0xF5F5F5)
private let lineColorOnPanel = textColorOnPanel.opacity(0.18)
private let fillColorOnPanel = Color(hex: 0xFFD8C2, opacity: 0.55)

struct BrutalistView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    VStack(alignment: .leading, spacing: 16) {
                        Caption(text: "Third quarter")
                        Title(text: "Sales went up")
                    }
                    VStack(alignment: .leading, spacing: 16) {
                        BigValue(value: "1.2 M", caption: "Euro", size: 68, isCentered: true)
                        Panel {
                            Caption(text: "By region")
                            VStack(spacing: 10) {
                                ItemOnPanel(emoji: "🏙️", title: "North", detail: "Two new shops", value: "58")
                                ItemOnPanel(emoji: "🌊", title: "South", detail: "One closed", value: "55")
                            }
                            VStack(spacing: 0) {
                                CheckItemOnPanel(text: "Report sent", isDone: true)
                                CheckItemOnPanel(text: "Call the south", isDone: false)
                            }
                        }
                        Item(emoji: "🏆", title: "Best week", detail: "In August", value: "31")
                        CheckItem(text: "Plan the winter", isDone: false)
                        Panel {
                            HStack(spacing: 14) {
                                Picture(emoji: "📈", size: 76)
                                    .frame(width: 76)
                                BigValueOnPanel(value: "12 %", caption: "More than last year", size: 40)
                            }
                        }
                        Paragraph(text: "Three shops opened, one closed.")
                        Panel {
                            ParagraphOnPanel(text: "The next report comes in January.")
                        }
                        TwoSides(firstName: "North", first: "58", secondName: "South", second: "55", size: 40)
                        CenteredLines(first: "Next quarter", large: "we open in the harbor", last: "and stay there")
                        VStack(spacing: 0) {
                            HeaderRow(cells: ["Shop", "Sales"])
                            CellRow(cells: ["Harbor", "31"])
                        }
                        Panel {
                            VStack(spacing: 0) {
                                CellRowOnPanel(cells: ["Old town", "27"])
                                Line()
                                CellRowOnPanel(cells: ["Station", "12"])
                            }
                        }
                        Tags(words: ["Shops", "2026"])
                        Panel {
                            TagsOnPanel(words: ["Plan", "Winter"])
                        }
                        Message(text: "Are these numbers final?", isMine: false, maxWidth: 250)
                        Panel {
                            VStack(spacing: 8) {
                                MessageOnPanel(text: "And the south?", isMine: false, maxWidth: 224)
                                MessageOnPanel(text: "It recovers.", isMine: true, maxWidth: 224)
                            }
                        }
                    }
                    .padding(.top, 16)
                    Spacer(minLength: 0)
                }
                .padding(24)
                .frame(maxWidth: 360, minHeight: page.size.height)
                .frame(maxWidth: .infinity)
            }
        }
        .background(pageColor)
    }
}

private struct Panel<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 11) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(16)
            .background(panelColor, in: corners)
            .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 4) }
    }
}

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
            .background(primary, in: corners)
    }
}

private struct BigValue: View {
    let value: String
    var caption = ""
    let size: CGFloat
    var isCentered = false

    var body: some View {
        VStack(alignment: isCentered ? .center : .leading, spacing: 4) {
            Text(value)
                .style(size: size, weight: .bold, lineHeight: size * 1.18)
                .tracking(size * -0.022)
                .foregroundStyle(onPrimary)
                .lineLimit(1)
                .minimumScaleFactor(0.5)
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle(onPrimary)
                    .multilineTextAlignment(isCentered ? .center : .leading)
                    .lineLimit(2)
            }
        }
        .frame(maxWidth: .infinity, alignment: isCentered ? .center : .leading)
        .padding(.horizontal, 20)
        .padding(.vertical, 18)
        .background(primary, in: corners)
        .overlay { corners.strokeBorder(textColor, lineWidth: 4) }
    }
}

private struct ItemOnPanel: View {
    var emoji = ""
    let title: String
    var detail = ""
    var value = ""

    var body: some View {
        HStack(spacing: 12) {
            if !emoji.isEmpty {
                Text(emoji)
                    .font(.system(size: 22))
                    .frame(width: 32, height: 28)
            }
            VStack(alignment: .leading, spacing: 0) {
                Text(title)
                    .style(size: 15, weight: .bold, lineHeight: 20)
                    .foregroundStyle(textColor)
                    .lineLimit(2)
                if !detail.isEmpty {
                    Text(detail)
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(textColor)
                        .lineLimit(1)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if !value.isEmpty {
                Text(value)
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(textColor)
                    .multilineTextAlignment(.trailing)
                    .lineLimit(2)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(fillColorOnPanel, in: corners)
        .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 4) }
    }
}

private struct CheckItemOnPanel: View {
    let text: String
    @State var isDone: Bool

    var body: some View {
        Button { isDone.toggle() } label: {
            HStack(spacing: 14) {
                CheckBoxOnPanel(isDone: isDone, shape: boxCorners)
                Text(text)
                    .style(size: 16, lineHeight: 24)
                    .foregroundStyle(textColorOnPanel)
                    .multilineTextAlignment(.leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.vertical, 8)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityValue(isDone ? "On" : "Off")
        .accessibilityAddTraits(.isToggle)
    }
}

private struct CheckBoxOnPanel<Outline: InsettableShape>: View {
    let isDone: Bool
    let shape: Outline

    var body: some View {
        ZStack {
            if isDone {
                shape.fill(primary)
                CheckMark()
                    .stroke(textColorOnPanel, style: StrokeStyle(lineWidth: 2.6, lineCap: .round, lineJoin: .round))
                    .frame(width: 14, height: 14)
            } else {
                shape.strokeBorder(textColorOnPanel, lineWidth: 4)
            }
        }
        .frame(width: 24, height: 24)
    }
}

private struct CheckMark: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.width * 0.08, y: rect.height * 0.55))
        path.addLine(to: CGPoint(x: rect.width * 0.38, y: rect.height * 0.85))
        path.addLine(to: CGPoint(x: rect.width * 0.95, y: rect.height * 0.2))
        return path
    }
}

private struct SmallerWhilePressed: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .contentShape(Rectangle())
            .scaleEffect(configuration.isPressed ? 0.93 : 1)
            .animation(pressMotion, value: configuration.isPressed)
    }
}

private struct Item: View {
    var emoji = ""
    let title: String
    var detail = ""
    var value = ""

    var body: some View {
        HStack(spacing: 12) {
            if !emoji.isEmpty {
                Text(emoji)
                    .font(.system(size: 22))
                    .frame(width: 32, height: 28)
            }
            VStack(alignment: .leading, spacing: 0) {
                Text(title)
                    .style(size: 15, weight: .bold, lineHeight: 20)
                    .foregroundStyle(fillText)
                    .lineLimit(2)
                if !detail.isEmpty {
                    Text(detail)
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(quietOnFill)
                        .lineLimit(1)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if !value.isEmpty {
                Text(value)
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(fillText)
                    .multilineTextAlignment(.trailing)
                    .lineLimit(2)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(fillColor, in: corners)
        .overlay { corners.strokeBorder(textColor, lineWidth: 4) }
    }
}

private struct CheckItem: View {
    let text: String
    @State var isDone: Bool

    var body: some View {
        Button { isDone.toggle() } label: {
            HStack(spacing: 14) {
                CheckBox(isDone: isDone, shape: boxCorners)
                Text(text)
                    .style(size: 16, lineHeight: 24)
                    .foregroundStyle(textColor)
                    .multilineTextAlignment(.leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.vertical, 8)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityValue(isDone ? "On" : "Off")
        .accessibilityAddTraits(.isToggle)
    }
}

private struct CheckBox<Outline: InsettableShape>: View {
    let isDone: Bool
    let shape: Outline

    var body: some View {
        ZStack {
            if isDone {
                shape.fill(primary)
                CheckMark()
                    .stroke(onPrimary, style: StrokeStyle(lineWidth: 2.6, lineCap: .round, lineJoin: .round))
                    .frame(width: 14, height: 14)
            } else {
                shape.strokeBorder(textColor, lineWidth: 4)
            }
        }
        .frame(width: 24, height: 24)
    }
}

private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.5))
            .frame(width: size, height: size)
            .background(accent, in: Circle())
            .overlay { Circle().strokeBorder(textColorOnPanel, lineWidth: 4) }
            .frame(maxWidth: .infinity)
    }
}

private struct BigValueOnPanel: View {
    let value: String
    var caption = ""
    let size: CGFloat
    var isCentered = false

    var body: some View {
        VStack(alignment: isCentered ? .center : .leading, spacing: 4) {
            Text(value)
                .style(size: size, weight: .bold, lineHeight: size * 1.18)
                .tracking(size * -0.022)
                .foregroundStyle(textColorOnPanel)
                .lineLimit(1)
                .minimumScaleFactor(0.5)
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle(textColorOnPanel)
                    .multilineTextAlignment(isCentered ? .center : .leading)
                    .lineLimit(2)
            }
        }
        .frame(maxWidth: .infinity, alignment: isCentered ? .center : .leading)
        .padding(.horizontal, 20)
        .padding(.vertical, 18)
        .background(primary, in: corners)
        .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 4) }
    }
}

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

private struct ParagraphOnPanel: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(textColorOnPanel)
            .lineLimit(6)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct TwoSides: View {
    let firstName: String
    let first: String
    let secondName: String
    let second: String
    let size: CGFloat
    @ScaledMetric var height: CGFloat = 118

    var body: some View {
        HStack(spacing: 10) {
            Side(name: firstName, number: first, size: size, color: onPrimary, fill: primary)
            Side(name: secondName, number: second, size: size, color: onAccent, fill: accent)
        }
        .frame(height: height)
    }
}

private struct Side: View {
    let name: String
    let number: String
    let size: CGFloat
    let color: Color
    let fill: Color

    var body: some View {
        VStack(spacing: 0) {
            Text(name)
                .style(size: 13, weight: .bold, lineHeight: 18)
            Text(number)
                .style(size: size, weight: .bold, lineHeight: 56)
                .tracking(-0.4)
                .minimumScaleFactor(0.5)
        }
        .foregroundStyle(color)
        .lineLimit(1)
        .padding(.horizontal, 8)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(fill, in: corners)
        .overlay { corners.strokeBorder(textColor, lineWidth: 4) }
    }
}

private struct CenteredLines: View {
    let first: String
    let large: String
    let last: String

    var body: some View {
        VStack(spacing: 10) {
            QuietLine(text: first)
            ViewThatFits(in: .horizontal) {
                MarkedLine(text: large)
                MarkedLine(text: large, maxWidth: .infinity)
            }
            QuietLine(text: last)
        }
        .frame(maxWidth: .infinity)
    }
}

private struct MarkedLine: View {
    let text: String
    var maxWidth: CGFloat?

    var body: some View {
        Text(text)
            .style(size: 26, weight: .bold, lineHeight: 34)
            .foregroundStyle(onPrimary)
            .multilineTextAlignment(.center)
            .lineLimit(3)
            .frame(maxWidth: maxWidth)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            .background(primary, in: corners)
    }
}

private struct QuietLine: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 17, lineHeight: 26)
            .foregroundStyle(quietText)
            .multilineTextAlignment(.center)
            .lineLimit(2)
    }
}

private struct HeaderRow: View {
    let cells: [String]

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(cells.indices, id: \.self) { column in
                let isAtEnd = column > 0 && column == cells.count - 1
                Text(cells[column])
                    .style(size: 14, weight: .bold, lineHeight: 20)
                    .foregroundStyle(onPrimary)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .padding(.horizontal, 8)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
        .background(primary, in: headerCorners)
    }
}

private struct CellRow: View {
    let cells: [String]

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(cells.indices, id: \.self) { column in
                let isAtEnd = column > 0 && column == cells.count - 1
                Text(cells[column])
                    .style(size: 14, weight: column == 0 ? .bold : .regular, lineHeight: 20)
                    .foregroundStyle(textColor)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .padding(.horizontal, 8)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
    }
}

private struct CellRowOnPanel: View {
    let cells: [String]

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(cells.indices, id: \.self) { column in
                let isAtEnd = column > 0 && column == cells.count - 1
                Text(cells[column])
                    .style(size: 14, weight: column == 0 ? .bold : .regular, lineHeight: 20)
                    .foregroundStyle(textColorOnPanel)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .padding(.horizontal, 8)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
    }
}

private struct Line: View {
    var body: some View {
        lineColorOnPanel.frame(height: 1)
    }
}

private struct Tags: View {
    let words: [String]

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                Text(words[index])
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .overlay { corners.strokeBorder(textColor, lineWidth: 4) }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct WrappingRow: Layout {
    let spacing: CGFloat

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        frames(of: subviews, in: proposal.width ?? .infinity).reduce(CGRect.zero) { $0.union($1) }.size
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        for (subview, frame) in zip(subviews, frames(of: subviews, in: bounds.width)) {
            let corner = CGPoint(x: bounds.minX + frame.minX, y: bounds.minY + frame.minY)
            subview.place(at: corner, proposal: ProposedViewSize(frame.size))
        }
    }

    private func frames(of subviews: Subviews, in width: CGFloat) -> [CGRect] {
        var corner = CGPoint.zero
        var rowHeight: CGFloat = 0
        return subviews.map { subview in
            let size = subview.sizeThatFits(ProposedViewSize(width: width, height: nil))
            if corner.x > 0, corner.x + size.width > width {
                corner = CGPoint(x: 0, y: corner.y + rowHeight + spacing)
                rowHeight = 0
            }
            let frame = CGRect(origin: corner, size: size)
            corner.x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
            return frame
        }
    }
}

private struct TagsOnPanel: View {
    let words: [String]

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                Text(words[index])
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(textColorOnPanel)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 4) }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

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
                if isMine { corners.fill(primary) } else { corners.fill(fillColor) }
            }
            .overlay { if !isMine { corners.strokeBorder(textColor, lineWidth: 4) } }
            .frame(maxWidth: maxWidth, alignment: isMine ? .trailing : .leading)
            .frame(maxWidth: .infinity, alignment: isMine ? .trailing : .leading)
    }
}

private struct MessageOnPanel: View {
    let text: String
    let isMine: Bool
    let maxWidth: CGFloat

    var body: some View {
        Text(text)
            .style(size: 15, lineHeight: 21)
            .foregroundStyle(isMine ? textColorOnPanel : textColor)
            .lineLimit(4)
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background {
                if isMine { corners.fill(primary) } else { corners.fill(fillColorOnPanel) }
            }
            .overlay { if !isMine { corners.strokeBorder(textColorOnPanel, lineWidth: 4) } }
            .frame(maxWidth: maxWidth, alignment: isMine ? .trailing : .leading)
            .frame(maxWidth: .infinity, alignment: isMine ? .trailing : .leading)
    }
}

private struct TextStyle: ViewModifier {
    @ScaledMetric var size: CGFloat
    @ScaledMetric var lineHeight: CGFloat
    let weight: Font.Weight

    init(size: CGFloat, lineHeight: CGFloat, weight: Font.Weight) {
        let growsLike: Font.TextStyle = size < 24 ? .body : .largeTitle
        _size = ScaledMetric(wrappedValue: size, relativeTo: growsLike)
        _lineHeight = ScaledMetric(wrappedValue: lineHeight, relativeTo: growsLike)
        self.weight = weight
    }

    func body(content: Content) -> some View {
        let extra = lineHeight - size * 1.193
        content
            .font(.system(size: size, weight: weight))
            .lineSpacing(extra)
            .fixedSize(horizontal: false, vertical: true)
            .padding(.vertical, extra / 2)
    }
}

private extension View {
    func style(size: CGFloat, weight: Font.Weight = .regular, lineHeight: CGFloat) -> some View {
        modifier(TextStyle(size: size, lineHeight: lineHeight, weight: weight))
    }
}

private extension Color {
    init(hex: UInt32, opacity: Double = 1) {
        self.init(
            .sRGB,
            red: Double(hex >> 16 & 0xFF) / 255,
            green: Double(hex >> 8 & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255,
            opacity: opacity
        )
    }
}

#Preview {
    BrutalistView()
}
