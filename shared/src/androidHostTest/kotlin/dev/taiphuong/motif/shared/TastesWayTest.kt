package dev.taiphuong.motif.shared

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.shared.start.StartScreen
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.dsl.koinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val WAIT_MILLIS = 10_000L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class TastesWayTest {
    private val realTemplates = koinApplication { modules(designDataModule) }.koin.get<TemplateRepository>()
    private val designs = FakeDesignRepository(
        designs = listOf(sampleDesign(1, "Tidal Glass")),
        templates = runBlocking { realTemplates.templates() },
    )

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs, realTemplates)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `two new themes start Feed again one time when it shows`() {
        openTastes()
        tap(hasText("Themes"))
        tap(hasText("Music"))
        tap(hasText("Travel"))
        waitFor(hasText("2 of 5 picked"))
        assertEquals(0, designs.freshPages.size)

        tapBack("Themes")
        waitFor(hasText("Music, Travel"))
        tapBack("Tastes")
        tapBack("Settings")

        waitForFreshFeed()
        assertEquals(1, designs.freshPages.size)
    }

    @Test
    fun `Fill again shows a fresh Feed at once`() {
        openTastes()

        tapAndConfirm("Fill Feed again", "Fill again")

        waitForFreshFeed()
        waitFor(hasContentDescription("Settings"))
        assertEquals(20, designs.freshPages.single().size)
    }

    @Test
    fun `Start over ends on Tastes with the new picks`() {
        openTastes()

        tapAndConfirm("Start over", "Start over")
        listOf("Books", "Continue", "Retro", "Continue", "Neon", "Continue", "Done")
            .forEach { tap(hasText(it) and isEnabled()) }

        waitFor(hasText("Tastes") and isHeading())
        listOf("Books", "Retro", "Neon").forEach { waitFor(hasText(it)) }
        assertEquals(0, designs.freshPages.size)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `in two panes the open design stays beside the fresh Feed`() {
        showApp()
        tap(hasContentDescription("Tidal Glass, card"))
        waitFor(hasContentDescription("Customize"))
        openTastesFromFeed()

        tapAndConfirm("Fill Feed again", "Fill again")

        waitForFreshFeed()
        waitFor(hasContentDescription("Customize"))
        waitFor(hasContentDescription("Settings"))
    }

    private fun openTastes() {
        showApp()
        openTastesFromFeed()
    }

    private fun openTastesFromFeed() {
        tap(hasContentDescription("Settings"))
        tap(hasText("Themes, styles, colors and feel"))
        waitFor(hasText("Tastes") and isHeading())
    }

    private fun tapBack(from: String) {
        waitFor(hasText(from) and isHeading())
        tap(hasContentDescription("Back"))
    }

    private fun tapAndConfirm(button: String, confirmLabel: String) {
        tap(hasText(button))
        tap(hasText(confirmLabel) and hasAnyAncestor(isDialog()))
    }

    private fun waitForFreshFeed() = composeRule.waitUntil(WAIT_MILLIS) { designs.freshPages.isNotEmpty() }

    private fun waitFor(matcher: SemanticsMatcher) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    }

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        composeRule.onNode(matcher).performClick()
    }

    private fun showApp() = composeRule.setContent {
        MotifApp(
            appearance = Appearance(),
            startScreen = StartScreen.FEED,
            hasTryAgainFailed = false,
            showDeveloperTools = false,
            onIntent = {},
        )
    }
}
