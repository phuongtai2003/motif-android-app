package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val SHARED_MODULE = "shared/"
private const val NAVIGATION_SUITE = "androidx.compose.material3.adaptive.navigationsuite"
private const val COLLECTION_NAV_KEY =
    "feature/library/api/src/commonMain/kotlin/dev/taiphuong/motif/feature/library/api/CollectionNavKey.kt"
private const val SHEET_SCENES = "shared/src/commonMain/kotlin/dev/taiphuong/motif/shared/SheetScenes.kt"
private val modalBottomSheet = nameOutsideStrings("ModalBottomSheet")
private val navKeyDeclaration = Regex("""\b(class|object)\s+\w+\s*(\([^{]*?\))?\s*:[^{=]*\bNavKey\b""")
private const val IOS_NAV_KEYS = "shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/NavKeys.ios.kt"
private val sharedScreenSource = Regex("""feature/\w+/impl/src/commonMain/.+""")
private val navKeyImport = Regex("""(?m)^import dev\.taiphuong\.motif\.feature\.\w+\.api\.(\w+NavKey)$""")
private val renamedNavKeyImport = Regex("""(?m)^\s*import\s+[\w.]+NavKey\s+as\b""")
private val savedNavKey = Regex("""\bsubclass\((\w+)::class\)""")
private val textProperty = Regex("""\bva[lr]\s+\w+\s*:[^=,)\n]*\bString\b""")

class NavigationRulesTest {
    private val sources = productionCodeFiles.associate { pathInProject(it) to it.readText() }

    @Test
    fun `the rule reads the file of the shared module that names the navigation suite`() {
        assertTrue(sources.any { (path, text) -> path.startsWith(SHARED_MODULE) && NAVIGATION_SUITE in text })
    }

    @Test
    fun `only the shared module names the navigation suite`() {
        assertEquals(
            emptyList(),
            filesOutsideSharedThatNameTheNavigationSuite(sources),
            "The bar and the rail are drawn once, around every screen, by MotifNavigation in :shared.",
        )
    }

    @Test
    fun `a file that breaks the rule is found, and a file that keeps it is not`() {
        val feature = "feature/feed/impl/src/commonMain/kotlin/Planted.kt"
        val app = "app/src/main/kotlin/Planted.kt"
        val shared = "shared/src/commonMain/kotlin/Planted.kt"
        val import = "import $NAVIGATION_SUITE.NavigationSuiteScaffold"

        assertEquals(
            listOf(feature, app),
            filesOutsideSharedThatNameTheNavigationSuite(listOf(feature, app, shared).associateWith { import }),
        )
    }

    @Test
    fun `the rule for the nav keys reads the key of a collection`() {
        assertTrue(navKeyDeclaration.containsMatchIn(sources.getValue(COLLECTION_NAV_KEY)))
    }

    @Test
    fun `no nav key holds a text`() {
        assertEquals(
            emptyList(),
            navKeysThatHoldAText(sources),
            "A nav key is in the saved state and in the name of its screen. " +
                "It holds an id, and the screen reads the text itself.",
        )
    }

    @Test
    fun `a nav key with a text is found, and a key with an id or a class that is no key is not`() {
        val textKey = "feature/feed/api/src/commonMain/kotlin/PlantedTextKey.kt"
        val textInSecondLine = "feature/feed/api/src/commonMain/kotlin/PlantedLongKey.kt"
        val textInBody = "feature/feed/api/src/commonMain/kotlin/PlantedObjectKey.kt"
        val idKey = "feature/feed/api/src/commonMain/kotlin/PlantedIdKey.kt"
        val noKey = "domain/design/src/commonMain/kotlin/Planted.kt"
        val files = mapOf(
            textKey to "data class PlantedTextKey(val name: String?) : NavKey",
            textInSecondLine to "data class PlantedLongKey(\n    val id: Long,\n    val name: String,\n) : NavKey",
            textInBody to "data object PlantedObjectKey : NavKey {\n    val name: String = \"\"\n}",
            idKey to "data class PlantedIdKey(val id: Long) : NavKey",
            noKey to "data class Planted(val name: String)",
        )

        assertEquals(listOf(textKey, textInSecondLine, textInBody), navKeysThatHoldAText(files))
    }

