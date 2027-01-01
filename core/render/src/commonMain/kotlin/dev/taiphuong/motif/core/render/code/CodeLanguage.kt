package dev.taiphuong.motif.core.render.code

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

internal interface CodeLanguage {
    val borderOfDesign: Regex
    val declaredName: Regex

    fun name(value: String): String

    fun text(text: String): String

    fun definition(name: String, value: String): String

    fun length(length: Dp): String

    fun factor(factor: Float): String

    fun blurRadius(blur: Dp): String

    fun color(color: Color): String

    fun fadedColor(name: String, alpha: Float): String

    fun corners(radius: Dp): String

    fun corners(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): String

    fun pressMotion(motion: FiniteAnimationSpec<Float>): String
}
