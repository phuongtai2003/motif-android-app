package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `Continue goes through the steps in their order and Back returns with every pick`() = runTest {
        val fakes = OnboardingFakes()
        val viewModel = fakes.viewModel()

        viewModel.onIntent(OnboardingIntent.Start)
        val stepsForward = onePickOfEach.tags.map { pick ->
            viewModel.state.value.step.also {
                viewModel.onIntent(OnboardingIntent.Toggle(pick))
                viewModel.onIntent(OnboardingIntent.Continue)
            }
        }
        val stepsBack = List(5) {
            viewModel.state.value.step.also { viewModel.onIntent(OnboardingIntent.Back) }
        }

        assertEquals(listOf(OnboardingStep.THEMES, OnboardingStep.STYLES, OnboardingStep.TONES), stepsForward)
        assertEquals(
            listOf(
                OnboardingStep.FEEL,
                OnboardingStep.TONES,
                OnboardingStep.STYLES,
                OnboardingStep.THEMES,
                OnboardingStep.WELCOME,
            ),
            stepsBack,
        )
        assertEquals(OnboardingStep.WELCOME, viewModel.state.value.step)
        assertEquals(onePickOfEach, viewModel.state.value.picks)
    }

    @Test
    fun `Continue does nothing without a pick`() = runTest {
        val fakes = OnboardingFakes()
        val viewModel = fakes.viewModel()
        viewModel.onIntent(OnboardingIntent.Start)

        assertFalse(viewModel.state.value.canContinue)
        viewModel.onIntent(OnboardingIntent.Continue)

        assertEquals(OnboardingStep.THEMES, viewModel.state.value.step)
    }

    @Test
    fun `after a restart the same step and picks and sliders show`() = runTest {
        val fakes = OnboardingFakes()
        val before = fakes.viewModel()
        before.onIntent(OnboardingIntent.Start)
        before.onIntent(OnboardingIntent.Toggle(travel))
        before.onIntent(OnboardingIntent.Toggle(music))
        before.onIntent(OnboardingIntent.Continue)
        fakes.settings.setFeel(Feel(energy = 0.2f))

        val after = fakes.viewModel().state.value

        assertEquals(OnboardingStep.STYLES, after.step)
        assertEquals(Picks(listOf(travel, music)), after.picks)
        assertEquals(Feel(energy = 0.2f), after.feel)
    }

    @Test
    fun `a stored step without the pick it needs falls back to the step of that pick`() = runTest {
        val stepByPicks = mapOf(
            emptyList<Tag>() to OnboardingStep.THEMES,
            listOf(music) to OnboardingStep.STYLES,
            listOf(music, minimal) to OnboardingStep.TONES,
        )

        stepByPicks.forEach { (picks, step) ->
            val viewModel = OnboardingFakes(OnboardingStep.YOUR_TASTE, Picks(picks)).viewModel()

            assertEquals(step, viewModel.state.value.step)
        }
    }

    @Test
    fun `a pick changes the sample card and each style has a small one of its own`() = runTest {
        val fakes = OnboardingFakes(OnboardingStep.STYLES, Picks(listOf(music)))
        val viewModel = fakes.viewModel()
        val sampleBefore = viewModel.state.value.taste.sample

        viewModel.onIntent(OnboardingIntent.Toggle(playful))

        val state = viewModel.state.value
        assertNotEquals(sampleBefore, state.taste.sample)
        assertEquals(state.taste.sample, state.taste.styleSamples[playful.name])
        assertEquals(state.taste.options.styles, state.taste.styleSamples.keys.toList())
        assertEquals(state.taste.styleSamples.size, state.taste.styleSamples.values.toSet().size)
    }

    @Test
    fun `a moved slider shows on the sample card at once and is stored when the finger is lifted`() = runTest {
        val fakes = OnboardingFakes(OnboardingStep.FEEL, onePickOfEach)
        val viewModel = fakes.viewModel()

        viewModel.onIntent(OnboardingIntent.ShowFeel(Feel(sharpness = 1f)))
        assertEquals(TokenValue.Number(4), viewModel.state.value.taste.sample?.tokens?.get("radius"))
        assertEquals(Feel(), fakes.settings.feel())

        viewModel.onIntent(OnboardingIntent.KeepFeel)
        assertEquals(Feel(sharpness = 1f), fakes.settings.feel())
    }

    @Test
    fun `Skip leaves nothing picked and ends onboarding without a wish for a fresh Feed`() = runTest {
        val fakes = OnboardingFakes(picks = onePickOfEach)
        fakes.settings.setFeel(Feel(energy = 1f))
        fakes.settings.setWantsFreshFeed(true)
        val viewModel = fakes.viewModel()
        val effects = effectsOf(viewModel)

        viewModel.onIntent(OnboardingIntent.SkipAll)

        assertEquals(Picks(), fakes.tastes.picks())
        assertEquals(Feel(), fakes.settings.feel())
        assertFalse(fakes.settings.wantsFreshFeed())
        assertEquals(OnboardingStep.DONE, fakes.settings.observeStep().first())
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowChooseModel), effects)
    }

    @Test
    fun `Skip shows Feed when the question for a model was answered`() = runTest {
        val fakes = OnboardingFakes()
        fakes.models.answerModelChoice()
        val viewModel = fakes.viewModel()
        val effects = effectsOf(viewModel)

        viewModel.onIntent(OnboardingIntent.SkipAll)

        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowFeed), effects)
    }

    @Test
    fun `a Skip that can't be stored stays on Welcome and says so and works later`() = runTest {
        val fakes = OnboardingFakes()
        val viewModel = fakes.viewModel()
        val effects = effectsOf(viewModel)
        fakes.settings.failsWrites = true

        viewModel.onIntent(OnboardingIntent.SkipAll)

        assertEquals(OnboardingStep.WELCOME, viewModel.state.value.step)
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowSaveFailure), effects)

        fakes.settings.failsWrites = false
        viewModel.onIntent(OnboardingIntent.SkipAll)
        assertEquals(OnboardingEffect.ShowChooseModel, effects.last())
    }

    @Test
    fun `an app that was closed after the last tap leaves onboarding at once`() = runTest {
        val fakes = OnboardingFakes()
        fakes.settings.setStep(OnboardingStep.DONE)

        val effects = effectsOf(fakes.viewModel())

        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowChooseModel), effects)
    }

    @Test
    fun `a pick that can't be stored loses its mark and says so`() = runTest {
        val fakes = OnboardingFakes(OnboardingStep.THEMES, Picks())
        val viewModel = fakes.viewModel()
        val effects = effectsOf(viewModel)
        fakes.tastes.failsWrites = true

        viewModel.onIntent(OnboardingIntent.Toggle(music))

        assertEquals(Picks(), viewModel.state.value.picks)
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowSaveFailure), effects)
    }

    @Test
    fun `a removed pick that can't be stored returns to its old place`() = runTest {
        val picks = Picks(listOf(music, travel, minimal))
        val fakes = OnboardingFakes(OnboardingStep.THEMES, picks)
        val viewModel = fakes.viewModel()
        fakes.tastes.failsWrites = true

        viewModel.onIntent(OnboardingIntent.Toggle(music))

        assertEquals(picks, viewModel.state.value.picks)
    }

    @Test
    fun `sliders that can't be stored go back and say so`() = runTest {
        val fakes = OnboardingFakes(OnboardingStep.FEEL, onePickOfEach)
        val viewModel = fakes.viewModel()
        val effects = effectsOf(viewModel)
        fakes.settings.failsWrites = true

        viewModel.onIntent(OnboardingIntent.ShowFeel(Feel(energy = 1f)))
        viewModel.onIntent(OnboardingIntent.KeepFeel)

        assertEquals(Feel(), viewModel.state.value.feel)
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowSaveFailure), effects)
    }

    @Test
    fun `of two quick taps one below the maximum only the first counts`() = runTest {
        val fourThemes = List(4) { Tag(TagKind.THEME, "theme $it") }
        val fakes = OnboardingFakes(OnboardingStep.THEMES, Picks(fourThemes))
        val viewModel = fakes.viewModel()

        viewModel.onIntent(OnboardingIntent.Toggle(music))
        viewModel.onIntent(OnboardingIntent.Toggle(travel))

        assertEquals(Picks(fourThemes + music), viewModel.state.value.picks)
        assertEquals(Picks(fourThemes + music), fakes.tastes.picks())
    }

    @Test
    fun `quick taps are stored in their order while the marks show at once`() = runTest {
        val fakes = OnboardingFakes(OnboardingStep.THEMES)
        val storing = CompletableDeferred<Unit>()
        val slowTastes = object : TasteRepository by fakes.tastes {
            override suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult {
                if (tag == music) storing.await()
                return fakes.tastes.setPicked(tag, isPicked)
            }
        }
        val viewModel = fakes.viewModel(slowTastes)

        viewModel.onIntent(OnboardingIntent.Toggle(music))
        viewModel.onIntent(OnboardingIntent.Toggle(travel))
        assertEquals(Picks(listOf(music, travel)), viewModel.state.value.picks)
        assertEquals(Picks(), fakes.tastes.picks())

        storing.complete(Unit)
        assertEquals(Picks(listOf(music, travel)), fakes.tastes.picks())
    }

    @Test
    fun `a tap on an option of a step that is already gone changes nothing`() = runTest {
        val fakes = OnboardingFakes(OnboardingStep.STYLES, Picks(listOf(music)))
        val viewModel = fakes.viewModel()

        viewModel.onIntent(OnboardingIntent.Toggle(travel))

        assertTrue(viewModel.state.value.picks == Picks(listOf(music)))
    }
}
