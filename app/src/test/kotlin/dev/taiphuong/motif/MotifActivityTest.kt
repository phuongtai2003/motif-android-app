package dev.taiphuong.motif

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Parcel
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.core.view.WindowCompat
import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.testing.fake.FakeAppearanceRepository
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignStorage
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.SilentDesignStorage
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.shared.start.MainViewModel
import java.io.ObjectInputStream
import java.io.Serializable
import kotlin.test.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.android.getKoin
import org.koin.androidx.viewmodel.ext.android.getViewModel
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.shadows.ShadowAppTask

private var readObjects = 0

@RunWith(RobolectricTestRunner::class)
class MotifActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = RuntimeEnvironment.getApplication()

    @Before
    fun keepTheRealDatabaseClosed() {
        RuntimeEnvironment.getApplication().getKoin().declare<DesignStorage>(SilentDesignStorage())
    }

    @Test
    fun `an object that another app puts in the start intent is never read`() {
        val intent = Intent(context, MotifActivity::class.java).putExtra("object", ObjectOfAnotherApp())

        val activity = Robolectric.buildActivity(MotifActivity::class.java, intent.sentByAnotherApp()).create().get()
        activity.getViewModel<MainViewModel>()

        assertEquals(0, readObjects)
    }

    @Test
    fun `everything that another app puts in the start intent is gone after the start`() {
        val intent = Intent(context, MotifActivity::class.java).putExtra("object", ObjectOfAnotherApp())

        val activity = Robolectric.buildActivity(MotifActivity::class.java, intent.sentByAnotherApp()).create().get()

        assertEquals(emptySet(), activity.intent.extras?.keySet().orEmpty())
    }

    @Test
    fun `the icons of the status bar follow the shown design and return when the reel closes`() {
        val dark = sampleDesign(1, "Dark")
        val light = sampleDesign(2, "Light").withBackground("#FFFBE0")
        useFakesWith(listOf(dark, light), Appearance(mode = ThemeMode.LIGHT))
        val controller = Robolectric.buildActivity(MotifActivity::class.java).setup()
        val activity = controller.get()
        composeRule.onNodeWithContentDescription("Dark, card").assertIsDisplayed()
        assertEquals(true, activity.hasDarkStatusBarIcons())

        composeRule.onNodeWithContentDescription("Dark, card").performClick()
        composeRule.onNodeWithContentDescription("Dark, Card").assertIsDisplayed()
        assertEquals(false, activity.hasDarkStatusBarIcons())
        composeRule.onNodeWithContentDescription("Dark, Card").performTouchInput { swipeUp() }
        composeRule.onNodeWithContentDescription("Light, Card").assertIsDisplayed()
        assertEquals(true, activity.hasDarkStatusBarIcons())
        composeRule.onNodeWithContentDescription("Light, Card").performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        assertEquals(false, activity.hasDarkStatusBarIcons())

        composeRule.runOnUiThread { activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.onNodeWithContentDescription("Dark, card").assertIsDisplayed()

        assertEquals(true, activity.hasDarkStatusBarIcons())
        controller.pause().stop().destroy()
    }

    @Test
    fun `turning the phone does not switch to the picked icon`() {
        val controller = startWithBlueberryPicked()

        controller.recreate()

        assertEquals("dev.taiphuong.motif.MainActivity", context.appList().single().name)
        controller.pause().stop().destroy()
    }

    @Test
    fun `turning the screen off does not switch to the picked icon`() {
        val controller = startWithBlueberryPicked()
        shadowOf(context.getSystemService(PowerManager::class.java)).turnScreenOn(false)

        controller.pause().stop()

        assertEquals("dev.taiphuong.motif.MainActivity", context.appList().single().name)
        controller.destroy()
    }

    @Test
    fun `leaving Motif switches to the picked icon`() {
        val controller = startWithBlueberryPicked()
        plantTaskOfMotif(activities = 1)

        controller.pause().stop()

        assertEquals("dev.taiphuong.motif.BlueberryIcon", context.appList().single().name)
        controller.destroy()
    }

    @Test
    fun `the phone settings that Motif opens do not switch to the picked icon`() {
        val controller = startWithBlueberryPicked()
        val appPage = Uri.fromParts("package", context.packageName, null)
        controller.get().startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appPage))
        plantTaskOfMotif(activities = 2)

        controller.pause().stop()

        assertEquals("dev.taiphuong.motif.MainActivity", context.appList().single().name)
        controller.destroy()
    }

    private fun plantTaskOfMotif(activities: Int) {
        val task = ShadowAppTask.newInstance()
        shadowOf(task).setTaskInfo(ActivityManager.RecentTaskInfo().also { it.numActivities = activities })
        shadowOf(context.getSystemService(ActivityManager::class.java)).setAppTasks(listOf(task))
    }

    private fun startWithBlueberryPicked(): ActivityController<MotifActivity> {
        useFakesWith(emptyList(), Appearance(icon = AppIcon.BLUEBERRY))
        val controller = Robolectric.buildActivity(MotifActivity::class.java).setup()
        composeRule.waitForIdle()
        return controller
    }

    private fun useFakesWith(designs: List<Design>, appearance: Appearance) =
        with(RuntimeEnvironment.getApplication().getKoin()) {
            declare<DesignStorage>(FakeDesignStorage())
            declare<DesignRepository>(FakeDesignRepository(designs))
            declare<CollectionRepository>(FakeCollectionRepository())
            declare<TemplateRepository>(FakeTemplateRepository())
            declare<ModelRepository>(FakeModelRepository())
            declare<TasteRepository>(FakeTasteRepository())
            declare<TasteSettingsRepository>(FakeTasteSettingsRepository(OnboardingStep.DONE))
            declare<AppearanceRepository>(FakeAppearanceRepository(appearance))
        }

    private fun MotifActivity.hasDarkStatusBarIcons(): Boolean =
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars

    private fun Design.withBackground(hex: String) =
        copy(recipe = recipe.copy(tokens = recipe.tokens + ("bg" to TokenValue.Color(hex))))

    private fun Intent.sentByAnotherApp(): Intent {
        val parcel = Parcel.obtain()
        writeToParcel(parcel, 0)
        parcel.setDataPosition(0)
        return Intent.CREATOR.createFromParcel(parcel).also { it.setExtrasClassLoader(javaClass.classLoader) }
    }
}

private class ObjectOfAnotherApp : Serializable {
    private fun readObject(input: ObjectInputStream) {
        input.defaultReadObject()
        readObjects++
    }
}
