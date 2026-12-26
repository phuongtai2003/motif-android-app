package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val APP_MODULE = "app/"
private const val NAVIGATION_SUITE = "androidx.compose.material3.adaptive.navigationsuite"

class NavigationRulesTest {
    private val sources = productionCodeFiles.associate { pathInProject(it) to it.readText() }

    @Test
    fun `the rule reads the file of the app module that names the navigation suite`() {
        assertTrue(sources.any { (path, text) -> path.startsWith(APP_MODULE) && NAVIGATION_SUITE in text })
    }

    @Test
    fun `only the app module names the navigation suite`() {
        assertEquals(
            emptyList(),
            filesOutsideAppThatNameTheNavigationSuite(sources),
            "The bar and the rail are drawn once, around every screen, by MotifNavigation in :app.",
        )
    }

    @Test
    fun `a file that breaks the rule is found, and a file that keeps it is not`() {
        val feature = "feature/feed/impl/src/main/kotlin/Planted.kt"
        val app = "app/src/main/kotlin/Planted.kt"
        val import = "import $NAVIGATION_SUITE.NavigationSuiteScaffold"

        assertEquals(
            listOf(feature),
            filesOutsideAppThatNameTheNavigationSuite(mapOf(feature to import, app to import)),
        )
    }

    private fun filesOutsideAppThatNameTheNavigationSuite(files: Map<String, String>): List<String> = files
        .filter { (path, text) -> !path.startsWith(APP_MODULE) && NAVIGATION_SUITE in text }
        .keys.toList()
}
