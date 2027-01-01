package dev.taiphuong.motif.core.render.code.compose

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.code.CodeLanguage
import dev.taiphuong.motif.core.render.code.inHundredths
import dev.taiphuong.motif.core.render.code.inTenths

internal object ComposeLanguage : CodeLanguage {
    override val borderOfDesign = Regex("""\n *\.border\(BorderWidth, \w+, \w+\)""")
    override val declaredName = Regex("""fun (?:\w+\.)?(\w+)\(""")

    override fun name(value: String): String = value

    override fun text(text: String): String = kotlinText(text)

    override fun definition(name: String, value: String): String = "private val $name = $value"

    override fun length(length: Dp): String = "${length.value.inTenths()}.dp"

    override fun factor(factor: Float): String = "${factor.inHundredths()}f"

    override fun blurRadius(blur: Dp): String = length(blur)

    override fun color(color: Color): String =
        "Color(0x${color.toArgb().toUInt().toString(16).uppercase().padStart(8, '0')})"

    override fun fadedColor(name: String, alpha: Float): String = "$name.copy(alpha = ${factor(alpha)})"

    override fun corners(radius: Dp): String = "RoundedCornerShape(${length(radius)})"

    override fun corners(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): String =
        if (bottomEnd == 0.dp && bottomStart == 0.dp) {
            "RoundedCornerShape(topStart = ${length(topStart)}, topEnd = ${length(topEnd)})"
        } else {
            val corners = listOf(topStart, topEnd, bottomEnd, bottomStart)
            "RoundedCornerShape(${corners.joinToString(transform = ::length)})"
        }

    override fun pressMotion(motion: FiniteAnimationSpec<Float>): String {
        if (motion !is TweenSpec) return "spring<Float>(dampingRatio = 0.45f, stiffness = 500f)"
        val easing = if (motion.easing == LinearEasing) "LinearEasing" else "FastOutSlowInEasing"
        return "tween<Float>(${motion.durationMillis}, easing = $easing)"
    }
}
