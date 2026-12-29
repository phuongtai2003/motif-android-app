package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.TasteFakes
import dev.taiphuong.motif.feature.onboarding.impl.music
import dev.taiphuong.motif.feature.onboarding.impl.onePickOfEach
import dev.taiphuong.motif.feature.onboarding.impl.retro
import dev.taiphuong.motif.feature.onboarding.impl.travel
import dev.taiphuong.motif.feature.onboarding.impl.warm
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ChangeTasteViewModelTest {
    private val fakes = TasteFakes(feel = Feel(energy = 0.2f))

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `each part opens with its options and the stored taste`() = runTest {
        TastePart.entries.forEach { part ->
            val state = viewModel(part).state.value

            assertEquals(part, state.part)
            assertEquals(onePickOfEach, state.taste?.picks)
            assertEquals(Feel(energy = 0.2f), state.taste?.feel)
            assertTrue(state.taste!!.options.run { themes.isNotEmpty() && styles.isNotEmpty() && tones.isNotEmpty() })
        }
    }

    @Test
    fun `a tap is stored at once and asks for a fresh Feed`() = runTest {
        val viewModel = viewModel(TastePart.THEMES)

        viewModel.onIntent(ChangeTasteIntent.Toggle(travel))

        assertEquals(Picks(onePickOfEach.tags + travel), fakes.tastes.picks())
        assertEquals(fakes.tastes.picks(), viewModel.state.value.taste?.picks)
        assertTrue(fakes.settings.wantsFreshFeed())
    }

    @Test
    fun `the last pick stays and Feed does not start again`() = runTest {
        val viewModel = viewModel(TastePart.THEMES)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ChangeTasteIntent.Toggle(music))

        assertEquals(onePickOfEach, viewModel.state.value.taste?.picks)
        assertFalse(fakes.settings.wantsFreshFeed())
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `a tap on an option of another part changes nothing`() = runTest {
        viewModel(TastePart.THEMES).onIntent(ChangeTasteIntent.Toggle(retro))

        assertEquals(onePickOfEach, fakes.tastes.picks())
    }

    @Test
    fun `a pick that can't be stored gets no mark and says so`() = runTest {
        val viewModel = viewModel(TastePart.STYLES)
        val effects = effectsOf(viewModel)
        fakes.tastes.failsWrites = true

        viewModel.onIntent(ChangeTasteIntent.Toggle(retro))

        assertEquals(onePickOfEach, viewModel.state.value.taste?.picks)
        assertEquals(listOf<ChangeTasteEffect>(ChangeTasteEffect.ShowSaveFailure), effects)
        assertFalse(fakes.settings.wantsFreshFeed())
    }

    @Test
    fun `a moved slider shows at once and is stored one time when it is let go`() = runTest {
        val storedFeels = mutableListOf<Feel>()
        val settings = object : TasteSettingsRepository by fakes.settings {
            override suspend fun setFeel(feel: Feel): TasteWriteResult {
                storedFeels += feel
                return fakes.settings.setFeel(feel)
            }
        }
        val viewModel = viewModel(TastePart.FEEL, settings)
        val sampleBefore = viewModel.state.value.taste?.sample

        viewModel.onIntent(ChangeTasteIntent.ShowFeel(Feel(sharpness = 0.9f)))
        viewModel.onIntent(ChangeTasteIntent.ShowFeel(Feel(sharpness = 1f)))
        assertEquals(Feel(sharpness = 1f), viewModel.state.value.taste?.feel)
        assertNotEquals(sampleBefore, viewModel.state.value.taste?.sample)
        assertEquals(emptyList(), storedFeels)

        viewModel.onIntent(ChangeTasteIntent.KeepFeel)
        assertEquals(listOf(Feel(sharpness = 1f)), storedFeels)
        assertTrue(fakes.settings.wantsFreshFeed())
    }

    @Test
    fun `picks that change while a slider is moved leave the slider`() = runTest {
        val viewModel = viewModel(TastePart.FEEL)
        viewModel.onIntent(ChangeTasteIntent.ShowFeel(Feel(energy = 1f)))

        fakes.tastes.setPicked(warm, isPicked = false)

        assertEquals(Feel(energy = 1f), viewModel.state.value.taste?.feel)
    }

    @Test
    fun `a slider that can't be stored goes back and says so`() = runTest {
        val viewModel = viewModel(TastePart.FEEL)
        val effects = effectsOf(viewModel)
        fakes.settings.failsWrites = true

        viewModel.onIntent(ChangeTasteIntent.ShowFeel(Feel(energy = 1f)))
        viewModel.onIntent(ChangeTasteIntent.KeepFeel)

        assertEquals(Feel(energy = 0.2f), viewModel.state.value.taste?.feel)
        assertEquals(listOf<ChangeTasteEffect>(ChangeTasteEffect.ShowSaveFailure), effects)
    }

    @Test
    fun `Back leaves the screen`() = runTest {
        val viewModel = viewModel(TastePart.TONES)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ChangeTasteIntent.GoBack)

        assertEquals(listOf<ChangeTasteEffect>(ChangeTasteEffect.GoBack), effects)
    }

    private fun viewModel(part: TastePart, settings: TasteSettingsRepository = fakes.settings) = ChangeTasteViewModel(
        key = ChangeTasteNavKey(part),
        tasteRepository = fakes.tastes,
        tasteSettingsRepository = settings,
        templateRepository = fakes.templates,
        changeTaste = ChangeTaste(fakes.tastes, settings, fakes.oneAtATime),
    )

    private fun effectsOf(viewModel: ChangeTasteViewModel): List<ChangeTasteEffect> {
        val effects = mutableListOf<ChangeTasteEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        return effects
    }
}
