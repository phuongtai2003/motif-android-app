package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.blocks.toLines
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.model.FillStep
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private const val SEED = 7
private const val REPLY_FOR_EVERY_TYPE = """
name: Another name
title: Written now
art: 🌊
item: ☕ | Coffee
bars: 1 2 3
input: Your name
switch: Light | on
nav: Day | Week
loader: Boiling
days: May | 3
button: Go
"""
private val unusable = EngineReply.Text("nope", stats = null)

class FillFeedPageArrangedTest {
    private val templates = listOf(musicCard03, ctaButton01)
    private val templateRepository =
        FakeTemplateRepository(templates, presets = variedPresets, readyMade = sampleReadyMade)
    private val engine = FakeModelEngine(defaultReply = EngineReply.Text(REPLY_FOR_EVERY_TYPE, stats = null))
    private val phoneCondition = FakePhoneCondition()
    private val designs = FakeDesignRepository(templates = templates)

    @Test
    fun `all 20 designs have the name and tags and colors of the plan and only widgets its blocks`() = runTest {
        val seed = (0 until 100).first { seed -> plannedPage(type = null, seed).all { it.blocks != null } }
        val planned = plannedPage(type = null, seed)

        val steps = fillFeedPage()(type = null, Random(seed)).toList()

        assertEquals(FillStep.Stored(20), steps.last())
        assertEquals(18, designs.addedSources.count { it == DesignSource.FEED })
        designs.addedPages.flatten().zip(planned).forEach { (stored, plan) ->
            assertEquals(plan.copy(blocks = null), stored.copy(blocks = null))
            assertEquals(plan.blocks?.type, stored.blocks?.type)
            assertEquals(plan.blocks?.type == ComponentType.WIDGET, stored.blocks == plan.blocks, plan.title)
        }
    }

    @Test
    fun `a page of widgets is stored in one write without the model also while the phone rests`() = runTest {
        phoneCondition.reason = RestReason.BATTERY_SAVER

        val steps = fillFeedPage()(ComponentType.WIDGET, Random(SEED)).toList()

        assertEquals(listOf<FillStep>(FillStep.Stored(20)), steps)
        assertEquals(listOf(plannedPage(ComponentType.WIDGET)), designs.addedPages)
        assertEquals(listOf(DesignSource.SHUFFLE), designs.addedSources)
        assertEquals(emptyList(), engine.prompts)
    }

    @Test
    fun `a place is asked for the subject of its ready-made design and gets the blocks of the reply`() = runTest {
        val planned = plannedPage(ComponentType.CHART).first()

        fillFeedPage()(ComponentType.CHART, Random(SEED)).toList()

        assertContains(engine.prompts.first(), "Design one chart: ${planned.title}\n")
        assertEquals(listOf("title: Written now", "bars: 1 2 3"), storedPage().first().blocks?.toLines())
        assertEquals(storedPage().first().blocks?.kinds, storedPage().first().blocks?.looks?.keys)
    }

    @Test
    fun `a template among the ready-made designs is filled as before`() = runTest {
        val seed = (0 until 100).first { seed -> plannedPage(type = null, seed).any { it.blocks == null } }
        val place = plannedPage(type = null, seed).indexOfFirst { it.blocks == null }
        val answering = object : ModelEngine by engine {
            override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?) =
                if ("What is on a phone" in prompt || "You are a designer" in prompt) {
                    engine.reply(prompt, seed, maxOutputTokens, jsonSchema)
                } else {
                    EngineReply.Text(replyForATemplate(), stats = null)
                }
        }

        fillFeedPage(answering)(type = null, Random(seed)).toList()

