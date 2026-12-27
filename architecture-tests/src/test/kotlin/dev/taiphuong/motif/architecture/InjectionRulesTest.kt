package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import org.junit.Test

class InjectionRulesTest {
    private val koin = nameOutsideStrings("org.koin")
    private val fileThatMayNameKoin = Regex("""\w*(Modules?|Entry)\.kt|MotifApplication\.kt|MainActivity\.kt""")

    @Test
    fun `only module files, entry files, the application and the activity name Koin`() {
        assertEquals(
            emptyList(),
            otherFilesThatNameKoin(productionCodeFiles.associate { pathInProject(it) to it.readText() }),
            "Give a class its parts through its constructor and write its definition in the XxxModule.kt of its " +
                "module, so the class does not know the injection library.",
        )
    }

    @Test
    fun `a ViewModel that names Koin is found, and the files that may name it are not`() {
        val viewModel = "feature/feed/impl/src/main/kotlin/FeedViewModel.kt"
        val allowed = listOf(
            "data/design/src/main/kotlin/DesignDataModule.kt",
            "app/src/main/kotlin/MotifModules.kt",
            "feature/feed/impl/src/main/kotlin/FeedEntry.kt",
            "app/src/main/kotlin/MotifApplication.kt",
            "app/src/main/kotlin/MainActivity.kt",
        )
        val files = (allowed + viewModel).associateWith { "import org.koin.core.component.KoinComponent" }

        assertEquals(listOf(viewModel), otherFilesThatNameKoin(files))
    }

    private fun otherFilesThatNameKoin(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> koin.containsMatchIn(text) && !fileThatMayNameKoin.matches(File(path).name) }
        .keys.toList()
}
