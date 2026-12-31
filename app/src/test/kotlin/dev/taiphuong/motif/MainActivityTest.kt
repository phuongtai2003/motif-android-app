package dev.taiphuong.motif

import android.content.Context
import android.content.Intent
import android.os.Parcel
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.core.view.WindowCompat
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

private var readObjects = 0

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context = RuntimeEnvironment.getApplication()

    @Before
    fun keepTheRealDatabaseClosed() {
        RuntimeEnvironment.getApplication().getKoin().declare<DesignStorage>(SilentDesignStorage())
    }

    @Test
    fun `an object that another app puts in the start intent is never read`() {
        val intent = Intent(context, MainActivity::class.java).putExtra("object", ObjectOfAnotherApp())

        val activity = Robolectric.buildActivity(MainActivity::class.java, intent.sentByAnotherApp()).create().get()
        activity.getViewModel<MainViewModel>()

        assertEquals(0, readObjects)
    }

    @Test
    fun `everything that another app puts in the start intent is gone after the start`() {
        val intent = Intent(context, MainActivity::class.java).putExtra("object", ObjectOfAnotherApp())

        val activity = Robolectric.buildActivity(MainActivity::class.java, intent.sentByAnotherApp()).create().get()

        assertEquals(emptySet(), activity.intent.extras?.keySet().orEmpty())
    }

    @Test
    fun `the icons of the status bar follow the shown design and return when the reel closes`() {
        val dark = sampleDesign(1, "Dark")
        val light = sampleDesign(2, "Light").withBackground("#FFFBE0")
        useFakesWith(listOf(dark, light), Appearance(mode = ThemeMode.LIGHT))
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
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

    private fun MainActivity.hasDarkStatusBarIcons(): Boolean =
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
