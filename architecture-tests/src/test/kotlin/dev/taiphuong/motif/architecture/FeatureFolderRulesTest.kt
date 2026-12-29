package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val FEED = "feature/feed/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/feed/impl"
private const val LIBRARY = "feature/library/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/library/impl"

class FeatureFolderRulesTest {
    private val featureSource = Regex("""feature/[^/]+/impl/src/.+""")
    private val entry = Regex(""".+/\w*Entry(\.(android|ios))?\.kt""")
    private val entryInItsFolder = Regex(""".+/feature/\w+/impl/navigation/[^/]+""")
    private val koinModule = Regex(""".+/\w*FeatureModule(\.(android|ios))?\.kt""")
    private val koinModuleInItsFolder = Regex(""".+/feature/\w+/impl/di/[^/]+""")
    private val sourceOfAScreen = Regex("""(feature/[^/]+/impl|shared)/src/.+""")
    private val contract = Regex(""".+/\w+Contract\.kt""")
    private val contractOrViewModel = Regex(""".+/\w+(Contract|ViewModel)\.kt""")
    private val partOfAContract =
        Regex("""(?m)^[\w @().]*\b(class|interface|object)\s+\w*(UiState|Intent|Effect|Message)\b""")
    private val nameOfComponentPackage = Regex("""\bfeature\.\w+\.impl\.(\w+\.)*component\b""")
    private val features = readAll(productionCodeFiles).filterKeys { featureSource.matches(it) }

    @Test
    fun `the rules find an entry, a Koin module, a contract and a ViewModel to read`() {
        listOf(entry, koinModule, contract, contractOrViewModel).forEach { kind ->
            assertTrue(features.keys.any { kind.matches(it) }, "No file of a feature has a name like $kind")
        }
    }

    @Test
    fun `an entry is in the folder navigation of its feature`() {
        assertEquals(
            emptyList(),
            filesOutside(entryInItsFolder, entry, features),
            "Move the XxxEntry.kt to navigation/, directly below the impl folder of its feature.",
        )
    }

    @Test
    fun `the Koin module of a feature is in its folder di`() {
        assertEquals(
            emptyList(),
            filesOutside(koinModuleInItsFolder, koinModule, features),
            "Move the XxxFeatureModule.kt to di/, directly below the impl folder of its feature.",
        )
    }

    @Test
    fun `the state, the intents, the effects and the messages of a screen are declared in its contract`() {
        assertEquals(
            emptyList(),
            otherFilesThatDeclareAContract(readAll(productionCodeFiles)),
            "Declare an XxxUiState, XxxIntent, XxxEffect or XxxMessage in the XxxContract.kt beside its screen.",
        )
    }

    @Test
    fun `a contract and a ViewModel use nothing from a component folder`() {
        assertEquals(
            emptyList(),
            contractsAndViewModelsThatNameAComponent(features),
            "The state of a screen does not depend on how it is drawn. Put a helper that a contract or a ViewModel " +
                "needs beside them, not in component/.",
        )
    }

    @Test
    fun `an entry outside navigation is found, and one inside is not`() {
        val offenders = listOf(
            "$FEED/FeedEntry.kt",
            "$LIBRARY/saved/LibraryEntry.kt",
            "$LIBRARY/saved/navigation/LibraryEntry.kt",
        )
        val files = (offenders + "$FEED/navigation/FeedEntry.kt" + "$FEED/FeedScreen.kt").associateWith { "" }

        assertEquals(offenders, filesOutside(entryInItsFolder, entry, files))
    }

    @Test
    fun `a Koin module outside di is found, and one inside is not`() {
        val offenders = listOf(
            "$FEED/FeedFeatureModule.kt",
            "$FEED/navigation/FeedFeatureModule.kt",
            "$LIBRARY/saved/di/LibraryFeatureModule.kt",
        )
        val files = (offenders + "$FEED/di/FeedFeatureModule.kt" + "$FEED/FeedScreen.kt").associateWith { "" }

        assertEquals(offenders, filesOutside(koinModuleInItsFolder, koinModule, files))
    }

    @Test
    fun `a part of a contract in another file is found, and a function and a use are not`() {
        val offenders = mapOf(
            "$FEED/FeedUiState.kt" to "internal data class FeedUiState(val isLoading: Boolean = true)",
            "$FEED/FeedScreen.kt" to "@Immutable internal sealed interface FeedIntent {",
            "$FEED/FeedViewModel.kt" to "internal class FeedViewModel {\n    enum class FeedMessage { FAILED }\n}",
            "$FEED/FeedIntent.kt" to "internal sealed interface FeedIntent {",
            "$FEED/FeedEffects.kt" to "internal data class ShowDetailEffect(val id: Long)",
            "shared/src/commonMain/kotlin/dev/taiphuong/motif/shared/start/MainUiState.kt" to
                "data class MainUiState(val hasTryAgainFailed: Boolean = false)",
        )
        val others = mapOf(
            "$FEED/FeedContract.kt" to "internal data class FeedUiState(val message: FeedMessage? = null)",
            "$FEED/component/SaveFailureMessage.kt" to "internal fun SaveFailureMessage(state: FeedUiState) {",
            "core/designsystem/src/commonMain/kotlin/PressEffect.kt" to "class PressEffect",
        )

        assertEquals(offenders.keys.toList(), otherFilesThatDeclareAContract(offenders + others))
    }

    @Test
    fun `a contract and a ViewModel that name a component are found, and a screen is not`() {
        val offenders = mapOf(
            "$FEED/FeedContract.kt" to "import dev.taiphuong.motif.feature.feed.impl.component.TypeBar",
            "$LIBRARY/saved/LibraryViewModel.kt" to "import dev.taiphuong.motif.feature.library.impl.component.*",
        )
        val others = mapOf(
            "$FEED/FeedScreen.kt" to "import dev.taiphuong.motif.feature.feed.impl.component.TypeBar",
            "$FEED/FeedViewModel.kt" to "import org.koin.core.component.KoinComponent",
        )

        assertEquals(offenders.keys.toList(), contractsAndViewModelsThatNameAComponent(offenders + others))
    }

    private fun filesOutside(folder: Regex, kind: Regex, files: Map<String, String>): List<String> =
        files.keys.filter { kind.matches(it) && !folder.matches(it) }

    private fun otherFilesThatDeclareAContract(files: Map<String, String>): List<String> =
        filesThatName(
            partOfAContract,
            files.filterKeys { sourceOfAScreen.matches(it) && !contract.matches(it) },
        )

    private fun contractsAndViewModelsThatNameAComponent(files: Map<String, String>): List<String> =
        filesThatName(nameOfComponentPackage, files.filterKeys { contractOrViewModel.matches(it) })
}
