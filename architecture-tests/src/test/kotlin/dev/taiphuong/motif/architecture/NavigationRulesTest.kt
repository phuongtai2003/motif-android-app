package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

private const val SHARED_MODULE = "shared/"
private const val NAVIGATION_SUITE = "androidx.compose.material3.adaptive.navigationsuite"
private const val COLLECTION_NAV_KEY =
    "feature/library/api/src/commonMain/kotlin/dev/taiphuong/motif/feature/library/api/CollectionNavKey.kt"
private const val SHEET_SCENES = "shared/src/commonMain/kotlin/dev/taiphuong/motif/shared/navigation/SheetScenes.kt"
private val modalBottomSheet = nameOutsideStrings("ModalBottomSheet")
private const val BEFORE_NEXT_DECLARATION = """(?!\bfun\b|(?<!:)\b(?:class|object|interface)\b|\n[@a-z])"""
private val navKeyDeclaration = Regex(
    """\b(?:class|object|interface)\s+(\w+)\s*(?:\((?:$BEFORE_NEXT_DECLARATION[^{])*?\))?""" +
        """\s*:(?:$BEFORE_NEXT_DECLARATION[^{=])*(?<!<)\bNavKey\b""",
)
private val featureApiSource = Regex("""feature/\w+/api/src/commonMain/.+""")
private const val IOS_NAV_KEYS = "shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/navigation/NavKeys.ios.kt"
private val sharedScreenSource = Regex("""(feature/\w+/impl|shared)/src/commonMain/.+""")
private val navKeyWithPackage = Regex("""\bdev\.taiphuong\.motif\.feature\.\w+\.api\.(?:\w+\.)*(\w+NavKey)\b""")
private val wildcardImportOfAnApi =
    Regex("""(?m)^\s*import\s+dev\.taiphuong\.motif\.feature\.\w+\.api\.(\w+\.)*\*""")
private val renamedNavKeyImport = Regex("""(?m)^\s*import\s+[\w.]+NavKey\s+as\b""")
private val savedNavKey = Regex("""(?m)^\s*subclass\((\w+)::class\)""")
private const val ANDROID_START_VIEW = "app/src/main/kotlin/dev/taiphuong/motif/MotifActivity.kt"
private const val IOS_START_VIEW = "shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/MainViewController.ios.kt"
private val valueOfDeveloperTools = Regex("""\bshow(?:DeveloperTools|ModelBenchmark)\s*=\s*([^,)\n]+)""")
private val debuggableCheck =
    Regex("""(?m)get\(\) = applicationInfo\.flags and ApplicationInfo\.FLAG_DEBUGGABLE != 0$""")
private val valuesOfDebugBuilds = listOf("Platform.isDebugBinary", "showDeveloperTools", "showsDeveloperTools")
private const val FEED_ENTRY =
    "feature/feed/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/feed/impl/navigation/FeedEntry.kt"
private val filesOfTheTestScreen = listOf(
    "feature/benchmark/api/src/commonMain/kotlin/dev/taiphuong/motif/feature/benchmark/api/BenchmarkNavKey.kt",
    "feature/benchmark/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/benchmark/impl/navigation/BenchmarkEntry.kt",
    FEED_ENTRY,
    IOS_NAV_KEYS,
)
private val benchmarkNavKey = Regex("""\bBenchmarkNavKey\b""")
private val buttonOfTheTestScreen = Regex(
    """\bonModelBenchmarkClick = if \(showModelBenchmark\) \{\s*""" +
        """\{ navigator\.navigate\(BenchmarkNavKey\) }\s*} else \{\s*null\s*}""",
)
private val textProperty = Regex("""\bva[lr]\s+\w+\s*:[^=,)\n]*\bString\b""")

class NavigationRulesTest {
    private val sources = readAll(productionCodeFiles)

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
    fun `every nav key is named as one and is in the api of a feature`() {
        assertEquals(
            emptyList(),
            navKeysInTheWrongPlace(sources),
            "The rules for the nav keys find a key by a name that ends in NavKey, in the package of a feature api. " +
                "Another key is missed, and the iOS app stops when it saves the back stack.",
        )
    }

