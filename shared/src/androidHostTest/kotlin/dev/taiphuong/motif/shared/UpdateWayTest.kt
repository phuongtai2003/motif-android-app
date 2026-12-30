package dev.taiphuong.motif.shared

import android.os.Bundle
import android.os.Parcel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.shared.start.StartScreen
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.dsl.koinApplication
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val WAIT_MILLIS = 10_000L
private val stateBeforeCreate = File("src/androidHostTest/resources/state-before-create.bin")

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-mdpi")
class UpdateWayTest {
    private val realTemplates = koinApplication { modules(designDataModule) }.koin.get<TemplateRepository>()
    private val designs = FakeDesignRepository(
        designs = listOf(sampleDesign(1, "Slow Harbor")),
        templates = runBlocking { realTemplates.templates() },
    )

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs, realTemplates)

    @get:Rule(order = 1)
    val composeRule = createEmptyComposeRule()

    @Test
    fun `after an update Create opens although the version before had no Create`() {
        val bytes = stateBeforeCreate.readBytes()
        val parcel = Parcel.obtain()
        parcel.unmarshall(bytes, 0, bytes.size)
        parcel.setDataPosition(0)
        val state = checkNotNull(parcel.readBundle(javaClass.classLoader))
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).create(state)
        controller.get().showApp()
        controller.start().restoreInstanceState(state).resume().visible()
        composeRule.waitForIdle()

        tap(hasText("Create") and isSelectable())

        waitFor(hasText("Describe a card or a button"))
    }

    private fun waitFor(matcher: SemanticsMatcher) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    }

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        composeRule.onNode(matcher).performClick()
    }

    private fun ComponentActivity.showApp() = setContent {
        MotifApp(
            appearance = Appearance(),
            startScreen = StartScreen.FEED,
            hasTryAgainFailed = false,
            showDeveloperTools = false,
            onIntent = {},
        )
    }
}
