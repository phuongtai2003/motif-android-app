package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class YourTasteTest {
    private val fakes = OnboardingFakes(OnboardingStep.YOUR_TASTE, onePickOfEach)
    private val newFakes = OnboardingFakes()

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `five designs in the picked style and tone show`() = fakes.runViewModelTest {
        val designs = fakes.viewModel().designs()

        assertEquals(List(5) { listOf("minimal", "warm") }, designs.map { it.tags.drop(1) })
    }

    @Test
    fun `Done without a change shows the same five`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val designs = viewModel.designs()

        viewModel.onIntent(OnboardingIntent.Change(OnboardingStep.STYLES))
        assertTrue(viewModel.state.value.isChangingTaste)
        viewModel.onIntent(OnboardingIntent.Continue)

        assertEquals(OnboardingStep.YOUR_TASTE, viewModel.state.value.step)
        assertFalse(viewModel.state.value.isChangingTaste)
        assertEquals(designs, viewModel.designs())
    }

    @Test
    fun `Done after a changed pick shows five new ones in the new style`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        viewModel.designs()

        viewModel.onIntent(OnboardingIntent.Change(OnboardingStep.STYLES))
        viewModel.onIntent(OnboardingIntent.Toggle(minimal))
        viewModel.onIntent(OnboardingIntent.Toggle(retro))
        viewModel.onIntent(OnboardingIntent.Continue)

        val designs = viewModel.designs { designs -> designs.all { "retro" in it.tags } }
        assertEquals(5, designs.size)
    }

    @Test
    fun `moved sliders make five new ones`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val designs = viewModel.designs()

        viewModel.onIntent(OnboardingIntent.Change(OnboardingStep.FEEL))
        viewModel.onIntent(OnboardingIntent.ShowFeel(Feel(energy = 0f)))
        viewModel.onIntent(OnboardingIntent.KeepFeel)
        viewModel.onIntent(OnboardingIntent.Continue)

        assertNotEquals(designs, viewModel.designs { it != designs })
    }

    @Test
    fun `Back and Done stay in a changed step until something is picked again`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        viewModel.onIntent(OnboardingIntent.Change(OnboardingStep.TONES))
        viewModel.onIntent(OnboardingIntent.Toggle(warm))

        viewModel.onIntent(OnboardingIntent.Back)
        viewModel.onIntent(OnboardingIntent.Continue)
        assertEquals(OnboardingStep.TONES, viewModel.state.value.step)
        assertTrue(viewModel.state.value.isChangingTaste)

        viewModel.onIntent(OnboardingIntent.Toggle(cool))
        viewModel.onIntent(OnboardingIntent.Back)
        assertEquals(OnboardingStep.YOUR_TASTE, viewModel.state.value.step)
    }

    @Test
    fun `Back starts a new round`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()

        viewModel.onIntent(OnboardingIntent.Back)

        assertEquals(OnboardingStep.THIS_OR_THAT, viewModel.state.value.step)
        assertEquals(0, viewModel.state.value.round?.currentIndex)
    }

    @Test
    fun `the shortest way takes ten taps and puts the five designs first in Feed`() = newFakes.runViewModelTest {
        val viewModel = newFakes.viewModel()
        val tapsUntilTheTaste = listOf(
            OnboardingIntent.Start,
            OnboardingIntent.Toggle(music),
            OnboardingIntent.Continue,
            OnboardingIntent.Toggle(minimal),
            OnboardingIntent.Continue,
            OnboardingIntent.Toggle(warm),
            OnboardingIntent.Continue,
            OnboardingIntent.Continue,
            OnboardingIntent.SkipRound,
        )

        tapsUntilTheTaste.forEach(viewModel::onIntent)
        val designs = viewModel.designs()
        viewModel.onIntent(OnboardingIntent.Finish)
        assertEquals(OnboardingEffect.ShowChooseModel, viewModel.effects.first())
        assertEquals(OnboardingStep.DONE, newFakes.settings.observeStep().first())

        assertEquals(10, tapsUntilTheTaste.size + 1)
        val page = newFakes.designs.freshPages.single()
        assertEquals(20, page.size)
        assertEquals(designs, page.take(5))
        assertFalse(newFakes.settings.wantsFreshFeed())
    }

    @Test
    fun `an answered question for a model leads to Feed`() = fakes.runViewModelTest {
        fakes.models.answerModelChoice()
        val viewModel = fakes.viewModel()
        viewModel.designs()

        viewModel.onIntent(OnboardingIntent.Finish)
        assertEquals(OnboardingEffect.ShowFeed, viewModel.effects.first())
        assertEquals(OnboardingStep.DONE, fakes.settings.observeStep().first())
    }

    @Test
    fun `a page that can't be stored keeps the wish and onboarding ends`() = fakes.runViewModelTest {
        fakes.designs.failsWrites = true
        val viewModel = fakes.viewModel()
        viewModel.designs()

        viewModel.onIntent(OnboardingIntent.Finish)
        assertEquals(OnboardingEffect.ShowChooseModel, viewModel.effects.first())
        assertEquals(OnboardingStep.DONE, fakes.settings.observeStep().first())

        assertTrue(fakes.settings.wantsFreshFeed())
    }

    @Test
    fun `a wish that can't be stored changes nothing and a second try works`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val designs = viewModel.designs()
        fakes.settings.failsWrites = true

        viewModel.onIntent(OnboardingIntent.Finish)

        assertEquals(OnboardingEffect.ShowSaveFailure, viewModel.effects.first())
        assertEquals(emptyList(), fakes.designs.freshPages)
        assertFalse(viewModel.state.value.isFinishing)
        assertEquals(designs, viewModel.state.value.tasteDesigns)

        fakes.settings.failsWrites = false
        viewModel.onIntent(OnboardingIntent.Finish)
        assertEquals(OnboardingEffect.ShowChooseModel, viewModel.effects.first())
    }

    @Test
    fun `while the page is stored every other tap is ignored`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        viewModel.designs()
        fakes.designs.writeMillis = 1_000

        viewModel.onIntent(OnboardingIntent.Finish)
        viewModel.onIntent(OnboardingIntent.Finish)
        viewModel.onIntent(OnboardingIntent.Back)
        fakes.settings.observeStep().first { it == OnboardingStep.DONE }

        assertEquals(OnboardingStep.YOUR_TASTE, viewModel.state.value.step)
        assertEquals(1, fakes.designs.freshPages.size)
    }

    @Test
    fun `a new round without answers and without a change keeps the five`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val designs = viewModel.designs()

        viewModel.onIntent(OnboardingIntent.Back)
        viewModel.onIntent(OnboardingIntent.SkipRound)

        assertEquals(Picks(onePickOfEach.tags), viewModel.state.value.picks)
        assertEquals(designs, viewModel.designs())
    }

    private suspend fun OnboardingViewModel.designs(
        areExpected: (List<Recipe>) -> Boolean = { true },
    ): List<Recipe> = state.first { it.tasteDesigns.isNotEmpty() && areExpected(it.tasteDesigns) }.tasteDesigns
}
