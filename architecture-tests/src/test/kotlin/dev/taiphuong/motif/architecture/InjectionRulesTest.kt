package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import org.junit.Test

class InjectionRulesTest {
    private val koin = nameOutsideStrings("org.koin")
    private val fileThatMayNameKoin =
        Regex("""\w*Modules?(\.(android|ios))?\.kt|\w*Entry\.kt|MotifApplication\.kt|MainActivity\.kt""")

    private val replacedLibraries = Regex("""hilt|dagger|javax\.inject""", RegexOption.IGNORE_CASE)
    private val fileThatCanNameALibrary =
        Regex(""".*\.(kt|java|gradle\.kts|pro|keep)|libs\.versions\.toml|AndroidManifest\.xml""")
    private val fileThatMayNameTheReplacedLibraries =
        "architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/InjectionRulesTest.kt"
    private val filesThatCanNameALibrary = projectRoot.walkTopDown()
        .onEnter { mayHoldProductionCode(pathInProject(it)) }
        .filter { it.isFile && fileThatCanNameALibrary.matches(it.name) }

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
        val viewModels = listOf(
            "feature/feed/impl/src/commonMain/kotlin/FeedViewModel.kt",
            "shared/src/commonMain/kotlin/MainViewModel.kt",
        )
        val allowed = listOf(
            "data/design/src/main/kotlin/DesignDataModule.kt",
            "data/generation/src/androidMain/kotlin/GenerationDataModule.android.kt",
            "data/generation/src/iosMain/kotlin/GenerationDataModule.ios.kt",
            "app/src/main/kotlin/MotifModules.kt",
            "shared/src/commonMain/kotlin/SharedModules.kt",
            "feature/feed/impl/src/commonMain/kotlin/FeedEntry.kt",
            "app/src/main/kotlin/MotifApplication.kt",
            "app/src/main/kotlin/MainActivity.kt",
        )
        val files = (allowed + viewModels).associateWith { "import org.koin.core.component.KoinComponent" }

        assertEquals(viewModels, otherFilesThatNameKoin(files))
    }

    @Test
    fun `no code, build file, keep rule or manifest names Hilt, Dagger or javax inject`() {
        assertEquals(
            listOf(fileThatMayNameTheReplacedLibraries),
            filesThatNameReplacedLibraries(filesThatCanNameALibrary.associate { pathInProject(it) to it.readText() }),
            "Koin builds the app. Give a class a plain constructor and write its definition in the XxxModule.kt of " +
                "its module.",
        )
    }

    @Test
    fun `every kind of file that names Hilt, Dagger or javax inject is found`() {
        val offenders = mapOf(
            "domain/design/src/main/kotlin/ShuffleDesign.kt" to "import javax.inject.Inject",
            "app/src/test/kotlin/MainActivityTest.kt" to "@HiltAndroidTest",
            "build-logic/convention/src/main/kotlin/motif.example.gradle.kts" to
                "id(\"com.google.dagger.hilt.android\")",
            "gradle/libs.versions.toml" to "hilt = \"2.61\"",
            "app/proguard-rules.pro" to "-keep class dagger.** { *; }",
            "app/src/main/AndroidManifest.xml" to "android:name=\".Hilt_MotifApplication\"",
        )
        val others = mapOf(
            "data/design/src/main/kotlin/DesignDataModule.kt" to "import org.koin.dsl.module",
            "docs/motif.md" to "Hilt",
        )

        assertEquals(offenders.keys.toList(), filesThatNameReplacedLibraries(offenders + others))
    }

    private fun filesThatNameReplacedLibraries(files: Map<String, String>): List<String> = files
        .filter { (path, text) ->
            fileThatCanNameALibrary.matches(File(path).name) && replacedLibraries.containsMatchIn(text)
        }
        .keys.toList()

    private fun otherFilesThatNameKoin(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> koin.containsMatchIn(text) && !fileThatMayNameKoin.matches(File(path).name) }
        .keys.toList()
}
