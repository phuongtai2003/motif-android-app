package dev.taiphuong.motif.core.render.code.swiftui.templates

import dev.taiphuong.motif.core.render.code.TemplatePieces

internal fun swiftUiTemplate(content: String, functions: List<String>) =
    TemplatePieces(content, functions, wordInBlurLines = "BlurredSpot", blurFunction = blurredSpot)

private val blurredSpot = """
private struct BlurredSpot: View {
    var body: some View {
        pageColor
            .padding(-40)
            .overlay { Spot() }
            .blur(radius: blurRadius)
            .mask { corners }
            .background(pageColor, in: corners)
    }
}
"""