    @Test
    fun `a nav key with another name or in another place is found, and another class is not`() {
        val api = "feature/feed/api/src/commonMain/kotlin"
        val screen = "feature/feed/impl/src/commonMain/kotlin/PlantedEntry.kt"
        val files = mapOf(
            "$api/PlantedPlace.kt" to "data class PlantedPlace(val id: Long = 0) : NavKey",
            "$api/PlantedFamily.kt" to "sealed interface PlantedFamily : NavKey",
            screen to "internal data object PlantedNavKey : NavKey",
            "$api/FeedNavKey.kt" to "data object FeedNavKey : NavKey",
            "shared/src/commonMain/kotlin/Scenes.kt" to "internal class SheetScenes : SceneStrategy<NavKey> {",
            "$api/Contract.kt" to
                "sealed interface PlantedEffect {\n    data class Show(val id: Long) : PlantedEffect\n" +
                "    data class Open(val key: NavKey) : PlantedEffect\n}",
            "shared/src/commonMain/kotlin/TappedNotification.kt" to
                "data class TappedNotification(val id: Long)\n\nfun startKey(id: Long?): NavKey = FeedNavKey",
            "shared/src/commonMain/kotlin/StartPlace.kt" to
                "data object StartPlace : Place\n\ninternal fun isStartPlace(key: NavKey): Boolean = true",
        )

        assertEquals(
            listOf("PlantedPlace", "PlantedFamily", "PlantedNavKey"),
            navKeysInTheWrongPlace(files),
        )
    }

    @Test
    fun `only a debug build shows the test screen`() {
        assertEquals(
            valuesOfDebugBuilds,
            valuesOfDeveloperTools(sources),
            "The test screen loads any model and shows raw errors, so a release build must not show it. Pass on " +
                "showsDeveloperTools of MotifActivity and Platform.isDebugBinary, and no other value.",
        )
        assertTrue(
            debuggableCheck.containsMatchIn(sources.getValue(ANDROID_START_VIEW)),
            "showsDeveloperTools of MotifActivity asks only whether the build is debuggable.",
        )
    }

    @Test
    fun `only Feed opens the test screen, and only when its start file allows it`() {
        assertEquals(
            filesOfTheTestScreen,
            filesThatName(benchmarkNavKey, sources).sorted(),
            "Only the button in Feed opens the test screen, so no other file names its nav key.",
        )
        assertTrue(
            buttonOfTheTestScreen.containsMatchIn(sources.getValue(FEED_ENTRY)),
            "The button of the test screen depends on showModelBenchmark alone, or a release build can show it.",
        )
    }

    @Test
    fun `a button in Feed that always opens the test screen is found`() {
        val planted = sources.getValue(FEED_ENTRY).replace("if (showModelBenchmark)", "if (showModelBenchmark || true)")

        assertFalse(buttonOfTheTestScreen.containsMatchIn(planted))
    }