    @Test
    fun `the iOS app can save every nav key that a shared screen names`() {
        assertEquals(
            emptySet(),
            navKeysThatIosCannotSave(sources),
            "iOS has no reflection, so the app stops when it saves a back stack with a key that is not in " +
                "NavKeys.ios.kt of :shared. Add subclass(XxxNavKey::class) there, and the key to NavKeysTest.",
        )
    }

    @Test
    fun `a nav key of a shared screen that the iOS app only imports is found, and a listed one is not`() {
        val files = mapOf(
            "feature/feed/impl/src/commonMain/kotlin/FeedEntry.kt" to
                "import dev.taiphuong.motif.feature.detail.api.DetailNavKey\n" +
                "import dev.taiphuong.motif.feature.settings.api.SettingsNavKey\n",
            "feature/benchmark/impl/src/main/kotlin/BenchmarkEntry.kt" to
                "import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey\n",
            IOS_NAV_KEYS to
                "import dev.taiphuong.motif.feature.settings.api.SettingsNavKey\nsubclass(DetailNavKey::class)",
        )

        assertEquals(setOf("SettingsNavKey"), navKeysThatIosCannotSave(files))
    }

    @Test
    fun `no nav key is imported under another name`() {
        assertEquals(
            emptyList(),
            filesThatName(renamedNavKeyImport, sources),
            "The rule for NavKeys.ios.kt finds a nav key by its import. Under another name it is missed, and the " +
                "iOS app stops when it saves the back stack. Import the key without as.",
        )
    }

    @Test
    fun `a nav key with another name is found, and a plain import and another class with another name are not`() {
        val screen = "feature/feed/impl/src/commonMain/kotlin/PlantedEntry.kt"
        val files = mapOf(
            screen to "import dev.taiphuong.motif.feature.settings.api.SettingsNavKey as Settings",
            "feature/feed/impl/src/commonMain/kotlin/FeedEntry.kt" to
                "import dev.taiphuong.motif.feature.settings.api.SettingsNavKey\nval key = settings as SettingsNavKey",
            "core/ui/src/commonMain/kotlin/Cells.kt" to "import androidx.compose.ui.unit.Dp as Size",
        )

        assertEquals(listOf(screen), filesThatName(renamedNavKeyImport, files))
    }

    @Test
    fun `the rule for the sheets reads the file that names ModalBottomSheet`() {
        assertTrue(modalBottomSheet.containsMatchIn(sources.getValue(SHEET_SCENES)))
    }

    @Test
    fun `only SheetScenes names ModalBottomSheet`() {
        assertEquals(
            emptyList(),
            otherFilesThatNameModalBottomSheet(sources),
            "A sheet is a destination with its own nav key, and SheetScenes.kt in :shared draws the sheet around it. " +
                "A screen draws only its content.",
        )
    }

    @Test
    fun `a file that names ModalBottomSheet is found, and SheetScenes and a string are not`() {
        val import = "feature/feed/impl/src/commonMain/kotlin/PlantedImport.kt"
        val call = "app/src/main/kotlin/PlantedCall.kt"
        val string = "feature/feed/impl/src/commonMain/kotlin/PlantedString.kt"
        val files = mapOf(
            import to "import androidx.compose.material3.ModalBottomSheet",
            call to "    Titled(\"Sheet\") { ModalBottomSheet(onDismissRequest = onDismiss) {} }",
            string to "val name = \"ModalBottomSheet\"",
            SHEET_SCENES to "import androidx.compose.material3.ModalBottomSheet",
        )

        assertEquals(listOf(import, call), otherFilesThatNameModalBottomSheet(files))
    }

    private fun otherFilesThatNameModalBottomSheet(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> path != SHEET_SCENES && modalBottomSheet.containsMatchIn(text) }
        .keys.toList()

    private fun navKeysThatIosCannotSave(files: Map<String, String>): Set<String> {
        val named = files.filterKeys(sharedScreenSource::matches).values
            .flatMap { text -> navKeyImport.findAll(text).map { it.groupValues[1] } }
        val saved = savedNavKey.findAll(files.getValue(IOS_NAV_KEYS)).map { it.groupValues[1] }
        return named.toSet() - saved.toSet()
    }

    private fun navKeysThatHoldAText(files: Map<String, String>): List<String> = files
        .filter { (_, text) -> navKeyDeclaration.containsMatchIn(text) && textProperty.containsMatchIn(text) }
        .keys.toList()

    private fun filesOutsideSharedThatNameTheNavigationSuite(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> !path.startsWith(SHARED_MODULE) && NAVIGATION_SUITE in text }
        .keys.toList()
}
