package dev.taiphuong.motif.architecture

import java.io.File
import kotlin.test.assertEquals
import org.junit.Test

private val MODULE_LISTS = setOf("MotifModules.kt", "SharedModules.kt")

class DefinitionRulesTest {
    private val moduleFile = Regex("""\w*Modules?(\.(android|ios))?\.kt""")
    private val viewModelClass = Regex("""\bclass (\w*ViewModel)\b""")
    private val moduleDeclaration = Regex("""\bval (\w+)(?:: [\w.]+)? =\s+module\b""")
    private val includedModules = Regex("""\bincludes\(([^)]*)\)""")
    private val buildAtTheStartOfKoin = Regex("""\b(?:createdAtStart|createEagerInstances)\b""")
    private val importLine = Regex("""(?m)^import .*$""")
    private val word = Regex("""\w+""")
    private val sources = productionCodeFiles.associate { pathInProject(it) to it.readText() }

    @Test
    fun `every ViewModel has a definition in a Koin module file of its own module`() {
        assertEquals(
            emptyList(),
            viewModelsWithoutDefinition(sources),
            "Koin can't build this ViewModel, so its screen crashes when it opens. Add viewModelOf(::XxxViewModel) " +
                "to the XxxModule.kt of its module.",
        )
    }

    @Test
    fun `a ViewModel that only another module or an import names is found, and one with a definition is not`() {
        val files = mapOf(
            "feature/feed/impl/src/commonMain/kotlin/FeedViewModel.kt" to "internal class FeedViewModel : ViewModel()",
            "feature/feed/impl/src/commonMain/kotlin/FeedFeatureModule.kt" to "viewModelOf(::FeedViewModel)",
            "feature/library/impl/src/commonMain/kotlin/LibraryViewModels.kt" to
                "internal class CollectionViewModel : ViewModel()\ninternal class SavedViewModel : ViewModel()",
            "feature/library/impl/src/commonMain/kotlin/LibraryFeatureModule.kt" to
                "import motif.SavedViewModel\nviewModelOf(::AddToCollectionViewModel)",
            "app/src/main/kotlin/MotifModules.kt" to
                "viewModelOf(::CollectionViewModel)\nviewModel { LostViewModel() }",
            "shared/src/commonMain/kotlin/MainViewModel.kt" to "class MainViewModel : ViewModel()",
            "shared/src/commonMain/kotlin/LostViewModel.kt" to "class LostViewModel : ViewModel()",
            "shared/src/commonMain/kotlin/SharedModules.kt" to "viewModel { MainViewModel(get(), inject()) }",
        )

        assertEquals(
            listOf("CollectionViewModel", "SavedViewModel", "LostViewModel"),
            viewModelsWithoutDefinition(files),
        )
    }

    @Test
    fun `every Koin module is in a list of the apps or included by another module`() {
        assertEquals(
            emptyList(),
            unusedModules(sources),
            "Koin does not know the definitions of this module. Add it to sharedModules in SharedModules.kt when " +
                "both apps need it, to motifModules in MotifModules.kt when only the Android app does, or to the " +
                "includes(...) of the module that needs it.",
        )
    }

    @Test
    fun `a Koin module that is only declared or imported is found, and a listed or included one is not`() {
        val files = mapOf(
            "app/src/main/kotlin/MotifModules.kt" to
                "import motif.feedFeatureModule\n" +
                "internal val motifModules: List<Module> = sharedModules + listOf(settingsFeatureModule)",
            "shared/src/commonMain/kotlin/SharedModules.kt" to
                "import motif.feedFeatureModule\nprivate val startModule: Module = module {}\n" +
                "private val forgottenModule: Module = module {}\n" +
                "val sharedModules: List<Module> = listOf(startModule, designDataModule, generationDataModule)",
            "feature/settings/impl/src/commonMain/kotlin/SettingsFeatureModule.kt" to
                "val settingsFeatureModule = module {}",
            "data/design/src/main/kotlin/DesignDataModule.kt" to
                "val designDataModule: Module = module { includes(databaseModule) }",
            "core/database/src/main/kotlin/DatabaseModule.kt" to "val databaseModule: Module = module {}",
            "data/generation/src/androidMain/kotlin/GenerationDataModule.android.kt" to
                "val generationDataModule: Module = module { includes(engineModule) }",
            "data/generation/src/androidMain/kotlin/EngineModule.android.kt" to
                "val engineModule: Module = module {}",
            "feature/feed/impl/src/commonMain/kotlin/FeedFeatureModule.kt" to "val feedFeatureModule = module {}",
        )

        assertEquals(listOf("forgottenModule", "feedFeatureModule"), unusedModules(files))
    }

    @Test
    fun `no definition is built when Koin starts`() {
        assertEquals(
            emptyList(),
            filesThatBuildAtTheStart(sources),
            "This part is built at every opening of the app, also when no screen needs it. Take createdAtStart or " +
                "createEagerInstances away, so that Koin builds the part at its first use.",
        )
    }

    @Test
    fun `a definition that is built when Koin starts is found, and one that is built at its first use is not`() {
        val files = mapOf(
            "app/src/main/kotlin/MotifApplication.kt" to "koin.createEagerInstances()",
            "shared/src/iosMain/kotlin/MotifApplication.ios.kt" to "startKoin { createEagerInstances() }",
            "core/database/src/main/kotlin/DatabaseModule.kt" to "single(createdAtStart = true) { Database() }",
            "data/design/src/main/kotlin/DesignDataModule.kt" to "singleOf(::Store) { createdAtStart() }",
            "data/settings/src/main/kotlin/SettingsDataModule.kt" to "single { SettingsStore() }",
        )

        assertEquals(
            listOf(
                "app/src/main/kotlin/MotifApplication.kt",
                "shared/src/iosMain/kotlin/MotifApplication.ios.kt",
                "core/database/src/main/kotlin/DatabaseModule.kt",
                "data/design/src/main/kotlin/DesignDataModule.kt",
            ),
            filesThatBuildAtTheStart(files),
        )
    }

    private fun viewModelsWithoutDefinition(files: Map<String, String>): List<String> = files.flatMap { (path, text) ->
        val moduleFilesBeside = moduleFilesIn(files).filterKeys { gradleModule(it) == gradleModule(path) }
        firstGroups(viewModelClass, text) - moduleFilesBeside.values.flatMap(::wordsAfterImports).toSet()
    }

    private fun unusedModules(files: Map<String, String>): List<String> {
        val listed = files.filterKeys { File(it).name in MODULE_LISTS }.values
            .flatMap { wordsAfterImports(it.replace(moduleDeclaration, "")) }
        val included = moduleFilesIn(files).values
            .flatMap { firstGroups(includedModules, it) }
            .flatMap(::wordsAfterImports)
        val declared = files.values.flatMap { firstGroups(moduleDeclaration, it) }
        return declared - (listed + included).toSet()
    }

    private fun filesThatBuildAtTheStart(files: Map<String, String>): List<String> =
        files.filterValues(buildAtTheStartOfKoin::containsMatchIn).keys.toList()

    private fun moduleFilesIn(files: Map<String, String>): Map<String, String> =
        files.filterKeys { moduleFile.matches(File(it).name) }

    private fun gradleModule(path: String): String = path.substringBefore("/src/")

    private fun wordsAfterImports(text: String): List<String> =
        word.findAll(text.replace(importLine, "")).map { it.value }.toList()

    private fun firstGroups(pattern: Regex, text: String): List<String> =
        pattern.findAll(text).map { it.groupValues[1] }.toList()
}
