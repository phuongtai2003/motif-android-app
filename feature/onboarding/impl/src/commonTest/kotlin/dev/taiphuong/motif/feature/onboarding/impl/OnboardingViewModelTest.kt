package dev.taiphuong.motif.feature.onboarding.impl

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val tastes = FakeTasteRepository()
    private val settings = FakeTasteSettingsRepository()
    private val models = FakeModelRepository(readyModels = emptyList())

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `Continue goes through the steps in their order and Back returns with every pick`() = runTest {
        val viewModel = viewModel()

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
        val viewModel = viewModel()
        viewModel.onIntent(OnboardingIntent.Start)

        assertFalse(viewModel.state.value.canContinue)
        viewModel.onIntent(OnboardingIntent.Continue)

        assertEquals(OnboardingStep.THEMES, viewModel.state.value.step)
    }

    @Test
    fun `after a restart the same step and picks and sliders show`() = runTest {
        val before = viewModel()
        before.onIntent(OnboardingIntent.Start)
        before.onIntent(OnboardingIntent.Toggle(travel))
        before.onIntent(OnboardingIntent.Toggle(music))
        before.onIntent(OnboardingIntent.Continue)
        settings.setFeel(Feel(energy = 0.2f))

        val after = viewModel().state.value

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
            val viewModel = viewModel(
                FakeTasteRepository(picks = Picks(picks)),
                FakeTasteSettingsRepository(OnboardingStep.YOUR_TASTE),
            )

            assertEquals(step, viewModel.state.value.step)
        }
    }

    @Test
    fun `a pick changes the sample card and each style has a small one of its own`() = runTest {
        val viewModel = viewModelAt(OnboardingStep.STYLES, Picks(listOf(music)))
        val sampleBefore = viewModel.state.value.sample

        viewModel.onIntent(OnboardingIntent.Toggle(playful))

        val state = viewModel.state.value
        assertNotEquals(sampleBefore, state.sample)
        assertEquals(state.sample, state.styleSamples[playful.name])
        assertEquals(state.options.styles, state.styleSamples.keys.toList())
        assertEquals(state.styleSamples.size, state.styleSamples.values.toSet().size)
    }

    @Test
    fun `a moved slider shows on the sample card at once and is stored when the finger is lifted`() = runTest {
        val viewModel = viewModelAt(OnboardingStep.FEEL, onePickOfEach)

        viewModel.onIntent(OnboardingIntent.ShowFeel(Feel(sharpness = 1f)))
        assertEquals(TokenValue.Number(4), viewModel.state.value.sample?.tokens?.get("radius"))
        assertEquals(Feel(), settings.feel())

        viewModel.onIntent(OnboardingIntent.KeepFeel)
        assertEquals(Feel(sharpness = 1f), settings.feel())
    }

    @Test
    fun `Skip leaves nothing picked and ends onboarding without a wish for a fresh Feed`() = runTest {
        val tastes = FakeTasteRepository(picks = onePickOfEach)
        settings.setFeel(Feel(energy = 1f))
        settings.setWantsFreshFeed(true)
        val viewModel = viewModel(tastes)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(OnboardingIntent.SkipAll)

        assertEquals(Picks(), tastes.picks())
        assertEquals(Feel(), settings.feel())
        assertFalse(settings.wantsFreshFeed())
        assertEquals(OnboardingStep.DONE, settings.observeStep().first())
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowChooseModel), effects)
    }

    @Test
    fun `Skip shows Feed when the question for a model was answered`() = runTest {
        models.answerModelChoice()
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)

        viewModel.onIntent(OnboardingIntent.SkipAll)

        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowFeed), effects)
    }

    @Test
    fun `a Skip that can't be stored stays on Welcome and says so and works later`() = runTest {
        val viewModel = viewModel()
        val effects = effectsOf(viewModel)
        settings.failsWrites = true

        viewModel.onIntent(OnboardingIntent.SkipAll)

        assertEquals(OnboardingStep.WELCOME, viewModel.state.value.step)
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowSaveFailure), effects)

        settings.failsWrites = false
        viewModel.onIntent(OnboardingIntent.SkipAll)
        assertEquals(OnboardingEffect.ShowChooseModel, effects.last())
    }

    @Test
    fun `an app that was closed after the last tap leaves onboarding at once`() = runTest {
        settings.setStep(OnboardingStep.DONE)

        val effects = effectsOf(viewModel())

        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowChooseModel), effects)
    }

    @Test
    fun `a pick that can't be stored loses its mark and says so`() = runTest {
        val viewModel = viewModelAt(OnboardingStep.THEMES, Picks())
        val effects = effectsOf(viewModel)
        tastes.failsWrites = true

        viewModel.onIntent(OnboardingIntent.Toggle(music))

        assertEquals(Picks(), viewModel.state.value.picks)
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowSaveFailure), effects)
    }

    @Test
    fun `a removed pick that can't be stored returns to its old place`() = runTest {
        val picks = Picks(listOf(music, travel, minimal))
        val tastes = FakeTasteRepository(picks = picks)
        val viewModel = viewModel(tastes, FakeTasteSettingsRepository(OnboardingStep.THEMES))
        tastes.failsWrites = true

        viewModel.onIntent(OnboardingIntent.Toggle(music))

        assertEquals(picks, viewModel.state.value.picks)
    }

    @Test
    fun `sliders that can't be stored go back and say so`() = runTest {
        val viewModel = viewModelAt(OnboardingStep.FEEL, onePickOfEach)
        val effects = effectsOf(viewModel)
        settings.failsWrites = true

        viewModel.onIntent(OnboardingIntent.ShowFeel(Feel(energy = 1f)))
        viewModel.onIntent(OnboardingIntent.KeepFeel)

        assertEquals(Feel(), viewModel.state.value.feel)
        assertEquals(listOf<OnboardingEffect>(OnboardingEffect.ShowSaveFailure), effects)
    }

    @Test
    fun `of two quick taps one below the maximum only the first counts`() = runTest {
        val fourThemes = List(4) { Tag(TagKind.THEME, "theme $it") }
        val viewModel = viewModelAt(OnboardingStep.THEMES, Picks(fourThemes))

        viewModel.onIntent(OnboardingIntent.Toggle(music))
        viewModel.onIntent(OnboardingIntent.Toggle(travel))

        assertEquals(Picks(fourThemes + music), viewModel.state.value.picks)
        assertEquals(Picks(fourThemes + music), tastes.picks())
    }

    @Test
    fun `quick taps are stored in their order while the marks show at once`() = runTest {
        val storing = CompletableDeferred<Unit>()
        val slowTastes = object : TasteRepository by tastes {
            override suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult {
                if (tag == music) storing.await()
                return tastes.setPicked(tag, isPicked)
            }
        }
        val viewModel = viewModel(slowTastes, FakeTasteSettingsRepository(OnboardingStep.THEMES))

        viewModel.onIntent(OnboardingIntent.Toggle(music))
        viewModel.onIntent(OnboardingIntent.Toggle(travel))
        assertEquals(Picks(listOf(music, travel)), viewModel.state.value.picks)
        assertEquals(Picks(), tastes.picks())

        storing.complete(Unit)
        assertEquals(Picks(listOf(music, travel)), tastes.picks())
    }

    @Test
    fun `a tap on an option of a step that is already gone changes nothing`() = runTest {
        val viewModel = viewModelAt(OnboardingStep.STYLES, Picks(listOf(music)))

        viewModel.onIntent(OnboardingIntent.Toggle(travel))

        assertTrue(viewModel.state.value.picks == Picks(listOf(music)))
    }

    private suspend fun viewModelAt(step: OnboardingStep, picks: Picks): OnboardingViewModel {
        picks.tags.forEach { tastes.setPicked(it, isPicked = true) }
        settings.setStep(step)
        return viewModel()
    }

    private fun viewModel(
        tasteRepository: TasteRepository = tastes,
        tasteSettings: FakeTasteSettingsRepository = settings,
    ) = OnboardingViewModel(tasteRepository, tasteSettings, variedTemplates(), IsModelChoicePending(models))

    private fun effectsOf(viewModel: OnboardingViewModel): List<OnboardingEffect> {
        val effects = mutableListOf<OnboardingEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        return effects
    }
}