        assertEquals("Written by the model", designs.addedPages.flatten()[place].title)
        assertEquals(18, designs.addedSources.count { it == DesignSource.FEED })
    }

    @Test
    fun `after two replies that can't be used the ready-made design takes the place`() = runTest {
        val planned = plannedPage(ComponentType.CHART)
        engine.queueReplies(unusable, unusable)

        val steps = fillFeedPage()(ComponentType.CHART, Random(SEED)).toList()

        assertEquals(List(20) { FillStep.Stored(it + 1) }, steps)
        assertEquals(planned.first(), storedPage().first())
        assertEquals(listOf(DesignSource.SHUFFLE) + List(19) { DesignSource.FEED }, designs.addedSources)
    }

    @Test
    fun `battery saver that goes on after 5 designs has the other 15 mixed in one write`() = runTest {
        val planned = plannedPage(type = null)
        val steps = mutableListOf<FillStep>()

        fillFeedPage()(type = null, Random(SEED)).collect { step ->
            steps += step
            if (steps.size == 5) phoneCondition.reason = RestReason.BATTERY_SAVER
        }

        val stored = List(5) { FillStep.Stored(it + 1) }
        assertEquals<List<FillStep>>(stored + FillStep.Stored(20, RestReason.BATTERY_SAVER), steps)
        assertEquals(planned.drop(5), designs.addedPages.last())
        assertEquals(List(5) { DesignSource.FEED } + DesignSource.SHUFFLE, designs.addedSources)
    }

    @Test
    fun `a small model that is picked after 5 designs gets the other 15 ready-made ones in one write`() = runTest {
        val planned = plannedPage(ComponentType.CHART)
        val bothModels = listOf(arrangingModel, smallModel)
        val models = FakeModelRepository(bothModels, allModels = bothModels)
        val steps = mutableListOf<FillStep>()

        fillFeedPage(models = models)(ComponentType.CHART, Random(SEED)).collect { step ->
            steps += step
            if (steps.size == 5) models.pick(smallModel.id)
        }

        assertEquals<List<FillStep>>(List(5) { FillStep.Stored(it + 1) } + FillStep.Stored(20), steps)
        assertEquals(5, engine.prompts.size)
        assertEquals(planned.drop(5), designs.addedPages.last())
        assertEquals(DesignSource.SHUFFLE, designs.addedSources.last())
    }

    @Test
    fun `a model that fails ends the page with its reason and keeps the designs before it`() = runTest {
        val reply = EngineReply.Text(REPLY_FOR_EVERY_TYPE, stats = null)
        engine.queueReplies(reply, reply, EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))

        val steps = fillFeedPage()(ComponentType.CHART, Random(SEED)).toList()

        val stored = List(2) { FillStep.Stored(it + 1) }
        assertEquals(stored + FillStep.ModelFailed(FailureReason.OUT_OF_MEMORY), steps)
        assertEquals(2, designs.addedPages.size)
    }

    @Test
    fun `a cancel during a reply stops the model and stores nothing`() = runTest {
        val replyStarted = CompletableDeferred<Unit>()
        val replyStopped = CompletableDeferred<Unit>()
        val endless = object : ModelEngine by engine {
            override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?) = try {
                replyStarted.complete(Unit)
                awaitCancellation()
            } finally {
                replyStopped.complete(Unit)
            }
        }
        val page = launch { fillFeedPage(endless)(ComponentType.CHART, Random(SEED)).collect {} }
        replyStarted.await()

        page.cancelAndJoin()

        assertTrue(replyStopped.isCompleted)
        assertEquals(emptyList(), designs.addedPages)
    }

    @Test
    fun `a quick mix during a reply brings no subject of the page twice`() = runTest {
        val planned = plannedPage(ComponentType.CHART)
        val quickMix = listOf(planned[0], planned[5])
        val mixing = object : ModelEngine by engine {
            override suspend fun reply(
                prompt: String,
                seed: Int?,
                maxOutputTokens: Int,
                jsonSchema: String?,
            ): EngineReply {
                if (engine.prompts.isEmpty()) designs.addToFeed(quickMix, DesignSource.SHUFFLE)
                return engine.reply(prompt, seed, maxOutputTokens, jsonSchema)
            }
        }

        val steps = fillFeedPage(mixing)(ComponentType.CHART, Random(SEED)).toList()

        assertEquals(List(20) { FillStep.Stored(it + 1) }, steps)
        assertEquals(21, engine.prompts.size)
        val subjects = designs.addedPages.flatten().map { it.title }
        assertEquals(subjects.distinct(), subjects)
    }

    @Test
    fun `a night stores designs of the night and ends without a mix when the phone has to rest`() = runTest {
        val steps = mutableListOf<FillStep>()

        fillFeedPage()(type = null, Random(SEED), count = 7, RequestedBy.NIGHT).collect { step ->
            steps += step
            if (steps.size == 3) phoneCondition.reason = RestReason.BATTERY_SAVER
        }

        assertEquals<List<FillStep>>(List(3) { FillStep.Stored(it + 1) }, steps)
        assertEquals(List(3) { DesignSource.DAILY }, designs.addedSources)
    }

    private fun TestScope.fillFeedPage(
        modelEngine: ModelEngine = engine,
        models: FakeModelRepository = FakeModelRepository(listOf(arrangingModel), allModels = listOf(arrangingModel)),
    ): FillFeedPage {
        val session = ModelSession(modelEngine, models, backgroundScope)
        val readTastes = ReadTastes(FakeTasteRepository(), FakeTasteSettingsRepository())
        return FillFeedPage(
            PlanFeedPage(designs, templateRepository, readTastes),
            templateRepository,
            designs,
            GenerateRecipe(session),
            phoneCondition,
            models,
            ArrangeDesign(session, templateRepository),
        )
    }

    private fun replyForATemplate(): String {
        val texts = templates.flatMap { it.slots.keys }.distinct().joinToString { "\"$it\":\"New\"" }
        val colors = listOf("bg", "surface", "primary", "accent").joinToString { "\"$it\":\"#0E2A33\"" }
        return """{"name":"Written by the model",$texts,$colors,"text":"#FFFFFF","tags":["calm"]}"""
    }

    private fun plannedPage(type: ComponentType?, seed: Int = SEED): List<Recipe> {
        val material = DesignMaterial(templates, variedPresets, sampleThemeTexts, sampleReadyMade)
        return planPage(material, PageWish(type, Tastes(), newestFirst = emptyList()), Random(seed))
    }

    private fun storedPage(): List<Recipe> = designs.addedPages.map { it.single() }
}
