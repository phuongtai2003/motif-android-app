package dev.taiphuong.motif.core.render.code

import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.pageColors
import dev.taiphuong.motif.domain.design.blocks.gapOnPanel
import kotlin.math.roundToInt

internal const val ON_PANEL = "OnPanel"
private const val PRESSED_SCALE = 0.93f
private val OutlineWithoutBorder = 1.5.dp

internal class CodeValues(
    private val language: CodeLanguage,
    ofPage: Map<String, String>,
    ofPanel: Map<String, String>,
    literals: Map<String, String>,
) {
    private val ofPage = ofPage.mapKeys { language.name(it.key) }
    private val ofPanel = ofPanel.mapKeys { language.name(it.key) }
    private val literals = literals.mapKeys { language.name(it.key) }
    private val values = this.ofPage + this.ofPanel.mapKeys { it.key + ON_PANEL }
    private val textColor = language.name("TextColor")
    private val namesForEqualValues = listOf("TextColor", "Primary", "Corners").map(language::name)
    private val namesThatStay =
        listOf("Background", "PanelColor", "FillColor", "AccentCircle", "PrimaryCircle").map(language::name)

    val names: Set<String> = values.keys

    fun putInto(piece: String, isOnPanel: Boolean): String {
        val hasBorder = language.name("BorderWidth") in literals
        val drawn = if (hasBorder) piece else language.borderOfDesign.replace(piece, "")
        return drawn.replaceWords { word -> literals[word] ?: nameOf(word, isOnPanel) }
    }

    fun definitionsFor(code: String): List<String> {
        val namesInCode = namesIn(code)
        val namesInValues = values.filterKeys { it in namesInCode }.values.flatMap(::namesIn)
        return values.filterKeys { it in namesInCode + namesInValues }
            .map { (name, value) -> language.definition(name, value) }
    }

    private fun nameOf(word: String, isOnPanel: Boolean): String {
        val value = ofPanel[word].takeIf { isOnPanel } ?: ofPage[word] ?: return word
        val nameOfEqualValue = namesForEqualValues.find { ofPage[it] == value }
        return when {
            word in namesThatStay -> if (ofPage[word] == value) word else word + ON_PANEL
            nameOfEqualValue != null -> nameOfEqualValue
            isOnPanel && ofPanel[textColor] == value -> textColor + ON_PANEL
            ofPage[word] == value -> word
            else -> word + ON_PANEL
        }
    }
}

internal fun codeValuesOf(tokens: DesignTokens, language: CodeLanguage): CodeValues {
    val colors = tokens.pageColors()
    val textOnPanel = if (colors.onPanel.text == colors.onPage.text) "TextColor" else "TextColor$ON_PANEL"
    return CodeValues(
        language = language,
        ofPage = mapOf(
            "Background" to language.color(tokens.bg),
            "PanelColor" to language.color(tokens.surface.copy(alpha = tokens.surfaceAlpha)),
        ) + language.colorsOf(colors.onPage, textName = "TextColor") + mapOf(
            "AccentCircle" to language.color(colors.accentCircle),
            "PrimaryCircle" to language.color(colors.primaryCircle),
        ) + language.cornersOf(tokens.radius) + mapOf("PressMotion" to language.pressMotion(tokens.press)),
        ofPanel = language.colorsOf(colors.onPanel, textName = textOnPanel),
        literals = literalsOf(tokens, language),
    )
}

private fun CodeLanguage.colorsOf(colors: BlockColors, textName: String): Map<String, String> = mapOf(
    "TextColor" to color(colors.text),
    "QuietText" to color(colors.quiet),
    "LineColor" to fadedColor(name(textName), colors.line.alpha),
    "TrackColor" to fadedColor(name(textName), colors.track.alpha),
    "Primary" to color(colors.primary),
    "OnPrimary" to color(colors.onPrimary),
    "PrimaryText" to color(colors.strong),
    "Accent" to color(colors.accent),
    "OnAccent" to color(colors.onAccent),
    "FillColor" to color(colors.fill),
    "FillText" to color(colors.textOnFill),
    "QuietOnFill" to color(colors.quietOnFill),
    "EmptyStar" to color(colors.track.compositeOver(colors.behind)),
    "ThumbEdge" to color(colors.behind),
)

private fun CodeLanguage.cornersOf(radius: Dp): Map<String, String> = mapOf(
    "Corners" to corners(radius),
    "MarkerCorners" to corners(minOf(radius, 20.dp)),
    "CardCorners" to corners(minOf(radius, 20.dp)),
    "StickerCorners" to corners(minOf(radius, 22.dp)),
    "TagCorners" to corners(minOf(radius, 16.dp)),
    "HeaderCorners" to corners(minOf(radius * 0.5f, 12.dp)),
    "BoxCorners" to corners(minOf(radius * 0.4f, 8.dp)),
    "BarCorners" to minOf(radius / 2, 12.dp).let { corners(it, it, 0.dp, 0.dp) },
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

private fun CodeLanguage.messageCornersOf(round: Dp, sharp: Dp): Map<String, String> = if (round == sharp) {
    mapOf("MyMessageCorners" to corners(round), "MessageCorners" to corners(round))
} else {
    mapOf(
        "MyMessageCorners" to corners(round, round, sharp, round),
        "MessageCorners" to corners(round, round, round, sharp),
    )
}

internal fun literalsOf(tokens: DesignTokens, language: CodeLanguage): Map<String, String> = listOfNotNull(
    ("BorderWidth" to language.length(tokens.borderWidth)).takeIf { tokens.borderWidth > 0.dp },
    "OutlineWidth" to language.length(if (tokens.borderWidth > 0.dp) tokens.borderWidth else OutlineWithoutBorder),
    "PanelPadding" to language.length(tokens.space),
    "PanelGap" to language.length(gapOnPanel(tokens.space.value.roundToInt()).roundToInt().dp),
    "BlurRadius" to language.blurRadius(tokens.blur),
    "PressedScale" to language.factor(PRESSED_SCALE),
).toMap()
