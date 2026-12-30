package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.PairAnswer
import dev.taiphuong.motif.domain.taste.model.PairSide
import dev.taiphuong.motif.domain.taste.model.changedBy
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain

private const val MARK_MILLIS = 300L

@OptIn(ExperimentalCoroutinesApi::class)
class ThisOrThatTest {
    private val fakes = OnboardingFakes(OnboardingStep.THIS_OR_THAT, onePickOfEach)

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `an answer is marked for 300 ms and then the next pair comes`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val side = viewModel.round().currentPair.first

        viewModel.onIntent(OnboardingIntent.Answer(side))
        advanceTimeBy(MARK_MILLIS - 1)
        runCurrent()
        assertEquals(side.answer, viewModel.round().shownAnswer)
        assertEquals(0, viewModel.round().currentIndex)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(null, viewModel.round().shownAnswer)
        assertEquals(1, viewModel.round().currentIndex)
    }

    @Test
    fun `a second tap while the mark shows does nothing`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val pair = viewModel.round().currentPair

        viewModel.onIntent(OnboardingIntent.Answer(pair.first))
        viewModel.onIntent(OnboardingIntent.Answer(pair.second))

        assertEquals(listOf(pair.first.answer), viewModel.round().answers)
    }

    @Test
    fun `a tap on the pair before does not answer the new one`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val firstPair = viewModel.round().currentPair
        answer(viewModel, firstPair.first)

        viewModel.onIntent(OnboardingIntent.Answer(firstPair.first))

        assertEquals(1, viewModel.round().answers.size)
    }

    @Test
    fun `after five answers all of them are stored and the taste shows`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()

        val answers = List(5) {
            val side = viewModel.round().currentPair.second
            assertEquals(emptyList(), fakes.tastes.answers)
            answer(viewModel, side)
            side.answer
        }

        assertEquals(OnboardingStep.YOUR_TASTE, viewModel.state.value.step)
        assertEquals(answers.filterIsInstance<PairAnswer.OfTag>().map { it.tag }, fakes.tastes.answers)
        assertEquals(Feel().changedBy(assertIs<PairAnswer.OfFeel>(answers[2]).change), fakes.settings.feel())
        assertEquals(fakes.settings.feel(), viewModel.state.value.feel)
    }

    @Test
    fun `Skip after two answers stores both of them and the second counts from its tap`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val first = viewModel.round().currentPair.first
        answer(viewModel, first)
        val second = viewModel.round().currentPair.first

        viewModel.onIntent(OnboardingIntent.Answer(second))
        viewModel.onIntent(OnboardingIntent.SkipRound)

        assertEquals(OnboardingStep.YOUR_TASTE, viewModel.state.value.step)
        assertEquals(tagsOf(first, second), fakes.tastes.answers)
    }

    @Test
    fun `only the answers of the last round count`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        repeat(4) { answer(viewModel, viewModel.round().currentPair.first) }
        viewModel.onIntent(OnboardingIntent.SkipRound)
        viewModel.state.first { it.feel != Feel() }

        viewModel.onIntent(OnboardingIntent.Back)
        val side = viewModel.round().currentPair.second
        answer(viewModel, side)
        viewModel.onIntent(OnboardingIntent.SkipRound)
        viewModel.state.first { it.feel == Feel() }

        assertEquals(tagsOf(side), fakes.tastes.answers)
        assertEquals(Feel(), fakes.settings.feel())
    }

    @Test
    fun `a round that is left with Back stores nothing`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        viewModel.onIntent(OnboardingIntent.Answer(viewModel.round().currentPair.first))

        viewModel.onIntent(OnboardingIntent.Back)
        advanceTimeBy(MARK_MILLIS * 2)

        assertEquals(OnboardingStep.FEEL, viewModel.state.value.step)
        assertEquals(emptyList(), fakes.tastes.answers)
    }

    @Test
    fun `after a restart the round starts with its first pair`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        answer(viewModel, viewModel.round().currentPair.first)

        val round = fakes.viewModel().round()

        assertEquals(0, round.currentIndex)
        assertEquals(emptyList(), round.answers)
        assertEquals(5, round.pairs.size)
    }

    @Test
    fun `answers that can't be stored are named and the taste shows`() = fakes.runViewModelTest {
        val viewModel = fakes.viewModel()
        val effects = effectsOf(viewModel)
        fakes.tastes.failsWrites = true

        viewModel.onIntent(OnboardingIntent.SkipRound)

        assertEquals(OnboardingStep.YOUR_TASTE, viewModel.state.value.step)
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowSaveFailure), effects)
    }

    private fun OnboardingViewModel.round(): ThisOrThatRound = state.value.round!!

    private fun tagsOf(vararg sides: PairSide) = sides.map { assertIs<PairAnswer.OfTag>(it.answer).tag }

    private fun TestScope.answer(viewModel: OnboardingViewModel, side: PairSide) {
        viewModel.onIntent(OnboardingIntent.Answer(side))
        advanceTimeBy(MARK_MILLIS)
        runCurrent()
    }
}
