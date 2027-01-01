package dev.taiphuong.motif.core.render.code.swiftui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import dev.taiphuong.motif.core.render.code.CodeLanguage
import dev.taiphuong.motif.core.render.code.inHundredths
import dev.taiphuong.motif.core.render.code.inTenths
import kotlin.math.roundToInt

private const val BLUR_IN_SWIFT_UI = 0.58f
private const val RGB = 0xFFFFFF

internal object SwiftUiLanguage : CodeLanguage {
    override val borderOfDesign = Regex("""\n *\.overlay \{ .*lineWidth: borderWidth\).*""")
    override val declaredName = Regex("""struct (\w+)""")

    override fun name(value: String): String =
        if (value == "Background") "pageColor" else value.replaceFirstChar(Char::lowercaseChar)

    override fun text(text: String): String = swiftText(text)

    override fun definition(name: String, value: String): String = "private let $name = $value"

    override fun length(length: Dp): String = length.value.inTenths()

    override fun factor(factor: Float): String = factor.inHundredths()

    override fun blurRadius(blur: Dp): String = (blur.value * BLUR_IN_SWIFT_UI).roundToInt().toString()

    override fun color(color: Color): String {
        val hex = (color.toArgb() and RGB).toString(16).uppercase().padStart(6, '0')
        val opacity = if (color.alpha < 1f) ", opacity: ${factor(color.alpha)}" else ""
        return "Color(hex: 0x$hex$opacity)"
    }

    override fun fadedColor(name: String, alpha: Float): String = "$name.opacity(${factor(alpha)})"

    override fun corners(radius: Dp): String =
        "RoundedRectangle(cornerRadius: ${length(radius)}, style: .circular)"

    override fun corners(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): String {
        val radii = listOf(
            "topLeadingRadius: ${length(topStart)}",
            "bottomLeadingRadius: ${length(bottomStart)}",
            "bottomTrailingRadius: ${length(bottomEnd)}",
            "topTrailingRadius: ${length(topEnd)}",
        )
        return "UnevenRoundedRectangle(\n    ${radii.joinToString()}, style: .circular\n)"
    }

    override fun pressMotion(motion: FiniteAnimationSpec<Float>): String {
        if (motion !is TweenSpec) return "Animation.spring(response: 0.28, dampingFraction: 0.45)"
        val seconds = factor(motion.durationMillis / 1000f)
        return if (motion.easing == LinearEasing) {
            "Animation.linear(duration: $seconds)"
        } else {
            "Animation.timingCurve(0.4, 0, 0.2, 1, duration: $seconds)"
        }
    }
}
