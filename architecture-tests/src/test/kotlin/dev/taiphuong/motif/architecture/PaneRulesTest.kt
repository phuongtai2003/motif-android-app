package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val APP_MODULE = "app/"
private const val PANE_SCENES = "app/src/main/kotlin/dev/taiphuong/motif/PaneScenes.kt"
private const val ADAPTIVE_OPT_IN = "ExperimentalMaterial3AdaptiveApi"
private const val PANE_LAYOUT = "androidx.compose.material3.adaptive.layout"
private const val TABLETOP_FOLD =
    "feature/detail/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/detail/impl/TabletopFold.kt"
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
            "The experimental parts of the pane libraries are wrapped in PaneScenes.kt in :app, " +
                "so an update that changes them breaks one file.",
        )
    }

    @Test
    fun `only the app module names a pane library`() {
        assertEquals(
            emptyList(),
            filesOutsideAppThatNameAPaneLibrary(sources),
            "Which screen is a pane is decided in :app, by paneMetadata. A feature only draws its screen.",
        )
    }

    @Test
    fun `the rule for the app module finds both pane libraries in PaneScenes`() {
        val paneScenes = sources.getValue(PANE_SCENES)

        assertTrue(paneLibraries.all { it.containsMatchIn(paneScenes) })
    }

    @Test
    fun `in the app module only PaneScenes names a pane library`() {
        assertEquals(
            emptyList(),
            otherFilesOfAppThatNameAPaneLibrary(sources),
            "The panes are built in PaneScenes.kt only, so an update of a pane library changes one file of :app.",
        )
    }

    @Test
    fun `the rule for the adaptive library reads the file that names it`() {
        assertTrue(ADAPTIVE in sources.getValue(TABLETOP_FOLD))
    }

    @Test
    fun `outside the app module only TabletopFold names the adaptive library`() {
        assertEquals(
            emptyList(),
            otherFilesOutsideAppThatNameTheAdaptiveLibrary(sources),
            "Detail reads the fold in TabletopFold.kt only and hands it to its screen as a value.",
        )
    }

    @Test
    fun `a file that names the opt-in is found, and PaneScenes is not`() {
        val planted = "app/src/main/kotlin/Planted.kt"
        val optIn = "@OptIn($ADAPTIVE_OPT_IN::class)"

        assertEquals(listOf(planted), otherFilesThatNameTheOptIn(mapOf(planted to optIn, PANE_SCENES to optIn)))
    }

    @Test
    fun `a feature that names a pane library is found, and a file of the app module is not`() {
        val layoutInFeature = "feature/feed/impl/src/commonMain/kotlin/PlantedLayout.kt"
        val navigationInFeature = "feature/feed/impl/src/commonMain/kotlin/PlantedNavigation.kt"
        val app = "app/src/main/kotlin/Planted.kt"
        val files = mapOf(
            layoutInFeature to "import $PANE_LAYOUT.AnimatedPane",
            navigationInFeature to "import $PANE_NAVIGATION.ListDetailSceneStrategy",
            app to "import $PANE_LAYOUT.AnimatedPane",
        )

        assertEquals(listOf(layoutInFeature, navigationInFeature), filesOutsideAppThatNameAPaneLibrary(files))
    }

    @Test
    fun `a second file of the app module that names a pane library is found, and PaneScenes and a string are not`() {
        val layout = "app/src/main/kotlin/PlantedLayout.kt"
        val navigation = "app/src/main/kotlin/PlantedNavigation.kt"
        val string = "app/src/main/kotlin/PlantedString.kt"
        val files = mapOf(
            layout to "import $PANE_LAYOUT.AnimatedPane",
            navigation to "import $PANE_NAVIGATION.ListDetailSceneStrategy",
            string to "val library = \"$PANE_LAYOUT\"",
            PANE_SCENES to "import $PANE_LAYOUT.PaneScaffoldDirective",
        )

        assertEquals(listOf(layout, navigation), otherFilesOfAppThatNameAPaneLibrary(files))
    }

    @Test
    fun `a feature that names the adaptive library is found, and TabletopFold and the app module are not`() {
        val feature = "feature/detail/impl/src/commonMain/kotlin/Planted.kt"
        val app = "app/src/main/kotlin/Planted.kt"
        val adaptive = "import $ADAPTIVE.currentWindowAdaptiveInfoV2"
        val files = listOf(feature, app, TABLETOP_FOLD).associateWith { adaptive }

        assertEquals(listOf(feature), otherFilesOutsideAppThatNameTheAdaptiveLibrary(files))
    }

    private fun otherFilesOfAppThatNameAPaneLibrary(files: Map<String, String>): List<String> = files
        .filter { (path, _) -> path.startsWith(APP_MODULE) && path != PANE_SCENES }
        .filter { (_, text) -> paneLibraries.any { it.containsMatchIn(text) } }
        .keys.toList()

    private fun otherFilesOutsideAppThatNameTheAdaptiveLibrary(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> !path.startsWith(APP_MODULE) && path != TABLETOP_FOLD && ADAPTIVE in text }
        .keys.toList()

    private fun otherFilesThatNameTheOptIn(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> path != PANE_SCENES && ADAPTIVE_OPT_IN in text }
        .keys.toList()

    private fun filesOutsideAppThatNameAPaneLibrary(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> !path.startsWith(APP_MODULE) && (PANE_LAYOUT in text || PANE_NAVIGATION in text) }
        .keys.toList()
}
