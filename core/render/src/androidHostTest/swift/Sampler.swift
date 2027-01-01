import SwiftUI

private let pageColor = Color(hex: 0xEEF1F6)
private let panelColor = Color(hex: 0xFFFFFF, opacity: 0.7)
private let textColor = Color(hex: 0x1B1F2A)
private let primary = Color(hex: 0x3D5AFE)
private let onPrimary = Color(hex: 0xF5F5F5)
private let accent = Color(hex: 0xFF7A59)
private let corners = RoundedRectangle(cornerRadius: 20, style: .circular)
private let innerCorners = RoundedRectangle(cornerRadius: 14, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)

struct SampleCardView: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            corners
                .fill(LinearGradient(colors: [primary, accent], startPoint: .leading, endPoint: .trailing))
                .frame(width: 72, height: 8)
            VStack(alignment: .leading, spacing: 6) {
                Text(verbatim: "Weekend Plans")
                    .style(size: 22, weight: .bold, lineHeight: 28)
                    .tracking(0.5)
                Text(verbatim: "Three friends, two bikes and a ferry that leaves at nine.")
                    .style(size: 14, lineHeight: 20)
                    .tracking(0.5)
            }
            .foregroundStyle(textColor)
            HStack(spacing: 8) {
                ForEach(0..<3, id: \.self) { _ in
                    Circle().fill(accent).frame(width: 10, height: 10)
                }
            }
            CheckButton(text: "Count me in")
        }
        .padding(20)
        .frame(maxWidth: 320, alignment: .leading)
        .background(panelColor, in: corners)
        .overlay { corners.strokeBorder(textColor, lineWidth: 1) }
        .background { BlurredSpot() }
        .padding(.horizontal, 32)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background { Spot() }
        .clipped()
        .background(pageColor)
    }
}

private struct CheckButton: View {
    let text: String
    @State var isChecked = false

    var body: some View {
        Button { isChecked.toggle() } label: {
            HStack(spacing: 8) {
                if isChecked {
                    Image(systemName: "checkmark")
                        .font(.system(size: 14, weight: .bold))
                        .accessibilityHidden(true)
                }
                Text(text)
                    .style(size: 16, weight: .semibold, lineHeight: 22)
                    .tracking(0.5)
                    .multilineTextAlignment(.center)
            }
            .foregroundStyle(onPrimary)
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(primary, in: innerCorners)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityValue(isChecked ? "On" : "Off")
        .accessibilityAddTraits(.isToggle)
    }
}

private struct Spot: View {
    var body: some View {
        Circle()
            .fill(accent.opacity(0.7))
            .frame(width: 220, height: 220)
            .offset(x: -90, y: -110)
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

private struct BlurredSpot: View {
    var body: some View {
        pageColor
            .padding(-40)
            .overlay { Spot() }
            .blur(radius: 9)
            .mask { corners }
            .background(pageColor, in: corners)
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
    SampleCardView()
}
