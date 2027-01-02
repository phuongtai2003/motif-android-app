package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val IOS_START_VIEW = "shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/MainViewController.ios.kt"
private const val IOS_NUMBERS =
    "core/designsystem/src/iosMain/kotlin/dev/taiphuong/motif/core/designsystem/Decimals.ios.kt"
private const val IOS_WIDGET_LANGUAGE =
    "feature/widget/impl/src/iosMain/kotlin/dev/taiphuong/motif/feature/widget/impl/homescreen/PhoneLanguage.ios.kt"
private const val IOS_WEATHER_CONNECTION =
    "data/widget/src/iosMain/kotlin/dev/taiphuong/motif/data/widget/weather/UrlSessionWeatherConnection.ios.kt"

class SharedCodeRulesTest {
    private val modulesThatAreNotShared = listOf("app/build.gradle.kts", "architecture-tests/build.gradle.kts")
    private val moduleBuildFile = Regex("""(?!build-logic/).+/build\.gradle\.kts""")
    private val sharedSource = Regex("""(?!(app|build-logic|core/testing)/).+/src/.+""")
    private val allowedPlace =
        Regex(""".+/src/(commonMain/.+|androidMain/.+\.android\.kt|iosMain/.+\.ios\.kt)""")
    private val sharedPlugin = Regex("""\bid\("motif\.(shared\.(library|compose|feature)|feature\.api)"\)""")
    private val frameworkDeclaration = Regex("""\b(XCF|f)ramework\s*[({]""")
    private val projectBuildFiles = readAll(buildFiles)
    private val platformFileOfTheDomain = Regex("""(core/model|domain/[^/]+)/src/.+\.(android|ios)\.kt""")
    private val typeDeclaration = Regex("""(?m)^[\w @().]*\b(class|interface|object)\s+\w""")
    private val platformSource = Regex("""(app/src/main|.+/src/(androidMain|iosMain))/.+""")
    private val viewModelOrScreen =
        Regex("""\bclass\s+\w*ViewModel\b|\bfun\s+(<[^>]*>\s*)?([\w.]+\.)?\w*Screen\s*[(<]""")
    private val pathInScreenModule = Regex("""(core/(designsystem|navigation|render|ui)|feature/[^/]+/impl)/.+""")
    private val iosSource = Regex(""".+/src/iosMain/.+""")
    private val iosLibrary = Regex("""(?<![\w.])(platform\.\w+|kotlinx\.cinterop|(litertlm|sqlcipher)(?=\.))""")
    private val numberOrUnfilledPlace = Regex("""%(\d+\$)?d|%s""")
    private val nameOfUiKit = Regex("""\bplatform\.UIKit\.(\w+|\*)""")
    private val iosLibrariesOfTheDomain = setOf("platform.Foundation", "kotlinx.cinterop")
    private val iosLibrariesOfTheModelCode =
        iosLibrariesOfTheDomain + setOf(
            "platform.darwin",
            "platform.posix",
            "platform.BackgroundTasks",
            "platform.UserNotifications",
            "litertlm",
        )
    private val iosLibrariesOfTheDatabase =
        iosLibrariesOfTheDomain + setOf("platform.Security", "platform.CoreFoundation", "sqlcipher")

    @Test
    fun `every production file of a shared module is in commonMain or is named for its platform`() {
        val sources = productionCodeFiles.map { pathInProject(it) }.filter { sharedSource.matches(it) }

        assertTrue(sources.isNotEmpty(), "No production file of a shared module found under $projectRoot")
        assertEquals(
            emptyList(),
            sourcesInTheWrongPlace(sources),
            "The models, the domain, the nav keys, the shared screens and the start are the same on Android and iOS, " +
                "so their code is in src/commonMain. A function that needs the platform is in " +
                "src/androidMain/.../Name.android.kt and src/iosMain/.../Name.ios.kt.",
        )
    }

