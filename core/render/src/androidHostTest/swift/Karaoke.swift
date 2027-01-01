import SwiftUI

private let pageColor = Color(hex: 0x14061F)
private let textColor = Color(hex: 0xFDF2FF)
private let quietText = Color(hex: 0xAFA2B5)
private let primary = Color(hex: 0xFF3D9A)
private let onPrimary = Color(hex: 0x111111)
private let corners = RoundedRectangle(cornerRadius: 3, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)

struct KaraokeNightView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    Caption(text: "Karaoke, song 7 of 12")
                    Spacer(minLength: 0)
                    VStack(alignment: .leading, spacing: 38) {
                        CenteredLines(
                            first: "We left the light on in the hall",
                            large: "and danced until the milk was cold",
                            last: "the neighbors knew the words by then"
                        )
                        Player(percent: 46, now: "1:32", length: "3:20")
                        Tags(words: ["Duet", "Slow", "Key of G"])
                    }
                    .padding(.vertical, 22)
                    Spacer(minLength: 0)
                    MainButton(text: "Pass the microphone") {}
                }
                .padding(24)
                .frame(maxWidth: 360, minHeight: page.size.height)
                .frame(maxWidth: .infinity)
            }
        }
        .background(pageColor)
    }
}

private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 11.5, weight: .bold, lineHeight: 18)
            .tracking(1.1)
            .textCase(.uppercase)
            .foregroundStyle(quietText)
            .lineLimit(2)
            .frame(maxWidth: .infinity, alignment: .leading)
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
                .foregroundStyle(primary)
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

private struct Player: View {
    let percent: Int
    let now: String
    let length: String

    var body: some View {
        HStack(spacing: 14) {
            PlayButton()
            VStack(spacing: 0) {
                SoundWave(percent: percent)
                HStack {
                    Text(now).style(size: 13, lineHeight: 18)
                    Spacer()
                    Text(length).style(size: 13, lineHeight: 18)
                }
                .foregroundStyle(quietText)
                .lineLimit(1)
            }
        }
        .frame(minHeight: 64)
    }
}

private struct SoundWave: View {
    let percent: Int
    private let heights = [6, 11, 18, 9, 14, 20, 12, 7, 16, 10, 19, 13, 8, 15, 6, 17, 11, 14, 8, 12, 18, 7, 10, 6]

    var body: some View {
        HStack(spacing: 3) {
            ForEach(heights.indices, id: \.self) { index in
                Capsule(style: .circular)
                    .fill(index * 100 < percent * heights.count ? primary : textColor.opacity(0.25))
                    .frame(height: 34 * CGFloat(heights[index]) / 20)
            }
        }
        .frame(height: 34)
    }
}

private struct PlayButton: View {
    @State private var isPlaying = false

    var body: some View {
        Button { isPlaying.toggle() } label: {
            Canvas { context, size in
                var mark = Path()
                if isPlaying {
                    mark.addRect(CGRect(x: size.width * 0.12, y: 0, width: size.width * 0.26, height: size.height))
                    mark.addRect(CGRect(x: size.width * 0.62, y: 0, width: size.width * 0.26, height: size.height))
                } else {
                    mark.move(to: CGPoint(x: size.width * 0.18, y: 0))
                    mark.addLine(to: CGPoint(x: size.width, y: size.height / 2))
                    mark.addLine(to: CGPoint(x: size.width * 0.18, y: size.height))
                    mark.closeSubpath()
                }
                context.fill(mark, with: .color(onPrimary))
            }
            .frame(width: 22, height: 22)
            .frame(width: 60, height: 60)
            .background(primary, in: Circle())
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(isPlaying ? "Pause" : "Play")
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
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .overlay { corners.strokeBorder(textColor, lineWidth: 1.5) }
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
                .background(primary, in: corners)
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
            .font(.system(size: size, weight: weight, design: .serif))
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
    KaraokeNightView()
}
