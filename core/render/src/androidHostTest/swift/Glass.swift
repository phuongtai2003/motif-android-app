import SwiftUI

private let pageColor = Color(hex: 0x1B1333)
private let panelColor = Color(hex: 0x2C214D, opacity: 0.2)
private let textColor = Color(hex: 0xF3EDFF)
private let lineColor = textColor.opacity(0.18)
private let primary = Color(hex: 0xC7A0FF)
private let onPrimary = Color(hex: 0x111111)
private let accent = Color(hex: 0xC2683A)
private let accentCircle = Color(hex: 0x94533F)
private let primaryCircle = Color(hex: 0x6F5897)
private let corners = RoundedRectangle(cornerRadius: 28, style: .circular)
private let markerCorners = RoundedRectangle(cornerRadius: 20, style: .circular)
private let tagCorners = RoundedRectangle(cornerRadius: 16, style: .circular)
private let headerCorners = RoundedRectangle(cornerRadius: 12, style: .circular)
private let boxCorners = RoundedRectangle(cornerRadius: 8, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)
private let quietTextOnPanel = Color(hex: 0xDBD5E9)
private let primaryTextOnPanel = Color(hex: 0xDDC7FF)

struct GlassView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    Panel(accentSize: 210, primarySize: 164) {
                        Caption(text: "Night train 482")
                        Title(text: "Sleep your way to Bergen")
                        HStack(spacing: 14) {
                            Picture(emoji: "🚂", size: 72)
                                .frame(width: 76)
                            BigValue(value: "7 h", caption: "Until Bergen", size: 40)
                        }
                        Paragraph(text: "The dining car closes at eleven. Breakfast comes to your door.")
                        TwoSides(firstName: "Oslo", first: "22:05", secondName: "Bergen", second: "06:51", size: 40)
                        CenteredLines(
                            first: "The lights go out",
                            large: "somewhere after Voss",
                            last: "and the lake is black"
                        )
                        VStack(spacing: 0) {
                            Item(emoji: "🛏️", title: "Lower berth", detail: "Coach 14", value: "32")
                            Line()
                            Item(emoji: "🧳", title: "Two bags", detail: "Under the berth")
                        }
                        VStack(spacing: 0) {
                            CheckItem(text: "Ticket", isDone: true)
                            CheckItem(text: "Passport", isDone: false)
                        }
                        VStack(spacing: 0) {
                            HeaderRow(cells: ["Coach", "Berth", "Platform"])
                            CellRow(cells: ["14", "32, lower", "19"])
                            Line()
                            CellRow(cells: ["15", "7, upper", "19"])
                        }
                        Tags(words: ["Quiet", "Window"])
                        VStack(spacing: 8) {
                            Message(text: "Are you on board?", isMine: false, maxWidth: 218)
                            Message(text: "Just found my berth.", isMine: true, maxWidth: 218)
                        }
                    }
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
    var accentSize: CGFloat = 0
    var primarySize: CGFloat = 0
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 13) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(20)
            .background(panelColor, in: corners)
            .background {
                circles
                    .padding(40)
                    .background(pageColor)
                    .blur(radius: 14)
                    .padding(-40)
                    .mask { corners }
                    .background(pageColor, in: corners)
            }
            .overlay { corners.strokeBorder(textColor, lineWidth: 1) }
            .background { circles }
    }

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

private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 11.5, weight: .bold, lineHeight: 18)
            .tracking(1.1)
            .textCase(.uppercase)
            .foregroundStyle(quietTextOnPanel)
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
            .foregroundStyle(primaryTextOnPanel)
            .lineLimit(3)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.46))
            .frame(width: size, height: size)
            .background(accent, in: Flower())
            .frame(maxWidth: .infinity)
    }
}

private struct Flower: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        for degrees in stride(from: 0.0, to: 360, by: 2) {
            let angle = degrees * .pi / 180
            let radius = min(rect.width, rect.height) / 2 * (0.9 + 0.1 * cos(9 * angle))
            let point = CGPoint(x: rect.midX + radius * sin(angle), y: rect.midY - radius * cos(angle))
            if degrees == 0 { path.move(to: point) } else { path.addLine(to: point) }
        }
        path.closeSubpath()
        return path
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
                .foregroundStyle(textColor)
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

private struct TwoSides: View {
    let firstName: String
    let first: String
    let secondName: String
    let second: String
    let size: CGFloat
    @ScaledMetric var height: CGFloat = 90

    var body: some View {
        HStack(spacing: 0) {
            Side(name: firstName, number: first, size: size)
            lineColor.frame(width: 1.5)
            Side(name: secondName, number: second, size: size)
        }
        .frame(height: height)
    }
}

private struct Side: View {
    let name: String
    let number: String
    let size: CGFloat

    var body: some View {
        VStack(spacing: 0) {
            Text(name)
                .style(size: 13, weight: .bold, lineHeight: 18)
                .foregroundStyle(quietTextOnPanel)
            Text(number)
                .style(size: size, weight: .bold, lineHeight: 56)
                .tracking(-0.4)
                .foregroundStyle(textColor)
                .minimumScaleFactor(0.5)
        }
        .lineLimit(1)
        .padding(.horizontal, 8)
        .frame(maxWidth: .infinity)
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
            .background(primary, in: markerCorners)
    }
}

private struct QuietLine: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 17, lineHeight: 26)
            .foregroundStyle(quietTextOnPanel)
            .multilineTextAlignment(.center)
            .lineLimit(2)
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
        .padding(.vertical, 10)
    }
}

private struct Line: View {
    var body: some View {
        lineColor.frame(height: 1)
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
                shape.strokeBorder(textColor, lineWidth: 1)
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
                    .overlay { tagCorners.strokeBorder(textColor, lineWidth: 1) }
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
    GlassView()
}