    @Test
    fun `every module but the Android app and the architecture tests applies a shared plugin`() {
        assertEquals(
            modulesThatAreNotShared,
            modulesWithoutSharedPlugin(projectBuildFiles),
            "Every other module builds for Android and iOS. Apply motif.shared.library, motif.shared.compose in a " +
                "module with Compose, motif.shared.feature in the impl module of a feature, or motif.feature.api " +
                "in its api module.",
        )
    }

    @Test
    fun `the Android app and a file for one platform have no ViewModel and no screen`() {
        assertEquals(
            emptyList(),
            filesThatName(viewModelOrScreen, codeIn(platformSource)),
            "Android and iOS show the same screens. Move the ViewModel or the screen to src/commonMain of a " +
                "shared module, and leave only the code that needs the platform in this file.",
        )
    }

    @Test
    fun `the module shared is the only one that makes an iOS framework`() {
        assertEquals(
            listOf("shared/build.gradle.kts"),
            buildFilesWithFramework(projectBuildFiles),
            "The iOS app links one framework, and :shared makes it. A second framework would bring its own copy " +
                "of the shared code and of Kotlin. Add the module to the dependencies of :shared instead.",
        )
    }

    @Test
    fun `a file of the domain for one platform declares no class, interface or object`() {
        assertEquals(
            emptyList(),
            filesThatName(typeDeclaration, codeIn(platformFileOfTheDomain)),
            "The models, the rules and the use cases are the same on Android and iOS. Move the class to " +
                "src/commonMain, and leave only the function that asks the platform in this file.",
        )
    }

    @Test
    fun `the code for iOS uses only the libraries of iOS that its layer needs`() {
        assertEquals(
            emptyMap(),
            otherIosLibraries(codeIn(iosSource)),
            "A domain module and :shared use only platform.Foundation, with kotlinx.cinterop, and a module of " +
                "screens uses only Compose. Only MainViewController.ios.kt of :shared uses platform.UIKit, and only " +
                "Decimals.ios.kt of :core:designsystem and PhoneLanguage.ios.kt of :feature:widget:impl use " +
                "platform.Foundation, to follow the phone's numbers and language. Move code that needs more of iOS " +
                "to a data module or to the app. A library that the model code or the database needs goes into the " +
                "list of this rule.",
        )
    }

    @Test
    fun `no text of a shared screen writes a number by itself`() {
        assertEquals(
            emptyList(),
            filesThatName(numberOrUnfilledPlace, readAll(composeTexts)),
            "Compose resources always write 0 to 9 for %1\$d, and they never fill %d or %s. Write %1\$s, and pass " +
                "number.withPhoneDigits() of :core:designsystem, so a phone in Arabic shows its own digits.",
        )
    }

    @Test
    fun `a text with a number or with a place without its position is found, and one with a text is not`() {
        val offenders = listOf(
            "<string name=\"a\">%1\$d dp</string>",
            "<item quantity=\"other\">%d designs</item>",
            "<item quantity=\"other\">%s designs</item>",
        )
        val others = listOf("<string name=\"b\">%1\$s/%2\$s</string>", "<string name=\"c\">100% done</string>")

        assertEquals(offenders, (offenders + others).filter { numberOrUnfilledPlace.containsMatchIn(it) })
    }

