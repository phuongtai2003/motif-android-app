package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withoutPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"
private const val DESIGN_SYSTEM = "$ROOT.core.designsystem"

class GlassRulesTest {
    private val files = Konsist.scopeFromProject().files
    private val blurFunction = Regex("""\b(GlassBackdrop|glassSource|glassBlur)\b""")

    @Test
    fun `only the design system imports Haze`() {
        files.withoutPackage(DESIGN_SYSTEM, "exported..").assertFalse(
            additionalMessage = "Blur goes through GlassBackdrop, glassSource and glassBlur in :core:designsystem, " +
                "so the blur library can be replaced in one file. Only the exported code names it too.",
        ) { file -> file.imports.any { it.name.startsWith("dev.chrisbanes.haze") } }
    }

    @Test
    fun `only the renderer uses the blur functions`() {
        files.withoutPackage(DESIGN_SYSTEM, "$ROOT.core.render..", "$ROOT.architecture").assertFalse(
            additionalMessage = "Glass is a style of a design and not of the app. Use an opaque Material surface, " +
                "such as Card, and leave GlassBackdrop, glassSource and glassBlur to :core:render.",
        ) { file -> blurFunction.containsMatchIn(file.text) }
    }
}
