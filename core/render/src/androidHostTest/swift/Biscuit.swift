import SwiftUI

private let pageColor = Color(hex: 0xDDF5E8)
private let panelColor = Color(hex: 0xFFFFFF)
private let textColor = Color(hex: 0x21382E)
private let primary = Color(hex: 0x6DBB9A)
private let onPrimary = Color(hex: 0x111111)
private let accent = Color(hex: 0xFFC9A3)
private let onAccent = Color(hex: 0x111111)
private let corners = RoundedRectangle(cornerRadius: 30, style: .circular)
private let tagCorners = RoundedRectangle(cornerRadius: 16, style: .circular)
private let buttonCorners = RoundedRectangle(cornerRadius: 29, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)

struct BiscuitAlertView: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Panel {
                Picture(emoji: "🐈", size: 116)
                Title(text: "Have you seen Olive?")
                Paragraph(text: "Gray, shy and very fond of tuna. Last seen by the bakery on Tuesday.")
                Tags(words: ["Gray", "Green collar"])
                MainButton(text: "I saw Olive") {}
            }
        }
        .padding(24)
        .frame(width: 360)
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
            .overlay { corners.strokeBorder(textColor, lineWidth: 3) }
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
    nonisolated func path(in rect: CGRect) -> Path {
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

private struct MainButton: View {
    let text: String
    var height: CGFloat = 52
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 16, weight: .bold, lineHeight: 22)
                .foregroundStyle(onPrimary)
                .lineLimit(1)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, minHeight: height)
                .background(primary, in: buttonCorners)
                .overlay { buttonCorners.strokeBorder(textColor, lineWidth: 3) }
        }
        .buttonStyle(SmallerWhilePressed())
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
    BiscuitAlertView()
}
