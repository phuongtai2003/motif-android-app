package dev.taiphuong.motif.feature.settings.impl.home

import android.Manifest.permission.POST_NOTIFICATIONS
import android.provider.Settings
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.nightly.FakeNightlySchedule
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import dev.taiphuong.motif.feature.settings.impl.assertControlsHaveRoomForAFinger
import dev.taiphuong.motif.feature.settings.impl.component.FakePermissionDialog
import dev.taiphuong.motif.feature.settings.impl.isButton
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<SettingsIntent>()
    private val permissionDialog = FakePermissionDialog()
    private val schedule = FakeNightlySchedule()

    @Test
    fun `the first row is Tastes and a tap opens it once`() {
        showSettings()

        composeRule.onAllNodes(isButton and !hasContentDescription("Back")).onFirst()
            .assertTextEquals("Tastes", "Themes, styles, colors and feel")
            .performClick()

        assertEquals(listOf<SettingsIntent>(SettingsIntent.OpenTastes), intents)
    }

    @Test
    fun `a tap on Appearance opens it once`() {
        showSettings()

        composeRule.onNodeWithText("Appearance").performClick()

        assertEquals(listOf<SettingsIntent>(SettingsIntent.OpenAppearance), intents)
    }

    @Test
    fun `a tap on AI models opens it once`() {
        showSettings()

        composeRule.onNodeWithText("AI models").performClick()

        assertEquals(listOf<SettingsIntent>(SettingsIntent.OpenAiModels), intents)
    }

    @Test
    fun `a tap on Back leaves Settings`() {
        showSettings()

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf<SettingsIntent>(SettingsIntent.GoBack), intents)
    }

    @Test
    fun `every control has a touch target of at least 48 dp that it shares with no other control`() {
        showSettings()

        composeRule.assertControlsHaveRoomForAFinger()
    }

    @Test
    fun `each row is one button with its title and its line as the name`() {
        showSettings()

        composeRule.onNodeWithText("Appearance").assertTextEquals("Appearance", "Mode and color themes")
            .assert(isButton)
        composeRule.onNodeWithText("AI models").assertTextEquals("AI models", "Download and pick a model")
            .assert(isButton)
    }

    @Test
    fun `Back is a button with a name`() {
        showSettings()

        composeRule.onNodeWithContentDescription("Back").assert(isButton)
    }

    @Test
    fun `the title is a heading`() {
        showSettings()

        composeRule.onNodeWithText("Settings").assert(isHeading())
    }

    @Test
    fun `the last row is one switch with its title and its line`() {
        showSettings()

        nightlySwitch()
            .assertTextEquals("New designs every night", "Up to 20 while the phone charges and nobody uses it.")
            .assertIsOff()
            .performClick()

        assertEquals(listOf<SettingsIntent>(SettingsIntent.TurnNightlyDesigns(isOn = true)), intents)
    }

    @Test
    fun `without a model the switch says what it needs and can't be moved`() {
        showSettings(nightlyWithoutModel)

        nightlySwitch()
            .assertTextEquals("New designs every night", "Needs an AI model on this phone.")
            .assertIsNotEnabled()
            .performClick()

        assertEquals(emptyList(), intents)
    }

    @Test
    fun `before the switch is read there is none`() {
        showSettings(nightlySwitch = null)

        nightlySwitch().assertDoesNotExist()
    }

    @Test
    fun `without the permission the night is turned on after either answer`() {
        showScreen()

        listOf(false, true).forEachIndexed { index, isGranted ->
            nightlySwitch().performClick()
            assertEquals(index + 1, permissionDialog.askedPermissions.size)
            nightlySwitch().assertIsOff()

            composeRule.runOnIdle { permissionDialog.answer(isGranted) }

            nightlySwitch().assertIsOn().performClick()
            nightlySwitch().assertIsOff()
            assertEquals(index + 1, permissionDialog.askedPermissions.size)
        }
    }

    @Test
    fun `with the permission the night is turned on at once`() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(POST_NOTIFICATIONS)
        showScreen()

        nightlySwitch().performClick()

        nightlySwitch().assertIsOn()
        assertEquals(emptyList(), permissionDialog.askedPermissions)
    }

    @Test
    fun `a night that can't be saved shows the message and stays on`() {
        runBlocking { schedule.turnOn() }
        schedule.result = NightlyScheduleResult.Failed
        showScreen()

        nightlySwitch().performClick()

        composeRule.onNodeWithText("Couldn't save your choice. Try again.").assertIsDisplayed()
        nightlySwitch().assertIsOn()
    }

    @Test
    fun `a night that is not allowed shows what to turn on first and stays off`() {
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(POST_NOTIFICATIONS)
        schedule.result = NightlyScheduleResult.NotAllowed
        showScreen()

        nightlySwitch().performClick()

        composeRule.onNodeWithText("Turn on Background App Refresh for Motif in the iOS Settings app first.")
            .assertIsDisplayed()
        nightlySwitch().assertIsOff()
    }

    @Test
    fun `the hint and its button are there only while the switch is on`() {
        var shown by mutableStateOf(nightlyOn)
        composeRule.setContent { SettingsPicture(darkTheme = false, shown) }

        hint().performScrollTo().assertIsDisplayed()
        phoneSettingsButton().performScrollTo().assertIsDisplayed().assert(isButton)

        listOf(nightlyOff, nightlyWithoutModel).forEach {
            shown = it

            hint().assertDoesNotExist()
            phoneSettingsButton().assertDoesNotExist()
        }
    }

    @Test
    fun `a tap on Open phone settings opens the page of the app`() {
        runBlocking { schedule.turnOn() }
        showScreen()

        phoneSettingsButton().performScrollTo().performClick()
        composeRule.waitForIdle()

        val application = RuntimeEnvironment.getApplication()
        val started = shadowOf(application).nextStartedActivity
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, started.action)
        assertEquals("package:${application.packageName}", started.dataString)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `with the switch on every control has a touch target of at least 48 dp of its own`() {
        showSettings(nightlyOn)

        composeRule.assertControlsHaveRoomForAFinger()
    }

    private fun hint() = composeRule.onNodeWithText(
        "No new designs in the morning? Let Motif work in the background, " +
            "and don't close it in the list of recent apps.",
    )

    private fun phoneSettingsButton() = composeRule.onNodeWithText("Open phone settings")

    private fun nightlySwitch() = composeRule.onNode(isToggleable())

    private fun showSettings(nightlySwitch: NightlySwitch? = nightlyOff) = composeRule.setContent {
        SettingsPicture(darkTheme = false, nightlySwitch, onIntent = intents::add)
    }

    private fun showScreen() {
        val viewModel = SettingsViewModel(schedule, FakeModelRepository())
        composeRule.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides permissionDialog) {
                MotifTheme(darkTheme = false) { SettingsScreen(viewModel, onNavigate = {}, onGoBack = {}) }
            }
        }
    }
}
