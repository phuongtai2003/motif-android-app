import SwiftUI

private let pageColor = Color(hex: 0xFFF4EC)
private let panelColor = Color(hex: 0xFFFFFF)
private let textColor = Color(hex: 0x2B1712)
private let quietText = Color(hex: 0x65514B)
private let lineColor = textColor.opacity(0.18)
private let primary = Color(hex: 0xC8452B)
private let onPrimary = Color(hex: 0xFFFFFF)
private let primaryText = Color(hex: 0xB74129)
private let accent = Color(hex: 0xF2A541)
private let onAccent = Color(hex: 0x111111)
private let corners = RoundedRectangle(cornerRadius: 32, style: .circular)
private let cardCorners = RoundedRectangle(cornerRadius: 20, style: .circular)
private let stickerCorners = RoundedRectangle(cornerRadius: 22, style: .circular)
private let tagCorners = RoundedRectangle(cornerRadius: 16, style: .circular)
private let myMessageCorners = UnevenRoundedRectangle(
    topLeadingRadius: 20, bottomLeadingRadius: 20, bottomTrailingRadius: 4, topTrailingRadius: 20, style: .circular
)
private let messageCorners = UnevenRoundedRectangle(
    topLeadingRadius: 20, bottomLeadingRadius: 4, bottomTrailingRadius: 20, topTrailingRadius: 20, style: .circular
)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)
private let quietTextOnPanel = Color(hex: 0x655450)
private let fillColorOnPanel = Color(hex: 0xFFF4EC, opacity: 0.55)

struct PlayfulView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    VStack(alignment: .leading, spacing: 17) {
                        Caption(text: "Every Thursday")
                        Title(text: "Soup for a rainy day")
                    }
                    VStack(alignment: .leading, spacing: 17) {
                        WideScene(emoji: "🍜", height: 132)
                        Panel {
                            BigValue(value: "4", caption: "Plates", size: 68)
                            VStack(spacing: 10) {
                                Item(emoji: "🧅", title: "Onions", detail: "cut small", value: "2")
                                Item(emoji: "🥕", title: "Carrots", detail: "in rings", value: "4")
                                Item(emoji: "🧄", title: "Garlic")
                            }
                        }
                        HStack(spacing: 14) {
                            Picture(emoji: "🥄", size: 72)
                                .frame(width: 76)
                            Paragraph(text: "Stir it slowly.")
                        }
                        TwoSides(firstName: "Soup", first: "58", secondName: "Stew", second: "55", size: 40)
                        Panel {
                            VStack(spacing: 8) {
                                Message(text: "Is it ready?", isMine: false, maxWidth: 221)
                                Message(
                                    text: "Two more minutes, then you can bring the bowls and the big spoon.",
                                    isMine: true,
                                    maxWidth: 221
                                )
                            }
                        }
                        CenteredLines(
                            first: "Turn the heat down",
                            large: "and wait for the first bubble",
                            last: "then add the noodles"
                        )
                        VStack(spacing: 0) {
                            CheckItem(text: "Cut the onions", isDone: true)
                            CheckItem(text: "Boil the water", isDone: false)
                        }
                        VStack(spacing: 0) {
                            HeaderRow(cells: ["Day", "Soup", "Guests"])
                            CellRow(cells: ["Mon", "Ramen", "4"])
                            Line()
                            CellRow(cells: ["Tue", "Borscht", "12"])
                        }
                        Tags(words: ["Warm", "Quick", "For four"])
                    }
                    .padding(.top, 17)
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
        VStack(alignment: .leading, spacing: 12) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(18)
            .background(panelColor, in: corners)
    }
}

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

private struct Title: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 30, weight: .bold, lineHeight: 36)
            .tracking(-0.4)
            .foregroundStyle(textColor)
            .lineLimit(3)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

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
                .foregroundStyle(primary)
                .lineLimit(1)
                .minimumScaleFactor(0.5)
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle(quietTextOnPanel)
                    .multilineTextAlignment(isCentered ? .center : .leading)
                    .lineLimit(2)
            }
        }
        .frame(maxWidth: .infinity, alignment: isCentered ? .center : .leading)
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
                    .frame(width: 44, height: 44)
                    .background(accent, in: stickerCorners)
            }
            VStack(alignment: .leading, spacing: 0) {
                Text(title)
                    .style(size: 15, weight: .bold, lineHeight: 20)
                    .foregroundStyle(textColor)
                    .lineLimit(2)
                if !detail.isEmpty {
                    Text(detail)
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(quietTextOnPanel)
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
            .frame(maxWidth: .infinity)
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
        .background(fill, in: cardCorners)
    }
}

private struct Message: View {
    let text: String
    let isMine: Bool
    let maxWidth: CGFloat

    var body: some View {
        Text(text)
            .style(size: 15, lineHeight: 21)
            .foregroundStyle(isMine ? onPrimary : textColor)
            .lineLimit(4)
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background {
                if isMine { myMessageCorners.fill(primary) } else { messageCorners.fill(fillColorOnPanel) }
            }
            .frame(maxWidth: maxWidth, alignment: isMine ? .trailing : .leading)
            .frame(maxWidth: .infinity, alignment: isMine ? .trailing : .leading)
    }
}

private struct CenteredLines: View {
    let first: String
    let large: String
    let last: String

    var body: some View {
        VStack(spacing: 10) {
            QuietLine(text: first)
            Text(large)
                .style(size: 26, weight: .bold, lineHeight: 34)
                .foregroundStyle(primaryText)
                .multilineTextAlignment(.center)
                .lineLimit(3)
            QuietLine(text: last)
        }
        .frame(maxWidth: .infinity)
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

private struct CheckItem: View {
    let text: String
    @State var isDone: Bool

    var body: some View {
        Button { isDone.toggle() } label: {
            HStack(spacing: 14) {
                CheckBox(isDone: isDone, shape: Circle())
                Text(text)
                    .style(size: 16, lineHeight: 24)
                    .strikethrough(isDone)
                    .foregroundStyle(isDone ? quietText : textColor)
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
                shape.strokeBorder(textColor, lineWidth: 1.5)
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

private struct HeaderRow: View {
    let cells: [String]

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(cells.indices, id: \.self) { column in
                let isAtEnd = column > 0 && column == cells.count - 1
                Text(cells[column])
                    .style(size: 14, weight: .bold, lineHeight: 20)
                    .foregroundStyle(quietText)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
        .padding(.bottom, 1.5)
        .overlay(alignment: .bottom) { textColor.opacity(0.5).frame(height: 1.5) }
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
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
    }
}

private struct Line: View {
    var body: some View {
        lineColor.frame(height: 1)
    }
}

private struct Tags: View {
    let words: [String]

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                Text(words[index])
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(onAccent)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .background(accent, in: tagCorners)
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
    PlayfulView()
}
