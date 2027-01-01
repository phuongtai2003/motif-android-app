import SwiftUI

private let pageColor = Color(hex: 0xEAF2F8)
private let panelColor = Color(hex: 0xFFFFFF)
private let textColor = Color(hex: 0x10222F)
private let quietText = Color(hex: 0x4A5A66)
private let primary = Color(hex: 0x1F6FB2)
private let onPrimary = Color(hex: 0xF5F5F5)
private let accent = Color(hex: 0x3BB7B0)
private let onAccent = Color(hex: 0x111111)
private let emptyStar = Color(hex: 0xCBD5DC)
private let corners = RoundedRectangle(cornerRadius: 32, style: .circular)
private let tagCorners = RoundedRectangle(cornerRadius: 16, style: .circular)
private let buttonCorners = RoundedRectangle(cornerRadius: 29, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)
private let quietTextOnPanel = Color(hex: 0x4F5D68)

struct HighWaterView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    Caption(text: "Harbor of Elie, today")
                    Spacer(minLength: 0)
                    VStack(alignment: .leading, spacing: 33) {
                        HStack(spacing: 14) {
                            Picture(emoji: "🌊", size: 72)
                                .frame(width: 76)
                            Title(text: "High water at four")
                        }
                        Panel {
                            HStack(spacing: 12) {
                                BigValue(value: "2.4 m", caption: "High tide", size: 40)
                                BigValue(value: "0.6 m", caption: "Low tide", size: 40)
                            }
                            Curve(numbers: [3, 7, 9, 8, 5, 2, 1, 3, 6, 9], height: 190)
                        }
                        Stars(picked: "4")
                        Tags(words: ["Calm", "Good for swimming"])
                    }
                    .padding(.vertical, 17)
                    Spacer(minLength: 0)
                    MainButton(text: "Warn me before the tide") {}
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

private struct Curve: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        Canvas { context, size in
            let points = pointsOf(numbers, in: size)
            let line = smoothPath(through: points)
            var area = line
            area.addLine(to: CGPoint(x: points[points.count - 1].x, y: size.height))
            area.addLine(to: CGPoint(x: points[0].x, y: size.height))
            area.closeSubpath()
            let colors = Gradient(colors: [accent.opacity(0.75), accent.opacity(0.12)])
            let bottom = CGPoint(x: 0, y: size.height)
            context.fill(area, with: .linearGradient(colors, startPoint: .zero, endPoint: bottom))
            let style = StrokeStyle(lineWidth: 5, lineCap: .round, lineJoin: .round)
            context.stroke(line, with: .color(primary), style: style)
        }
        .frame(height: height)
    }
}

private func smoothPath(through points: [CGPoint]) -> Path {
    var path = Path()
    path.move(to: points[0])
    for (from, to) in zip(points, points.dropFirst()) {
        let middle = (from.x + to.x) / 2
        path.addCurve(to: to, control1: CGPoint(x: middle, y: from.y), control2: CGPoint(x: middle, y: to.y))
    }
    return path
}

private func pointsOf(_ numbers: [CGFloat], in size: CGSize) -> [CGPoint] {
    let lowest = numbers.min() ?? 0
    let span = (numbers.max() ?? 0) - lowest
    let room: CGFloat = 8
    let step = (size.width - 2 * room) / CGFloat(numbers.count - 1)
    return numbers.indices.map { index in
        let part = span > 0 ? (numbers[index] - lowest) / span * 0.92 : 0
        return CGPoint(x: room + step * CGFloat(index), y: room + (size.height - 2 * room) * (1 - part))
    }
}

private struct Stars: View {
    @State var picked: String

    var body: some View {
        HStack(spacing: 8) {
            Text(picked)
                .style(size: 40, weight: .bold, lineHeight: 48)
                .tracking(-0.4)
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.trailing, 6)
            ForEach(1...5, id: \.self) { star in
                let isFull = Double(star) - 0.5 <= Double(picked) ?? 0
                Button { picked = String(star) } label: {
                    Star()
                        .fill(isFull ? primary : emptyStar)
                        .stroke(isFull ? primary : emptyStar, style: StrokeStyle(lineWidth: 4, lineJoin: .round))
                        .frame(width: 26, height: 26)
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityLabel(String(star))
                .accessibilityAddTraits(picked == String(star) ? .isSelected : [])
            }
        }
        .frame(maxWidth: .infinity, minHeight: 52, alignment: .leading)
    }
}

private struct Star: Shape {
    nonisolated func path(in rect: CGRect) -> Path {
        var path = Path()
        for index in 0..<10 {
            let angle = CGFloat(index) * .pi / 5
            let radius = index.isMultiple(of: 2) ? rect.width / 2 : rect.width * 0.24
            let point = CGPoint(x: rect.midX + radius * sin(angle), y: rect.height * 0.525 - radius * cos(angle))
            if index == 0 { path.move(to: point) } else { path.addLine(to: point) }
        }
        path.closeSubpath()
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
        }
        .buttonStyle(SmallerWhilePressed())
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
    HighWaterView()
}