    @Test
    fun `a use case for Android only, a module for the JVM and a screen module for Android are found`() {
        val useCase = "domain/design/src/androidMain/kotlin/dev/taiphuong/motif/domain/design/usecase/Planted.kt"
        val startScreen = "shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/StartScreen.kt"
        val newModule = "core/planted/src/main/kotlin/dev/taiphuong/motif/core/planted/Planted.kt"
        val sources = listOf(
            useCase,
            startScreen,
            newModule,
            "shared/src/commonMain/kotlin/dev/taiphuong/motif/shared/MainViewModel.kt",
            "domain/design/src/commonMain/kotlin/dev/taiphuong/motif/domain/design/usecase/Shared.kt",
            "domain/design/src/androidMain/kotlin/dev/taiphuong/motif/domain/design/Platform.android.kt",
            "domain/design/src/iosMain/kotlin/dev/taiphuong/motif/domain/design/Platform.ios.kt",
        )
        val buildFiles = mapOf(
            "domain/planted/build.gradle.kts" to "plugins { id(\"motif.jvm.library\") }",
            "domain/design/build.gradle.kts" to "plugins { id(\"motif.shared.library\") }",
            "feature/feed/api/build.gradle.kts" to "plugins { id(\"motif.feature.api\") }",
            "feature/feed/impl/build.gradle.kts" to "plugins { id(\"motif.shared.feature\") }",
            "core/navigation/build.gradle.kts" to "plugins { id(\"motif.shared.compose\") }",
            "feature/planted/impl/build.gradle.kts" to
                "plugins {\n    id(\"com.android.library\")\n    id(\"motif.android.compose\")\n}",
            "shared/build.gradle.kts" to "plugins { id(\"motif.shared.compose\") }",
            "build-logic/convention/build.gradle.kts" to "plugins { `kotlin-dsl` }",
            "build.gradle.kts" to "plugins { id(\"motif.spotless\") }",
        )

        assertEquals(listOf(useCase, startScreen, newModule), sourcesInTheWrongPlace(sources))
        assertEquals(
            listOf("domain/planted/build.gradle.kts", "feature/planted/impl/build.gradle.kts"),
            modulesWithoutSharedPlugin(buildFiles),
        )
    }

    @Test
    fun `the rule for screens and ViewModels also reads the Android app`() {
        val folder = "app/src/main/kotlin/dev/taiphuong/motif"
        val offenders = mapOf(
            "$folder/PlantedScreen.kt" to "@Composable\ninternal fun PlantedScreen() {",
            "$folder/PlantedViewModel.kt" to "internal class PlantedViewModel : ViewModel()",
        )
        val others = mapOf(
            "$folder/MotifActivity.kt" to "private val viewModel: MainViewModel by viewModel()",
            "app/src/test/kotlin/dev/taiphuong/motif/PlantedScreenTest.kt" to "fun PlantedScreen() {",
        )
        val sources = (offenders + others).filterKeys { platformSource.matches(it) }

        assertEquals(offenders.keys.toList(), filesThatName(viewModelOrScreen, sources))
    }

    @Test
    fun `a ViewModel and a screen in a file for one platform are found, and other functions are not`() {
        val folder = "feature/feed/impl/src"
        val offenders = mapOf(
            "$folder/androidMain/kotlin/Feed.android.kt" to
                "internal class FeedViewModel(key: FeedNavKey) : ViewModel()",
            "$folder/iosMain/kotlin/Feed.ios.kt" to "@Composable\ninternal actual fun FeedScreen(state: FeedUiState) {",
            "$folder/iosMain/kotlin/Scope.ios.kt" to "private fun ColumnScope.PlantedScreen() {",
            "$folder/androidMain/kotlin/List.android.kt" to "fun <T> ListScreen(items: List<T>) {",
        )
        val others = mapOf(
            "$folder/iosMain/kotlin/Awake.ios.kt" to "actual fun Modifier.keepScreenOn(): Modifier = this",
            "$folder/androidMain/kotlin/Leave.android.kt" to
                "actual fun LeaveAppEffect(onLeave: () -> Unit) {\n    val model: FeedViewModel = FeedScreen()",
        )

        assertEquals(offenders.keys.toList(), filesThatName(viewModelOrScreen, offenders + others))
    }

    @Test
    fun `a second module that makes a framework is found`() {
        val buildFiles = mapOf(
            "shared/build.gradle.kts" to "kotlin { iosArm64().binaries.framework { isStatic = true } }",
            "domain/planted/build.gradle.kts" to "kotlin { iosArm64 { binaries.framework(\"Planted\") } }",
            "domain/design/build.gradle.kts" to "plugins { id(\"motif.shared.library\") }",
        )

        assertEquals(
            listOf("shared/build.gradle.kts", "domain/planted/build.gradle.kts"),
            buildFilesWithFramework(buildFiles),
        )
    }

