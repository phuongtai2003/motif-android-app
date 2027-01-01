import SwiftUI

private let pageColor = Color(hex: 0x1B1740)
private let panelColor = Color(hex: 0xFFFFFF, opacity: 0.14)
private let textColor = Color(hex: 0xFFFFFF)
private let primary = Color(hex: 0x6C5CE7)
private let accent = Color(hex: 0xFF8FB1)
private let corners = RoundedRectangle(cornerRadius: 28, style: .circular)
private let innerCorners = RoundedRectangle(cornerRadius: 19.6, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)

struct MusicPlayerCardView: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            innerCorners
                .fill(LinearGradient(colors: [primary, accent], startPoint: .topLeading, endPoint: .bottomTrailing))
                .aspectRatio(1, contentMode: .fit)
            HStack(spacing: 0) {
                VStack(alignment: .leading, spacing: 0) {
                    Text(verbatim: "Midnight Player")
                        .style(size: 20, weight: .bold, lineHeight: 24)
                        .tracking(0.5)
                    Text(verbatim: "Low Tide Radio")
                        .style(size: 14, lineHeight: 24)
                        .tracking(0.5)
                }
                .foregroundStyle(textColor)
                .frame(maxWidth: .infinity, alignment: .leading)
                PlayButton()
            }
        }
        .padding(20)
        .frame(maxWidth: 320)
        .background(panelColor, in: corners)
        .background { BlurredSpot() }
        .padding(.horizontal, 32)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background { Spot() }
        .clipped()
        .background(pageColor)
    }
}

private struct PlayButton: View {
    @State private var isPlaying = false

    var body: some View {
        Button { isPlaying.toggle() } label: {
            Image(systemName: isPlaying ? "pause.fill" : "play.fill")
                .font(.system(size: 16))
                .foregroundStyle(textColor)
                .frame(width: 56, height: 56)
                .background(primary, in: Circle())
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(isPlaying ? "Pause" : "Play")
    }
}

private struct Spot: View {
    var body: some View {
        Circle()
            .fill(accent.opacity(0.55))
            .frame(width: 260, height: 260)
            .offset(x: 90, y: -120)
    }
}

private struct SmallerWhilePressed: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .contentShape(Rectangle())
            .scaleEffect(configuration.isPressed ? 0.88 : 1)
            .animation(pressMotion, value: configuration.isPressed)
    }
}

private struct BlurredSpot: View {
    var body: some View {
        pageColor
            .padding(-40)
            .overlay { Spot() }
            .blur(radius: 14)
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
    MusicPlayerCardView()
}
