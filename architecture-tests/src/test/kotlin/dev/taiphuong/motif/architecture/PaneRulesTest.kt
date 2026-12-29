package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val SHARED_MODULE = "shared/"
private const val PANE_SCENES =
    "shared/src/commonMain/kotlin/dev/taiphuong/motif/shared/pane/PaneScenes.kt"
private const val ADAPTIVE_OPT_IN = "ExperimentalMaterial3AdaptiveApi"
private const val PANE_LAYOUT = "androidx.compose.material3.adaptive.layout"
private const val TABLETOP_FOLD =
    "feature/detail/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/detail/impl/component/stage/TabletopFold.kt"
private const val ADAPTIVE = "androidx.compose.material3.adaptive"
private const val PANE_NAVIGATION = "androidx.compose.material3.adaptive.navigation3"

class PaneRulesTest {
    private val paneLibraries = listOf(PANE_LAYOUT, PANE_NAVIGATION).map { nameOutsideStrings(it) }
    private val sources = productionCodeFiles.associate { pathInProject(it) to it.readText() }

    @Test
    fun `the rules read the file that names the opt-in and both pane libraries`() {
        val paneScenes = sources.getValue(PANE_SCENES)

        assertTrue(listOf(ADAPTIVE_OPT_IN, PANE_LAYOUT, PANE_NAVIGATION).all { it in paneScenes })
    }

    @Test
    fun `only PaneScenes names the adaptive opt-in`() {
        assertEquals(
            emptyList(),
            otherFilesThatNameTheOptIn(sources),
            "The experimental parts of the pane libraries are wrapped in PaneScenes.kt in :shared, " +
                "so an update that changes them breaks one file.",
        )
    }

    @Test
    fun `only the shared module names a pane library`() {
        assertEquals(
            emptyList(),
            filesOutsideSharedThatNameAPaneLibrary(sources),
            "Which screen is a pane is decided in :shared, by paneMetadata. A feature only draws its screen.",
        )
    }

    @Test
    fun `the rule for the shared module finds both pane libraries in PaneScenes`() {
        val paneScenes = sources.getValue(PANE_SCENES)

        assertTrue(paneLibraries.all { it.containsMatchIn(paneScenes) })
    }

    @Test
    fun `in the shared module only PaneScenes names a pane library`() {
        assertEquals(
            emptyList(),
            otherFilesOfSharedThatNameAPaneLibrary(sources),
            "The panes are built in PaneScenes.kt only, so an update of a pane library changes one file of :shared.",
        )
    }

    @Test
    fun `the rule for the adaptive library reads the file that names it`() {
        assertTrue(ADAPTIVE in sources.getValue(TABLETOP_FOLD))
    }

    @Test
    fun `outside the shared module only TabletopFold names the adaptive library`() {
        assertEquals(
            emptyList(),
            otherFilesOutsideSharedThatNameTheAdaptiveLibrary(sources),
            "Detail reads the fold in TabletopFold.kt only and hands it to its screen as a value.",
        )
    }

    @Test
    fun `a file that names the opt-in is found, and PaneScenes is not`() {
        val planted = "shared/src/commonMain/kotlin/Planted.kt"
        val optIn = "@OptIn($ADAPTIVE_OPT_IN::class)"

        assertEquals(listOf(planted), otherFilesThatNameTheOptIn(mapOf(planted to optIn, PANE_SCENES to optIn)))
    }

    @Test
    fun `a feature or the app module that names a pane library is found, and a file of the shared module is not`() {
        val layoutInFeature = "feature/feed/impl/src/commonMain/kotlin/PlantedLayout.kt"
        val navigationInFeature = "feature/feed/impl/src/commonMain/kotlin/PlantedNavigation.kt"
        val app = "app/src/main/kotlin/Planted.kt"
        val shared = "shared/src/commonMain/kotlin/Planted.kt"
        val files = mapOf(
            layoutInFeature to "import $PANE_LAYOUT.AnimatedPane",
            navigationInFeature to "import $PANE_NAVIGATION.ListDetailSceneStrategy",
            app to "import $PANE_LAYOUT.AnimatedPane",
            shared to "import $PANE_LAYOUT.AnimatedPane",
        )

        assertEquals(listOf(layoutInFeature, navigationInFeature, app), filesOutsideSharedThatNameAPaneLibrary(files))
    }

    @Test
    fun `a second file of the shared module that names a pane library is found, and PaneScenes and a string are not`() {
        val layout = "shared/src/commonMain/kotlin/PlantedLayout.kt"
        val navigation = "shared/src/commonMain/kotlin/PlantedNavigation.kt"
        val string = "shared/src/commonMain/kotlin/PlantedString.kt"
        val files = mapOf(
            layout to "import $PANE_LAYOUT.AnimatedPane",
            navigation to "import $PANE_NAVIGATION.ListDetailSceneStrategy",
            string to "val library = \"$PANE_LAYOUT\"",
            PANE_SCENES to "import $PANE_LAYOUT.PaneScaffoldDirective",
        )

        assertEquals(listOf(layout, navigation), otherFilesOfSharedThatNameAPaneLibrary(files))
    }

    @Test
    fun `a file outside the shared module that names the adaptive library is found, and TabletopFold is not`() {
        val feature = "feature/detail/impl/src/commonMain/kotlin/Planted.kt"
        val app = "app/src/main/kotlin/Planted.kt"
        val shared = "shared/src/commonMain/kotlin/Planted.kt"
        val adaptive = "import $ADAPTIVE.currentWindowAdaptiveInfoV2"
        val files = listOf(feature, app, shared, TABLETOP_FOLD).associateWith { adaptive }

        assertEquals(listOf(feature, app), otherFilesOutsideSharedThatNameTheAdaptiveLibrary(files))
    }

    private fun otherFilesOfSharedThatNameAPaneLibrary(files: Map<String, String>): List<String> = files
        .filter { (path, _) -> path.startsWith(SHARED_MODULE) && path != PANE_SCENES }
        .filter { (_, text) -> paneLibraries.any { it.containsMatchIn(text) } }
        .keys.toList()

    private fun otherFilesOutsideSharedThatNameTheAdaptiveLibrary(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> !path.startsWith(SHARED_MODULE) && path != TABLETOP_FOLD && ADAPTIVE in text }
        .keys.toList()

    private fun otherFilesThatNameTheOptIn(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> path != PANE_SCENES && ADAPTIVE_OPT_IN in text }
        .keys.toList()

    private fun filesOutsideSharedThatNameAPaneLibrary(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> !path.startsWith(SHARED_MODULE) && (PANE_LAYOUT in text || PANE_NAVIGATION in text) }
        .keys.toList()
}