    @Test
    fun `a start file that always shows the test screen is found`() {
        val androidStart = sources.getValue(ANDROID_START_VIEW)
        val plantedInAndroid = androidStart.replace("= showsDeveloperTools", "= true")
        val plantedInIos = sources.getValue(IOS_START_VIEW).replace("Platform.isDebugBinary", "true")

        assertEquals(
            listOf("Platform.isDebugBinary", "showDeveloperTools", "true"),
            valuesOfDeveloperTools(sources + (ANDROID_START_VIEW to plantedInAndroid)),
        )
        assertEquals(
            listOf("showDeveloperTools", "showsDeveloperTools", "true"),
            valuesOfDeveloperTools(sources + (IOS_START_VIEW to plantedInIos)),
        )
        assertFalse(debuggableCheck.containsMatchIn(androidStart.replace("!= 0", "!= 0 || true")))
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
    fun `the rule for the iOS app finds nav keys in the features and in the shared module`() {
        val places = listOf("feature/", SHARED_MODULE)

        assertEquals(
            places,
            places.filter { place -> navKeysOfSharedScreens(sources.filterKeys { it.startsWith(place) }).isNotEmpty() },
        )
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
    fun `a nav key that iOS only imports or has in a comment is found, and a listed one is not`() {
        val files = mapOf(
            "feature/feed/impl/src/commonMain/kotlin/FeedEntry.kt" to
                "import dev.taiphuong.motif.feature.detail.api.DetailNavKey\n" +
                "import dev.taiphuong.motif.feature.settings.api.SettingsNavKey\n",
            "feature/library/impl/src/commonMain/kotlin/PlantedFullName.kt" to
                "navigator.goTo(dev.taiphuong.motif.feature.library.api.CollectionNavKey(id))",
            "shared/src/commonMain/kotlin/PlantedStart.kt" to
                "import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey\n",
            "app/src/main/kotlin/PlantedEntry.kt" to
                "import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey\n",
            IOS_NAV_KEYS to
                "import dev.taiphuong.motif.feature.settings.api.SettingsNavKey\n" +
                "// subclass(SettingsNavKey::class)\nsubclass(DetailNavKey::class)",
        )

        assertEquals(
            setOf("SettingsNavKey", "CollectionNavKey", "ChooseModelNavKey"),
            navKeysThatIosCannotSave(files),
        )
    }

    @Test
    fun `no nav key is imported under another name`() {
        assertEquals(
            emptyList(),
            filesThatName(renamedNavKeyImport, sources),
            "The rule for NavKeys.ios.kt finds a nav key by its name. Under another name it is missed, and the " +
                "iOS app stops when it saves the back stack. Import the key without as.",
        )
    }

    @Test
    fun `no file imports a whole feature api`() {
        assertEquals(
            emptyList(),
            filesThatName(wildcardImportOfAnApi, sources),
            "The rule for NavKeys.ios.kt finds a nav key by its import or its full name. A wildcard hides it, and " +
                "the iOS app stops when it saves the back stack. Import the key by its name.",
        )
    }

    @Test
    fun `a wildcard import of a feature api is found, and one of another package is not`() {
        val screen = "feature/feed/impl/src/commonMain/kotlin/PlantedEntry.kt"
        val files = mapOf(
            screen to "package planted\n\nimport dev.taiphuong.motif.feature.settings.api.*",
            "feature/feed/impl/src/commonMain/kotlin/FeedEntry.kt" to
                "import dev.taiphuong.motif.feature.settings.api.SettingsNavKey\nimport androidx.compose.runtime.*",
        )

        assertEquals(listOf(screen), filesThatName(wildcardImportOfAnApi, files))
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

    private fun valuesOfDeveloperTools(files: Map<String, String>): List<String> = files.values
        .flatMap { text -> valueOfDeveloperTools.findAll(text).map { it.groupValues[1].trim() } }
        .sorted()

    private fun navKeysInTheWrongPlace(files: Map<String, String>): List<String> = files.flatMap { (path, text) ->
        navKeyDeclaration.findAll(text).map { it.groupValues[1] }
            .filterNot { name -> featureApiSource.matches(path) && name.endsWith("NavKey") }
    }

    private fun navKeysThatIosCannotSave(files: Map<String, String>): Set<String> {
        val saved = savedNavKey.findAll(files.getValue(IOS_NAV_KEYS)).map { it.groupValues[1] }
        return navKeysOfSharedScreens(files) - saved.toSet()
    }

    private fun navKeysOfSharedScreens(files: Map<String, String>): Set<String> = files
        .filterKeys(sharedScreenSource::matches).values
        .flatMap { text -> navKeyWithPackage.findAll(text).map { it.groupValues[1] } }
        .toSet()

    private fun navKeysThatHoldAText(files: Map<String, String>): List<String> = files
        .filter { (_, text) -> navKeyDeclaration.containsMatchIn(text) && textProperty.containsMatchIn(text) }
        .keys.toList()

    private fun filesOutsideSharedThatNameTheNavigationSuite(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> !path.startsWith(SHARED_MODULE) && NAVIGATION_SUITE in text }
        .keys.toList()
}
