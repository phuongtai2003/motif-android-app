package dev.taiphuong.motif.architecture

import com.lemonappdev.konsist.api.Konsist
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.Test

private const val ROOT = "dev.taiphuong.motif"
private const val GENERATION = "$ROOT.domain.generation"
private const val DETAIL = "feature/detail/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/detail/impl"
private const val COPY_BUTTON =
    "feature/detail/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/detail/impl/component/prompt/CopyButton.kt"

class DetailRulesTest {
    private val clipboard = Regex("""\bLocalClipboard\b""")
    private val clipboardRead = Regex(
        """\b(getClipEntry|nativeClipboard|(Local)?ClipboardManager|(get|has)?[pP]rimaryClip\w*|UIPasteboard)\b""",
    )

    private val fileOfDetail = Regex("""feature/detail/impl/src/.+""")
    private val customize = Regex(""".+/feature/detail/impl/(component/remix/)?[^/]+\.kt""")
    private val generation = Regex("""\bdomain\.generation\b""")
    private val partsForARemix = Regex(
        """\bdomain\.generation\.(remix\.\w+|engine\.FailureReason|repository\.(ModelRepository|canArrange))\b""",
    )

    @Test
    fun `in Detail only Customize uses generation, and only for a remix`() {
        assertEquals(
            emptyList(),
            filesThatUseGenerationForMoreThanARemix(readAll(productionCodeFiles)),
            "Changes by hand, Shuffle, the reel and the prompt never call the model. In Detail only the files of " +
                "Customize and component/remix may name generation, and only remix.*, FailureReason, ModelRepository " +
                "and canArrange.",
        )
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

    @Test
    fun `the model in the reel, the prompt or a panel and the engine in Customize are found, and a remix is not`() {
        val remix = "import $GENERATION.remix.RemixDesign"
        val offenders = mapOf(
            "$DETAIL/reel/ReelViewModel.kt" to remix,
            "$DETAIL/prompt/PromptViewModel.kt" to "import $GENERATION.repository.ModelRepository",
            "$DETAIL/component/prompt/PromptPanel.kt" to remix,
            "$DETAIL/component/ShuffleButton.kt" to remix,
            "$DETAIL/DetailViewModel.kt" to "$remix\nimport $GENERATION.engine.ModelSession",
            "$DETAIL/component/remix/RemixPanel.kt" to "val load = $GENERATION.usecase.CreateDesign::class",
        )
        val others = mapOf(
            "$DETAIL/DetailContract.kt" to "$remix\nimport $GENERATION.engine.FailureReason",
            "$DETAIL/DetailScreen.kt" to
                "import $GENERATION.repository.ModelRepository\nimport $GENERATION.repository.canArrange",
            "$DETAIL/component/remix/VersionRow.kt" to "import $GENERATION.remix.RemixWish",
            "feature/feed/impl/src/commonMain/kotlin/Planted.kt" to "import $GENERATION.engine.ModelSession",
        )

        assertEquals(offenders.keys.toList(), filesThatUseGenerationForMoreThanARemix(offenders + others))
    }

    private fun filesThatUseGenerationForMoreThanARemix(files: Map<String, String>): List<String> = files
        .filterKeys { fileOfDetail.matches(it) }
        .filter { (path, text) ->
            generation.containsMatchIn(if (customize.matches(path)) text.withoutRemix() else text)
        }
        .keys.toList()

    private fun String.withoutRemix(): String = replace(partsForARemix, "")
}
