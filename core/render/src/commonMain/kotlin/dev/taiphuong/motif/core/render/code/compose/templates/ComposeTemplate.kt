package dev.taiphuong.motif.core.render.code.compose.templates

import dev.taiphuong.motif.core.render.code.TemplatePieces

internal fun composeTemplate(content: String, functions: List<String>) =
    TemplatePieces(content, functions, wordInBlurLines = "haze", blurFunction = blurredModifier)

private val blurredModifier = """
private fun Modifier.blurred(haze: HazeState) = clip(Corners).hazeBlur(
    input = HazeInput.Backdrop(haze),
    style = HazeBlurStyle {
        blurRadius(BlurRadius)
        noiseFactor(0f)
    },
)
"""
