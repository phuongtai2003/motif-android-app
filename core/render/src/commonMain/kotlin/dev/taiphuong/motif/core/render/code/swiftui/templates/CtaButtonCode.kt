package dev.taiphuong.motif.core.render.code.swiftui.templates

import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed

private val mainButton = """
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
            .padding(panelPadding)
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(primary, in: corners)
            .overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }
        }
        .buttonStyle(SmallerWhilePressed())
    }
}
"""

private val secondButton = """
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
                .padding(panelPadding)
                .frame(maxWidth: .infinity, minHeight: 48)
                .background(panelColor, in: corners)
                .overlay { corners.strokeBorder(textColor, lineWidth: borderWidth) }
        }
        .buttonStyle(SmallerWhilePressed())
    }
}
"""

internal val ctaButton = swiftUiTemplate(
    content = """
VStack(spacing: 16) {
    MainButton(text: labelSlot) {}
    SecondButton(text: secondarySlot) {}
}
.frame(maxWidth: 320)
.padding(.horizontal, 32)
.frame(maxWidth: .infinity, maxHeight: .infinity)
.background(pageColor)
""",
    functions = listOf(mainButton, secondButton, smallerWhilePressed),
)