    @Test
    fun `a class, an interface and an object in a file for one platform are found, and a function is not`() {
        val offenders = mapOf(
            "domain/design/src/androidMain/kotlin/ShuffleDesign.android.kt" to "class ShuffleDesign(random: Random)",
            "domain/design/src/iosMain/kotlin/ShuffleDesign.ios.kt" to "internal actual class ShuffleDesign",
            "domain/settings/src/iosMain/kotlin/Themes.ios.kt" to "import motif.Theme\n\nfun interface Themes {",
            "core/model/src/iosMain/kotlin/Ids.ios.kt" to "@Serializable data object Ids",
        )
        val others = mapOf(
            "domain/design/src/iosMain/kotlin/Category.ios.kt" to
                "internal actual fun categoryOf(text: String): String = \"a class or an object of the text\"",
        )

        assertEquals(offenders.keys.toList(), filesThatName(typeDeclaration, offenders + others))
    }

    @Test
    fun `a domain file with UIKit or SQLCipher and a data file with the Keychain and a web view are found`() {
        val domainFile = "domain/design/src/iosMain/kotlin/Planted.ios.kt"
        val domainFileWithDatabase = "domain/settings/src/iosMain/kotlin/Planted.ios.kt"
        val dataFile = "data/generation/src/iosMain/kotlin/Planted.ios.kt"
        val widgetFile = "data/widget/src/iosMain/kotlin/Planted.ios.kt"
        val sources = mapOf(
            domainFile to "import platform.Foundation.NSString\nimport platform.UIKit.UIDevice",
            domainFileWithDatabase to "import sqlcipher.sqlite3_open_v2",
            dataFile to "import platform.Security.SecItemAdd\nval view = platform.WebKit.WKWebView()",
            widgetFile to "import platform.darwin.NSObject",
            IOS_WEATHER_CONNECTION to "import platform.Foundation.NSURLSession\nimport platform.darwin.NSObject",
            "domain/settings/src/iosMain/kotlin/Language.ios.kt" to "import platform.Foundation.NSLocale",
            "data/generation/src/iosMain/kotlin/Engine.ios.kt" to "import litertlm.litert_lm_engine_create",
            "core/database/src/iosMain/kotlin/Driver.ios.kt" to "import sqlcipher.sqlite3_open_v2",
            "core/database/src/iosMain/kotlin/Keychain.ios.kt" to
                "import platform.CoreFoundation.CFRelease\nimport platform.Security.SecItemAdd",
        )

        assertEquals(
            mapOf(
                domainFile to setOf("platform.UIKit"),
                domainFileWithDatabase to setOf("sqlcipher"),
                dataFile to setOf("platform.Security", "platform.WebKit"),
                widgetFile to setOf("platform.darwin"),
            ),
            otherIosLibraries(sources),
        )
    }

    @Test
    fun `a file of the start with UIKit is found, and the view controller of the iOS app is not`() {
        val otherStartFile = "shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/MotifApplication.ios.kt"
        val sources = listOf(IOS_START_VIEW, otherStartFile).associateWith { "import platform.UIKit.UIPasteboard" }

        assertEquals(mapOf(otherStartFile to setOf("platform.UIKit")), otherIosLibraries(sources))
    }

    @Test
    fun `the view controller of the iOS app names only itself, the status bar, the mode and the icon of the app`() {
        assertEquals(
            setOf(
                "NSLayoutConstraint",
                "UIApplication",
                "UIStatusBarStyle",
                "UIStatusBarStyleDarkContent",
                "UIStatusBarStyleDefault",
                "UIStatusBarStyleLightContent",
                "UIUserInterfaceStyle",
                "UIViewController",
                "addChildViewController",
                "alternateIconName",
                "bottomAnchor",
                "didMoveToParentViewController",
                "leadingAnchor",
                "setAlternateIconName",
                "topAnchor",
                "trailingAnchor",
                "translatesAutoresizingMaskIntoConstraints",
            ),
            namesOfUiKit(readAll(productionCodeFiles).getValue(IOS_START_VIEW)),
            "The rest of UIKit also reads the clipboard and the device. MainViewController.ios.kt needs only the " +
                "view controller around the screens, the icons of the status bar, the light or dark mode and the icon of the app.",
        )
    }

