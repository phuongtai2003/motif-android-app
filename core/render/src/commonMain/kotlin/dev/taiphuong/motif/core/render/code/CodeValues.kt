package dev.taiphuong.motif.core.render.code

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.pageColors
import dev.taiphuong.motif.domain.design.blocks.gapOnPanel
import kotlin.math.roundToInt

internal const val ON_PANEL = "OnPanel"
private val OutlineWithoutBorder = 1.5.dp
private val namesForEqualValues = listOf("TextColor", "Primary", "Corners")
private val namesThatStay = setOf("Background", "PanelColor", "FillColor", "AccentCircle", "PrimaryCircle")
private val borderOfDesign = Regex("""\n *\.border\(BorderWidth, \w+, \w+\)""")

internal class CodeValues(
    private val ofPage: Map<String, String>,
    private val ofPanel: Map<String, String>,
    private val literals: Map<String, String>,
) {
    private val values = ofPage + ofPanel.mapKeys { it.key + ON_PANEL }
    private val hasBorder = "BorderWidth" in literals

    val names: Set<String> = values.keys

    fun putInto(piece: String, isOnPanel: Boolean): String {
        val drawn = if (hasBorder) piece else borderOfDesign.replace(piece, "")
        return drawn.replaceWords { word -> literals[word] ?: nameOf(word, isOnPanel) }
    }

    fun definitionsFor(code: String): List<String> {
        val namesInCode = namesIn(code)
        val namesInValues = values.filterKeys { it in namesInCode }.values.flatMap(::namesIn)
        return values.filterKeys { it in namesInCode + namesInValues }
            .map { (name, value) -> "private val $name = $value" }
    }

    private fun nameOf(word: String, isOnPanel: Boolean): String {
        val value = ofPanel[word].takeIf { isOnPanel } ?: ofPage[word] ?: return word
        val nameOfEqualValue = namesForEqualValues.find { ofPage[it] == value }
        return when {
            word in namesThatStay -> if (ofPage[word] == value) word else word + ON_PANEL
            nameOfEqualValue != null -> nameOfEqualValue
            isOnPanel && ofPanel["TextColor"] == value -> "TextColor$ON_PANEL"
            ofPage[word] == value -> word
            else -> word + ON_PANEL
        }
    }
}

internal fun codeValuesOf(tokens: DesignTokens): CodeValues {
    val colors = tokens.pageColors()
    val textOnPanel = if (colors.onPanel.text == colors.onPage.text) "TextColor" else "TextColor$ON_PANEL"
    return CodeValues(
        ofPage = mapOf(
            "Background" to tokens.bg.code(),
            "PanelColor" to tokens.surface.copy(alpha = tokens.surfaceAlpha).code(),
        ) + colorsOf(colors.onPage, textName = "TextColor") + mapOf(
            "AccentCircle" to colors.accentCircle.code(),
            "PrimaryCircle" to colors.primaryCircle.code(),
        ) + cornersOf(tokens.radius) + mapOf("PressMotion" to tokens.pressMotion()),
        ofPanel = colorsOf(colors.onPanel, textName = textOnPanel),
        literals = literalsOf(tokens),
    )
}

private fun colorsOf(colors: BlockColors, textName: String): Map<String, String> = mapOf(
    "TextColor" to colors.text.code(),
    "QuietText" to colors.quiet.code(),
    "LineColor" to "$textName.copy(alpha = ${colors.line.alphaCode()}f)",
    "TrackColor" to "$textName.copy(alpha = ${colors.track.alphaCode()}f)",
    "Primary" to colors.primary.code(),
    "OnPrimary" to colors.onPrimary.code(),
    "PrimaryText" to colors.strong.code(),
    "Accent" to colors.accent.code(),
    "OnAccent" to colors.onAccent.code(),
    "FillColor" to colors.fill.code(),
    "FillText" to colors.textOnFill.code(),
    "QuietOnFill" to colors.quietOnFill.code(),
    "EmptyStar" to colors.track.compositeOver(colors.behind).code(),
    "ThumbEdge" to colors.behind.code(),
)

private fun cornersOf(radius: Dp): Map<String, String> = mapOf(
    "Corners" to corners(radius),
    "MarkerCorners" to corners(minOf(radius, 20.dp)),
    "CardCorners" to corners(minOf(radius, 20.dp)),
    "StickerCorners" to corners(minOf(radius, 22.dp)),
    "TagCorners" to corners(minOf(radius, 16.dp)),
    "HeaderCorners" to corners(minOf(radius * 0.5f, 12.dp)),
    "BoxCorners" to corners(minOf(radius * 0.4f, 8.dp)),
    "BarCorners" to minOf(radius / 2, 12.dp).code().let { "RoundedCornerShape(topStart = $it, topEnd = $it)" },
    "ProgressCorners" to corners(minOf(radius, 7.dp)),
    "PieceCorners" to corners(minOf(radius * 0.3f, 8.dp)),
    "ButtonCorners" to corners(minOf(radius, 29.dp)),
    "FieldCorners" to corners(minOf(radius, 26.dp)),
    "SliderCorners" to corners(minOf(radius, 14.dp)),
    "StepperCorners" to corners(minOf(radius, 24.dp)),
    "KeyCorners" to corners(minOf(radius, 24.dp)),
    "ChoiceCorners" to corners(minOf(radius, 23.dp)),
    "PickedCorners" to corners(minOf(radius, 19.dp)),
    "ChipCorners" to corners(minOf(radius, 20.dp)),
    "DayCorners" to corners(minOf(radius * 0.4f, 9.dp)),
    "NavigationCorners" to corners(minOf(radius, 20.dp)),
) + messageCornersOf(round = minOf(radius, 20.dp), sharp = minOf(radius, 4.dp))

private fun messageCornersOf(round: Dp, sharp: Dp): Map<String, String> = if (round == sharp) {
    mapOf("MyMessageCorners" to corners(round), "MessageCorners" to corners(round))
} else {
    mapOf(
        "MyMessageCorners" to "RoundedCornerShape(${round.code()}, ${round.code()}, ${sharp.code()}, ${round.code()})",
        "MessageCorners" to "RoundedCornerShape(${round.code()}, ${round.code()}, ${round.code()}, ${sharp.code()})",
    )
}

internal fun corners(radius: Dp): String = "RoundedCornerShape(${radius.code()})"

internal fun literalsOf(tokens: DesignTokens): Map<String, String> = listOfNotNull(
    ("BorderWidth" to tokens.borderWidth.code()).takeIf { tokens.borderWidth > 0.dp },
    "OutlineWidth" to (if (tokens.borderWidth > 0.dp) tokens.borderWidth else OutlineWithoutBorder).code(),
    "PanelPadding" to tokens.space.code(),
    "PanelGap" to gapOnPanel(tokens.space.value.roundToInt()).roundToInt().dp.code(),
    "BlurRadius" to tokens.blur.code(),
    "PressedScale" to "0.93f",
).toMap()

internal fun DesignTokens.pressMotion(): String {
    val motion = press
    if (motion !is TweenSpec) return "spring<Float>(dampingRatio = 0.45f, stiffness = 500f)"
    val easing = if (motion.easing == LinearEasing) "LinearEasing" else "FastOutSlowInEasing"
    return "tween<Float>(${motion.durationMillis}, easing = $easing)"
}

internal fun Color.code(): String = "Color(0x${toArgb().toUInt().toString(16).uppercase().padStart(8, '0')})"

private fun Color.alphaCode(): String = ((alpha * 100).roundToInt() / 100f).toString()
