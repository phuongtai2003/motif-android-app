package dev.taiphuong.motif.feature.onboarding.impl.startover

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.impl.TasteFakes
import dev.taiphuong.motif.feature.onboarding.impl.cool
import dev.taiphuong.motif.feature.onboarding.impl.onePickOfEach
import dev.taiphuong.motif.feature.onboarding.impl.playful
import dev.taiphuong.motif.feature.onboarding.impl.retro
import dev.taiphuong.motif.feature.onboarding.impl.travel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private val oldFeel = Feel(energy = 0.2f)
private val newFeel = Feel(density = 0.9f)
private val newPicks = Picks(listOf(travel, retro, cool))

@OptIn(ExperimentalCoroutinesApi::class)
class StartOverViewModelTest {
    private val fakes = TasteFakes(feel = oldFeel)

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `it starts with the themes and without picks and with the sliders in the middle`() = runTest {
        val state = viewModel().state.value

        assertEquals(OnboardingStep.THEMES, state.step)
        assertEquals(Picks(), state.taste?.picks)
        assertEquals(Feel(), state.taste?.feel)
        assertFalse(state.canContinue)
    }

    @Test
    fun `Continue goes through four steps and nothing is stored before the end`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        val steps = newPicks.tags.map { pick ->
            viewModel.state.value.step.also { viewModel.pickAndContinue(pick) }
        }
        viewModel.onIntent(StartOverIntent.ShowFeel(newFeel))

        assertEquals(listOf(OnboardingStep.THEMES, OnboardingStep.STYLES, OnboardingStep.TONES), steps)
        assertEquals(OnboardingStep.FEEL, viewModel.state.value.step)
        assertTasteIs(onePickOfEach, oldFeel, wantsFreshFeed = false)
        assertEquals(emptyList(), effects)

        viewModel.onIntent(StartOverIntent.Continue)

        assertTasteIs(newPicks, newFeel, wantsFreshFeed = true)
        assertEquals(listOf<StartOverEffect>(StartOverEffect.GoBack), effects)
    }

    @Test
    fun `Continue does nothing without a pick`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(StartOverIntent.Continue)

        assertEquals(OnboardingStep.THEMES, viewModel.state.value.step)
    }

    @Test
    fun `Back goes one step back with every pick and leaves on Themes with the old taste`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)
        newPicks.tags.forEach { viewModel.pickAndContinue(it) }

        val stepsBack = List(3) {
            viewModel.onIntent(StartOverIntent.Back)
            viewModel.state.value.step
        }

        assertEquals(listOf(OnboardingStep.TONES, OnboardingStep.STYLES, OnboardingStep.THEMES), stepsBack)
        assertEquals(newPicks, viewModel.state.value.taste?.picks)
        assertEquals(emptyList(), effects)

        viewModel.onIntent(StartOverIntent.Back)

        assertEquals(listOf<StartOverEffect>(StartOverEffect.GoBack), effects)
        assertTasteIs(onePickOfEach, oldFeel, wantsFreshFeed = false)
    }

    @Test
    fun `a tap on an option of another step changes nothing`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(StartOverIntent.Toggle(playful))

        assertEquals(Picks(), viewModel.state.value.taste?.picks)
    }

    @Test
    fun `an end that can't be stored stays and says so and a second try works`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)
        newPicks.tags.forEach { viewModel.pickAndContinue(it) }
        fakes.tastes.failsWrites = true

        viewModel.onIntent(StartOverIntent.Continue)

        assertEquals(OnboardingStep.FEEL, viewModel.state.value.step)
        assertTrue(viewModel.state.value.canContinue)
        assertTasteIs(onePickOfEach, oldFeel, wantsFreshFeed = false)
        assertEquals(listOf<StartOverEffect>(StartOverEffect.ShowSaveFailure), effects)

        fakes.tastes.failsWrites = false
        viewModel.onIntent(StartOverIntent.Continue)

        assertTasteIs(newPicks, Feel(), wantsFreshFeed = true)
        assertEquals(StartOverEffect.GoBack, effects.last())
    }

    @Test
    fun `while the end is stored every tap is ignored`() = runTest {
        val storing = CompletableDeferred<Unit>()
        val slowTastes = object : TasteRepository by fakes.tastes {
            override suspend fun replacePicks(picks: Picks): TasteWriteResult {
                storing.await()
                return fakes.tastes.replacePicks(picks)
            }
        }
        val viewModel = viewModel(slowTastes)
        val effects = effectsOf(viewModel)
        newPicks.tags.forEach { viewModel.pickAndContinue(it) }

        viewModel.onIntent(StartOverIntent.Continue)
        assertFalse(viewModel.state.value.canContinue)
        viewModel.onIntent(StartOverIntent.Back)
        viewModel.onIntent(StartOverIntent.ShowFeel(newFeel))
        viewModel.onIntent(StartOverIntent.Continue)
        storing.complete(Unit)

        assertEquals(OnboardingStep.FEEL, viewModel.state.value.step)
        assertTasteIs(newPicks, Feel(), wantsFreshFeed = true)
        assertEquals(listOf<StartOverEffect>(StartOverEffect.GoBack), effects)
    }

    private fun StartOverViewModel.pickAndContinue(pick: Tag) {
        onIntent(StartOverIntent.Toggle(pick))
        onIntent(StartOverIntent.Continue)
    }

    private suspend fun assertTasteIs(picks: Picks, feel: Feel, wantsFreshFeed: Boolean) {
        assertEquals(picks, fakes.tastes.picks())
        assertEquals(feel, fakes.settings.feel())
        assertEquals(wantsFreshFeed, fakes.settings.wantsFreshFeed())
    }

    private fun viewModel(tastes: TasteRepository = fakes.tastes) =
        StartOverViewModel(fakes.templates, ChangeTaste(tastes, fakes.settings, fakes.oneAtATime))

    private fun effectsOf(viewModel: StartOverViewModel): List<StartOverEffect> {
        val effects = mutableListOf<StartOverEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        return effects
    }
}
