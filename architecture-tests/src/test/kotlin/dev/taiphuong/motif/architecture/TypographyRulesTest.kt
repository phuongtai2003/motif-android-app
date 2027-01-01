package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withoutPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"

class TypographyRulesTest {
    private val modulesWithFonts = arrayOf("$ROOT.core.designsystem.theme", "$ROOT.core.render")

    @Test
    fun `only the design system and the renderer name a font family`() {
        Konsist.scopeFromProject().files.withoutPackage(*modulesWithFonts, "exported..").assertFalse(
            additionalMessage = "App screens take their text styles from MaterialTheme.typography, so every screen " +
                "uses the app font. Only a design has its own font, through DesignTokens, and in the exported code.",
        ) { file -> file.imports.any { it.name == "androidx.compose.ui.text.font.FontFamily" } }
    }
}
