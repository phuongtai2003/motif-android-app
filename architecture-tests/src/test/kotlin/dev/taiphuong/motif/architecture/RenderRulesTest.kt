package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"

class RenderRulesTest {
    private val files = Konsist.scopeFromProject().files

    private val allowedInDesigns = setOf(
        "$ROOT.core.designsystem.glassSource",
        "$ROOT.core.designsystem.glassBlur",
    )

    @Test
    fun `the renderer imports nothing from features or data`() {
        files.withPackage("$ROOT.core.render..").assertFalse(
            additionalMessage =
                "The renderer draws a recipe. It must not know which screen shows it or where it is stored.",
        ) { file -> file.importsFeatureOrData() }
    }

    @Test
    fun `the shared grid imports nothing from features or data`() {
        files.withPackage("$ROOT.core.ui..").assertFalse(
            additionalMessage =
                "The grid shows the cells it is given and hands the taps back. It must not know which screen " +
                    "shows it or where a design is stored.",
        ) { file -> file.importsFeatureOrData() }
    }

    @Test
    fun `templates and blocks never use the app theme`() {
        files.withPackage("$ROOT.core.render.templates..", "$ROOT.core.render.blocks..").assertFalse(
            additionalMessage =
                "A template or a block reads its look from DesignTokens only, so the design is the same in every " +
                    "app theme. From the design system it may use glassSource and glassBlur.",
        ) { file ->
            file.imports.any {
                it.name == "androidx.compose.material3.MaterialTheme" ||
                    (it.name.startsWith("$ROOT.core.designsystem.") && it.name !in allowedInDesigns)
            }
        }
    }

    private fun KoFileDeclaration.importsFeatureOrData(): Boolean =
        imports.any { it.name.startsWith("$ROOT.feature.") || it.name.startsWith("$ROOT.data.") }
}
