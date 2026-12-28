package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"
private const val COPY_BUTTON =
    "feature/detail/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/detail/impl/component/prompt/CopyButton.kt"

class DetailRulesTest {
    private val projectRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "gradlew").exists() }
    private val clipboard = Regex("""\bLocalClipboard\b""")
    private val clipboardRead = Regex(
        """\b(getClipEntry|nativeClipboard|(Local)?ClipboardManager|(get|has)?[pP]rimaryClip\w*|UIPasteboard)\b""",
    )

    @Test
    fun `Detail imports nothing from generation`() {
        Konsist.scopeFromProject().files.withPackage("$ROOT.feature.detail.impl..").assertFalse(
            additionalMessage =
                "Editing a design never calls the model. The design and the prompt come from the recipe.",
        ) { file -> file.imports.any { it.name.startsWith("$ROOT.domain.generation.") } }
    }

    @Test
    fun `DetailViewModel has no SavedStateHandle`() {
        val viewModel = Konsist.scopeFromProject().classes().first { it.name == "DetailViewModel" }
        val parameterTypes = viewModel.constructors.flatMap { it.parameters }.map { it.type.text }
        val propertyTypes = viewModel.properties().mapNotNull { it.type?.text }

        assertFalse(
            (parameterTypes + propertyTypes).any { "SavedStateHandle" in it },
            "The values and the locks of a design stay in the ViewModel and never go into the saved state.",
        )
    }

    @Test
    fun `Detail does not depend on the generation module`() {
        val buildFile = projectRoot.resolve("feature/detail/impl/build.gradle.kts").readText()

        assertFalse(
            Regex("""domain[.:]generation""").containsMatchIn(buildFile),
            "Editing a design never calls the model, so :feature:detail:impl must not depend on :domain:generation.",
        )
    }

    @Test
    fun `only the copy button names the clipboard`() {
        assertEquals(
            listOf(COPY_BUTTON),
            filesThatName(clipboard, readAll(productionCodeFiles)),
            "The app writes a prompt to the clipboard after a tap on Copy, and uses it for nothing else. Use " +
                "CopyButton.",
        )
    }

    @Test
    fun `no file reads the clipboard`() {
        assertEquals(
            emptyList(),
            filesThatName(clipboardRead, readAll(productionCodeFiles) + readAll(swiftFiles)),
            "The clipboard can hold a password or a text of another app. The app only writes to it, with " +
                "setClipEntry in CopyButton.kt.",
        )
    }

    @Test
    fun `a second file with the clipboard and each way to read it are found, and a write is not`() {
        val library = "feature/library/impl/src/commonMain/kotlin/Planted.kt"
        val button = "val clipboard = LocalClipboard.current\nclipboard.setClipEntry(clip)"
        val reads = listOf(
            "LocalClipboard.current.getClipEntry()",
            "clipboard.nativeClipboard.getText()",
            "import androidx.compose.ui.platform.LocalClipboardManager",
            "context.getSystemService(ClipboardManager::class.java)",
            "manager.primaryClip",
            "manager.getPrimaryClip()",
            "UIPasteboard.general.string",
        )

        assertEquals(
            listOf(COPY_BUTTON, library),
            filesThatName(clipboard, mapOf(COPY_BUTTON to button, library to button)),
        )
        assertEquals(reads, (reads + button).filter { clipboardRead.containsMatchIn(it) })
    }
}
