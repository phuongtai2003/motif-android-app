package dev.taiphuong.motif.core.render.code.swiftui.templates

import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed

private val checkButton = """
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
"""

private val spot = """
private struct Spot: View {
    var body: some View {
        Circle()
            .fill(accent.opacity(0.7))
            .frame(width: 220, height: 220)
            .offset(x: -90, y: -110)
    }
}
"""

internal val sampler = swiftUiTemplate(
    content = """
VStack(alignment: .leading, spacing: panelPadding) {
    corners
        .fill(LinearGradient(colors: [primary, accent], startPoint: .leading, endPoint: .trailing))
        .frame(width: 72, height: 8)
    VStack(alignment: .leading, spacing: 6) {
        Text(verbatim: titleSlot)
            .style(size: 22, weight: .bold, lineHeight: 28)
            .tracking(0.5)
        Text(verbatim: bodySlot)
            .style(size: 14, lineHeight: 20)
            .tracking(0.5)
    }
    .foregroundStyle(textColor)
    HStack(spacing: 8) {
        ForEach(0..<3, id: \.self) { _ in
            Circle().fill(accent).frame(width: 10, height: 10)
        }
    }
    CheckButton(text: actionSlot)
}
.padding(panelPadding)
.frame(maxWidth: 320, alignment: .leading)
.background(panelColor, in: corners)
.overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }
.background { BlurredSpot() }
.padding(.horizontal, 32)
.frame(maxWidth: .infinity, maxHeight: .infinity)
.background { Spot() }
.clipped()
.background(pageColor)
""",
    functions = listOf(checkButton, spot, smallerWhilePressed),
)
