package dev.taiphuong.motif.core.render.code.swiftui.templates

import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed

private val playButton = """
private struct PlayButton: View {
    @State private var isPlaying = false

    var body: some View {
        Button { isPlaying.toggle() } label: {
            Image(systemName: isPlaying ? "pause.fill" : "play.fill")
                .font(.system(size: 16))
                .foregroundStyle(onPrimary)
                .frame(width: 56, height: 56)
                .background(primary, in: Circle())
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(isPlaying ? "Pause" : "Play")
    }
}
"""

private val spot = """
private struct Spot: View {
    var body: some View {
        Circle()
            .fill(accent.opacity(0.55))
            .frame(width: 260, height: 260)
            .offset(x: 90, y: -120)
    }
}
"""

internal val musicCard = swiftUiTemplate(
    content = """
VStack(alignment: .leading, spacing: panelPadding) {
    innerCorners
        .fill(LinearGradient(colors: [primary, accent], startPoint: .topLeading, endPoint: .bottomTrailing))
        .aspectRatio(1, contentMode: .fit)
    HStack(spacing: 0) {
        VStack(alignment: .leading, spacing: 0) {
            Text(verbatim: titleSlot)
                .style(size: 20, weight: .bold, lineHeight: 24)
                .tracking(0.5)
            Text(verbatim: subtitleSlot)
                .style(size: 14, lineHeight: 24)
                .tracking(0.5)
        }
        .foregroundStyle(textColor)
        .frame(maxWidth: .infinity, alignment: .leading)
        PlayButton()
    }
}
.padding(panelPadding)
.frame(maxWidth: 320)
.background(panelColor, in: corners)
.background { BlurredSpot() }
.padding(.horizontal, 32)
.frame(maxWidth: .infinity, maxHeight: .infinity)
.background { Spot() }
.clipped()
.background(pageColor)
""",
    functions = listOf(playButton, spot, smallerWhilePressed),
)
