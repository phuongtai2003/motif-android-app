package dev.taiphuong.motif.core.render.code.swiftui.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.swiftui.smallerWhilePressed
import dev.taiphuong.motif.core.render.code.swiftui.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun switchCode(block: Block, function: String): BlockCode = BlockCode(
    "Setting(name: ${block.text(0)}, isOn: ${block.value(1) == "on"})",
    function,
    smallerWhilePressed,
)

internal val roundSwitch = setting(track = "Capsule(style: .circular)", thumb = "Circle()")

internal val squareSwitch = setting(track = "boxCorners", thumb = "boxCorners")

private fun setting(track: String, thumb: String): String = """
private struct Setting: View {
    let name: String
    @State var isOn: Bool

    var body: some View {
        Button { isOn.toggle() } label: {
            HStack(spacing: 12) {
                Text(name)
                    .style(size: 16, weight: .medium, lineHeight: 24)
                    .foregroundStyle(textColor)
                    .multilineTextAlignment(.leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: .leading)
                SwitchTrack(isOn: isOn)
            }
            .frame(minHeight: 40)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityValue(isOn ? "On" : "Off")
        .accessibilityAddTraits(.isToggle)
    }
}

private struct SwitchTrack: View {
    let isOn: Bool

    var body: some View {
        $thumb
            .fill(isOn ? onPrimary : textColor)
            .frame(width: 24, height: 24)
            .padding(4)
            .frame(width: 56, height: 32, alignment: isOn ? .trailing : .leading)
            .background(isOn ? primary : trackColor, in: $track)
            .overlay { if isOn { $track.strokeBorder(textColor, lineWidth: borderWidth) } }
            .overlay { if !isOn { $track.strokeBorder(textColor, lineWidth: outlineWidth) } }
            .animation(.default, value: isOn)
    }
}
"""
