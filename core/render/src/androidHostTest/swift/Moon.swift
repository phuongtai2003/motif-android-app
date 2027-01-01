import SwiftUI

private let pageColor = Color(hex: 0x0A1C24)
private let textColor = Color(hex: 0xE8F6F6)
private let quietText = Color(hex: 0x9EAEB1)
private let lineColor = textColor.opacity(0.18)
private let trackColor = textColor.opacity(0.14)
private let primary = Color(hex: 0x5CC9BE)
private let onPrimary = Color(hex: 0x111111)
private let corners = RoundedRectangle(cornerRadius: 12, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)

struct MoonSleepView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    Title(text: "Last night")
                    VStack(alignment: .leading, spacing: 18) {
                        Ring(percent: 82, caption: "7 h 12 min asleep", size: 194)
                        Bars(numbers: [6.1, 7.4, 5.2, 8, 7.9, 6.6, 7.2], height: 210)
                        VStack(spacing: 5) {
                            Item(emoji: "🌙", title: "Fell asleep", detail: "faster than on Monday", value: "23:18")
                            Line()
                            Item(emoji: "☀️", title: "Woke up", detail: "before the alarm", value: "06:30")
                        }
                    }
                    .padding(.vertical, 18)
                    Spacer(minLength: 0)
                    MainButton(text: "Set the alarm") {}
                }
                .padding(24)
                .frame(maxWidth: 360, minHeight: page.size.height)
                .frame(maxWidth: .infinity)
            }
        }
        .background(pageColor)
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

private struct Ring: View {
    let percent: Int
    var caption = ""
    let size: CGFloat

    var body: some View {
        let label = "\(percent)%"
        ZStack {
            RingLine(percent: percent, lineWidth: 26, lineCap: .butt)
            VStack(spacing: 0) {
                Text(label)
                    .style(size: size * 0.22, weight: .bold, lineHeight: size * 0.26)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
                if !caption.isEmpty {
                    Text(caption)
                        .style(size: 13, lineHeight: 16)
                        .foregroundStyle(quietText)
                        .multilineTextAlignment(.center)
                        .lineLimit(2)
                        .minimumScaleFactor(0.7)
                }
            }
            .frame(maxWidth: (size - 2 * 26) * 0.75)
            .dynamicTypeSize(...DynamicTypeSize.large)
        }
        .frame(width: size, height: size)
        .frame(maxWidth: .infinity)
    }
}

private struct RingLine: View {
    let percent: Int
    let lineWidth: CGFloat
    let lineCap: CGLineCap

    var body: some View {
        let ring = Circle().inset(by: lineWidth / 2)
        ring
            .stroke(trackColor, lineWidth: lineWidth)
            .overlay {
                ring
                    .trim(to: CGFloat(percent) / 100)
                    .stroke(primary, style: StrokeStyle(lineWidth: lineWidth, lineCap: lineCap))
                    .rotationEffect(.degrees(-90))
            }
    }
}

private struct Bars: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        let heights = heightsOf(numbers)
        HStack(spacing: 4) {
            ForEach(heights.indices, id: \.self) { index in
                Capsule(style: .circular)
                    .fill(primary)
                    .frame(height: height * heights[index])
                    .frame(width: 12, height: height, alignment: .bottom)
                    .background(trackColor, in: Capsule(style: .circular))
                    .frame(maxWidth: 64)
            }
        }
        .frame(maxWidth: .infinity)
    }
}

private func heightsOf(_ numbers: [CGFloat]) -> [CGFloat] {
    let ground = min(numbers.min() ?? 0, 0)
    let span = (numbers.max() ?? 0) - ground
    return numbers.map { number in span > 0 ? max((number - ground) / span, 0.05) : 0.05 }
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
                        .foregroundStyle(quietText)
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
                .background(primary, in: corners)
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
    MoonSleepView()
}
