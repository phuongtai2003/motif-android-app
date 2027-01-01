import SwiftUI

private let pageColor = Color(hex: 0xFFF4EC)
private let textColor = Color(hex: 0x2B1712)
private let primary = Color(hex: 0xC8452B)
private let onPrimary = Color(hex: 0xFFFFFF)
private let fillColor = Color(hex: 0xFFFFFF)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)

struct HiveBarView: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            NavigationRow(items: [("🐝", "Hives"), ("🍯", "Honey"), ("🌼", "Blooms"), ("🧺", "Shop")])
        }
        .padding(24)
        .frame(width: 280)
        .background(pageColor)
    }
}

private struct NavigationRow: View {
    let items: [(icon: String, name: String)]
    var height: CGFloat = 68
    @State var pickedIndex = 0

    var body: some View {
        HStack(spacing: 0) {
            ForEach(items.indices, id: \.self) { index in
                let item = items[index]
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    HStack(spacing: 6) {
                        Text(item.icon)
                            .style(size: 21, lineHeight: 25)
                        if isPicked {
                            Text(item.name)
                                .style(size: 13, weight: .bold, lineHeight: 18)
                        }
                    }
                    .foregroundStyle(isPicked ? onPrimary : textColor)
                    .lineLimit(1)
                    .padding(.horizontal, isPicked ? 16 : 0)
                    .frame(maxWidth: isPicked ? nil : .infinity, minHeight: 50)
                    .background(isPicked ? primary : Color.clear, in: Capsule(style: .circular))
                }
                .buttonStyle(SmallerWhilePressed())
                .layoutPriority(isPicked ? 1 : 0)
                .accessibilityLabel(item.name.isEmpty ? item.icon : item.name)
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
        .padding(.horizontal, 8)
        .frame(minHeight: height)
        .background(fillColor, in: Capsule(style: .circular))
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
    HiveBarView()
}