    @Test
    fun `the clipboard, a wildcard and a full name of UIKit are found`() {
        val code = "import platform.UIKit.*\nimport platform.UIKit.UIPasteboard\n" +
            "val device = platform.UIKit.UIDevice.currentDevice"

        assertEquals(setOf("*", "UIPasteboard", "UIDevice"), namesOfUiKit(code))
    }

    @Test
    fun `a screen module that uses more of iOS than Compose is found`() {
        val screenFile = "core/designsystem/src/iosMain/kotlin/Planted.ios.kt"
        val widgetFile = "feature/widget/impl/src/iosMain/kotlin/Planted.ios.kt"
        val sources = mapOf(
            screenFile to "import kotlinx.cinterop.useContents\nimport platform.Foundation.NSString",
            widgetFile to "import platform.Foundation.NSLocale",
            "core/navigation/src/iosMain/kotlin/Keyboard.ios.kt" to
                "import androidx.compose.foundation.layout.WindowInsets\n" +
                "import androidx.compose.ui.platform.LocalDensity",
            IOS_NUMBERS to "import platform.Foundation.NSNumberFormatter",
            IOS_WIDGET_LANGUAGE to "import platform.Foundation.NSDateFormatter\nimport platform.UIKit.UIDevice",
        )

        assertEquals(
            mapOf(
                screenFile to setOf("kotlinx.cinterop", "platform.Foundation"),
                widgetFile to setOf("platform.Foundation"),
                IOS_WIDGET_LANGUAGE to setOf("platform.UIKit"),
            ),
            otherIosLibraries(sources),
        )
    }

    private fun codeIn(place: Regex): Map<String, String> =
        readAll(productionCodeFiles.filter { place.matches(pathInProject(it)) })

    private fun otherIosLibraries(sources: Map<String, String>): Map<String, Set<String>> = sources
        .mapValues { (path, text) -> iosLibrariesIn(text) - allowedIosLibraries(path) }
        .filterValues { it.isNotEmpty() }

    private fun namesOfUiKit(code: String): Set<String> =
        nameOfUiKit.findAll(code).map { it.groupValues[1] }.toSet()

    private fun iosLibrariesIn(text: String): Set<String> = iosLibrary.findAll(text).map { it.value }.toSet()

    private fun allowedIosLibraries(path: String): Set<String> = when {
        path == IOS_START_VIEW -> setOf("platform.UIKit")
        path == IOS_NUMBERS || path == IOS_WIDGET_LANGUAGE -> setOf("platform.Foundation")
        path == IOS_WEATHER_CONNECTION -> iosLibrariesOfTheDomain + "platform.darwin"
        path.startsWith("data/generation/") -> iosLibrariesOfTheModelCode
        path.startsWith("core/database/") -> iosLibrariesOfTheDatabase
        pathInScreenModule.matches(path) -> emptySet()
        else -> iosLibrariesOfTheDomain
    }

    private fun sourcesInTheWrongPlace(sources: List<String>): List<String> =
        sources.filterNot { allowedPlace.matches(it) }

    private fun modulesWithoutSharedPlugin(buildFiles: Map<String, String>): List<String> = buildFiles
        .filter { (path, text) -> moduleBuildFile.matches(path) && !sharedPlugin.containsMatchIn(text) }
        .keys.sorted()

    private fun buildFilesWithFramework(buildFiles: Map<String, String>): List<String> =
        buildFiles.filterValues { frameworkDeclaration.containsMatchIn(it) }.keys.toList()
}
