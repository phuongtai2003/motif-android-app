import SwiftUI

private let pageColor = Color(hex: 0xFFF4EC)
private let panelColor = Color(hex: 0xFFFFFF)
private let textColor = Color(hex: 0x2B1712)
private let primary = Color(hex: 0xC8452B)
private let onPrimary = Color(hex: 0xFFFFFF)
private let accent = Color(hex: 0xF2A541)
private let corners = RoundedRectangle(cornerRadius: 28, style: .circular)
private let pressMotion = Animation.timingCurve(0.4, 0, 0.2, 1, duration: 0.18)

struct CallToActionButtonPairView: View {
    var body: some View {
        VStack(spacing: 16) {
            MainButton(text: "Get started") {}
            SecondButton(text: "Maybe later") {}
        }
        .frame(maxWidth: 320)
        .padding(.horizontal, 32)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(pageColor)
    }
}

private struct MainButton: View {
    let text: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 10) {
                Circle().fill(accent).frame(width: 10, height: 10)
                Text(text)
                    .style(size: 17, weight: .bold, lineHeight: 24)
                    .tracking(0.5)
                    .foregroundStyle(onPrimary)
                    .multilineTextAlignment(.center)
            }
            .padding(16)
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(primary, in: corners)
            .overlay { corners.strokeBorder(textColor, lineWidth: 2) }
        }
        .buttonStyle(SmallerWhilePressed())
    }
}

private struct SecondButton: View {
    let text: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 17, weight: .medium, lineHeight: 24)
                .tracking(0.5)
                .foregroundStyle(textColor)
                .multilineTextAlignment(.center)
                .padding(16)
                .frame(maxWidth: .infinity, minHeight: 48)
                .background(panelColor, in: corners)
                .overlay { corners.strokeBorder(textColor, lineWidth: 2) }
        }
        .buttonStyle(SmallerWhilePressed())
    }
}

private struct SmallerWhilePressed: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .contentShape(Rectangle())
            .scaleEffect(configuration.isPressed ? 0.94 : 1)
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
    CallToActionButtonPairView()
}
