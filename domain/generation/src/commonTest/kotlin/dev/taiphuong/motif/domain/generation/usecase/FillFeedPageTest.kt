package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.model.FillStep
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest

private const val SEED = 7
private val FAR_APART_LEVELS = listOf("00", "80", "FF")

@OptIn(ExperimentalCoroutinesApi::class)
class FillFeedPageTest {
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val engine = FakeModelEngine()
    private val tastes = FakeTasteRepository()
    private val phoneCondition = FakePhoneCondition()
    private var designs = FakeDesignRepository(templates = templates)

    @Test
    fun `a page of all types has 20 designs with the words of the model and the planned sizes`() = runTest {
        val planned = plannedPage(type = null)
        queueGoodReplies(1..20)

        val steps = fill()

        assertEquals(List(20) { FillStep.Stored(it + 1) }, steps)
        assertEquals(List(20) { DesignSource.FEED }, designs.addedSources)
        storedPage().forEachIndexed { index, recipe ->
            val plan = planned[index]
            val number = index + 1
            assertEquals("Design $number", recipe.title)
            assertEquals(plan.slots.keys.associateWith { "Text $number" }, recipe.slots)
            assertEquals(TokenValue.Color(color(number)), recipe.tokens["bg"])
            assertEquals(plan.template, recipe.template)
            assertEquals(plan.tags, recipe.tags)
            assertEquals(plan.sizes(), recipe.sizes())
        }
    }

    @Test
    fun `a page of one type has only that type and each design is stored before the next request`() = runTest {
        queueGoodReplies(1..20)
        val requestsAndPagesAtEachStep = mutableListOf<Pair<Int, Int>>()

        fillFeedPage()(ComponentType.BUTTON, Random(SEED)).collect {
            requestsAndPagesAtEachStep += engine.prompts.size to designs.addedPages.size
        }

        assertEquals(List(20) { it + 1 to it + 1 }, requestsAndPagesAtEachStep)
        assertEquals(List(20) { ctaButton01.id }, storedPage().map { it.template })
    }

    @Test
    fun `each request has the planned look and the names of the page so far`() = runTest {
        val planned = plannedPage(type = null)
        queueGoodReplies(1..20)

        fill()

        val (theme, style, tone) = planned[2].tags
        assertTrue("about $theme, style $style, colors $tone" in engine.prompts[2])
        assertTrue("Do not reuse these names: \"Design 1\", \"Design 2\"\n" in engine.prompts[2])
    }

    @Test
    fun `a name that another design of the page has is asked again`() = runTest {
        val nameOfSixth = plannedPage(type = null)[5].title
        engine.queueReplies(reply(1, name = nameOfSixth.uppercase()))
        queueGoodReplies(1..20)

        fill()

        assertEquals(21, engine.prompts.size)
        assertTrue("is already used" in engine.prompts[1])
        assertEquals("Design 1", storedPage().first().title)
    }

    @Test
    fun `a design like the 30th newest of Feed is asked again and one like the 31st is taken`() = runTest {
        storeInFeed(31)
        engine.queueReplies(reply(1, colors = storedColor(2)), reply(1, colors = storedColor(1)))
        queueGoodReplies(2..20)

        fill(listOf(musicCard03))

        assertEquals(21, engine.prompts.size)
        assertTrue("almost the same" in engine.prompts[1])
        assertEquals(TokenValue.Color(storedColor(1)), storedPage().first().tokens["bg"])
    }

    @Test
    fun `a design like the one that was just stored is asked again`() = runTest {
        engine.queueReplies(reply(1), reply(2, colors = color(1)))
        queueGoodReplies(2..20)

        fill(listOf(musicCard03))

        assertEquals(21, engine.prompts.size)
        assertTrue("almost the same" in engine.prompts[2])
    }

    @Test
    fun `after two bad replies the planned design takes the place and the page still has 20`() = runTest {
        val planned = plannedPage(type = null)
        engine.queueReplies(EngineReply.Text("nope", null), EngineReply.Text("nope", null))
        queueGoodReplies(2..20)

        val steps = fill()

        assertEquals(List(20) { FillStep.Stored(it + 1) }, steps)
        assertEquals(planned.first(), storedPage().first())
        assertEquals(listOf(DesignSource.SHUFFLE) + List(19) { DesignSource.FEED }, designs.addedSources)
    }

    @Test
    fun `a model failure ends the page with its reason and keeps the designs before it`() = runTest {
        queueGoodReplies(1..3)
        engine.queueReplies(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))

        val steps = fill()

        val stored = List(3) { FillStep.Stored(it + 1) }
        assertEquals(stored + FillStep.ModelFailed(FailureReason.OUT_OF_MEMORY), steps)
        assertEquals(3, designs.addedPages.size)
        assertEquals(4, engine.prompts.size)
    }

    @Test
    fun `a design that can't be written ends the page`() = runTest {
        designs.failsWrites = true

        assertEquals(listOf<FillStep>(FillStep.NotStored), fill())
        assertEquals(1, engine.prompts.size)
    }

    @Test
    fun `tastes that can't be read end the page before the model is asked`() = runTest {
        tastes.failsReads = true

        assertEquals(listOf<FillStep>(FillStep.NotStored), fill())
        assertEquals(emptyList(), engine.events)
    }

    @Test
    fun `newest designs that can't be read end the page before the model is asked`() = runTest {
        val unreadable = object : DesignRepository by designs {
            override suspend fun newestOfFeed(count: Int): List<Design>? = null
        }

        val steps = fillFeedPage(repository = unreadable)(type = null).toList()

        assertEquals(listOf<FillStep>(FillStep.NotStored), steps)
        assertEquals(emptyList(), engine.events)
    }

    @Test
    fun `with battery saver on the whole page is mixed in one write without the model`() = runTest {
        val planned = plannedPage(type = null)
        phoneCondition.reason = RestReason.BATTERY_SAVER

        val steps = fill()

        assertEquals(listOf<FillStep>(FillStep.Stored(20, RestReason.BATTERY_SAVER)), steps)
        assertEquals(listOf(planned), designs.addedPages)
        assertEquals(listOf(DesignSource.SHUFFLE), designs.addedSources)
        assertEquals(emptyList(), engine.events)
    }

    @Test
    fun `battery saver that goes on after 5 designs has the other 15 mixed in one write`() = runTest {
        val planned = plannedPage(type = null)
        queueGoodReplies(1..5)
        val steps = mutableListOf<FillStep>()

        fillFeedPage()(type = null, Random(SEED)).collect { step ->
            steps += step
            if (steps.size == 5) phoneCondition.reason = RestReason.BATTERY_SAVER
        }

        val stored = List(5) { FillStep.Stored(it + 1) }
        assertEquals<List<FillStep>>(stored + FillStep.Stored(20, RestReason.BATTERY_SAVER), steps)
        assertEquals(planned.drop(5), designs.addedPages.last())
        assertEquals(List(5) { DesignSource.FEED } + DesignSource.SHUFFLE, designs.addedSources)
        assertEquals(5, engine.prompts.size)
    }

    @Test
    fun `on a mixed page the model writes the 3 templates and all 20 are stored in the order of the page`() = runTest {
        val planned = mixedPage(type = null)
        queueGoodReplies(1..3)

        val steps = fillMixed(type = null)

        assertEquals(3, engine.prompts.size)
        assertEquals(FillStep.Stored(20), steps.last())
        val stored = designs.addedPages.flatten()
        assertEquals(planned.map { it.tags }, stored.map { it.tags })
        assertEquals(planned.filter { it.blocks != null }, stored.filter { it.blocks != null })
        assertEquals((1..3).map { "Design $it" }, stored.filter { it.blocks == null }.map { it.title })
    }

    @Test
    fun `a page of charts is stored at once without the model`() = runTest {
        val steps = fillMixed(ComponentType.CHART)

        assertEquals(listOf<FillStep>(FillStep.Stored(20)), steps)
        assertEquals(listOf(mixedPage(ComponentType.CHART)), designs.addedPages)
        assertEquals(emptyList(), engine.events)
    }

    @Test
    fun `with battery saver on the designs before the first card are stored and the rest is mixed in one write`() =
        runTest {
            val planned = mixedPage(type = null)
            val firstTemplate = planned.indexOfFirst { it.blocks == null }
            phoneCondition.reason = RestReason.BATTERY_SAVER

            val steps = fillMixed(type = null)

            assertTrue(firstTemplate > 0, "The page starts with a template.")
            assertEquals(listOf(planned.take(firstTemplate), planned.drop(firstTemplate)), designs.addedPages)
            assertEquals(
                listOf<FillStep>(FillStep.Stored(firstTemplate), FillStep.Stored(20, RestReason.BATTERY_SAVER)),
                steps,
            )
            assertEquals(emptyList(), engine.events)
        }

    @Test
    fun `a model that fails at the second template keeps everything before it`() = runTest {
        val planned = mixedPage(type = null)
        val secondTemplate = planned.indices.filter { planned[it].blocks == null }[1]
        queueGoodReplies(1..1)
        engine.queueReplies(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))

        val steps = fillMixed(type = null)

        assertEquals(FillStep.ModelFailed(FailureReason.OUT_OF_MEMORY), steps.last())
        assertEquals(planned.take(secondTemplate).map { it.tags }, designs.addedPages.flatten().map { it.tags })
    }

    @Test
    fun `a night of 7 has 7 designs of the night also in the place with two bad replies`() = runTest {
        val planned = plannedPage(type = null)
        engine.queueReplies(EngineReply.Text("nope", null), EngineReply.Text("nope", null))
        queueGoodReplies(2..7)

        val steps = fillNight(count = 7).toList()

        assertEquals(List(7) { FillStep.Stored(it + 1) }, steps)
        assertEquals(List(7) { DesignSource.DAILY }, designs.addedSources)
        assertEquals(planned.first(), storedPage().first())
        assertEquals((2..7).map { "Design $it" }, storedPage().drop(1).map { it.title })
        assertEquals(8, engine.prompts.size)
    }

    @Test
    fun `a night ends without a mix or another request when the phone has to rest`() = runTest {
        queueGoodReplies(1..3)
        val steps = mutableListOf<FillStep>()

        fillNight(count = 7).collect { step ->
            steps += step
            if (steps.size == 3) phoneCondition.reason = RestReason.BATTERY_SAVER
        }

        assertEquals<List<FillStep>>(List(3) { FillStep.Stored(it + 1) }, steps)
        assertEquals(List(3) { DesignSource.DAILY }, designs.addedSources)
        assertEquals(3, engine.prompts.size)
    }

    @Test
    fun `a mixed rest that can't be written ends the page`() = runTest {
        phoneCondition.reason = RestReason.BATTERY_SAVER
        designs.failsWrites = true

        assertEquals(listOf<FillStep>(FillStep.NotStored), fill())
    }

    @Test
    fun `a page that is left waits with its second try and goes on to 20 after the return`() = runTest {
        engine.queueReplies(EngineReply.Text("nope", null))
        queueGoodReplies(1..20)
        engine.replyMillis = 1_000
        val replyStarted = CompletableDeferred<Unit>()
        val watchedEngine = object : ModelEngine by engine {
            override suspend fun reply(
                prompt: String,
                seed: Int?,
                maxOutputTokens: Int,
                jsonSchema: String?,
            ): EngineReply {
                replyStarted.complete(Unit)
                return engine.reply(prompt, seed, maxOutputTokens, jsonSchema)
            }
        }
        val session = ModelSession(watchedEngine, FakeModelRepository(), backgroundScope)
        val page = async { fillFeedPage(session = session)(type = null, Random(SEED)).toList() }
        replyStarted.await()

        session.leaveApp()
        advanceTimeBy(300.seconds)
        val promptsWhileAway = engine.prompts.size
        session.enterApp()

        assertEquals(20, page.await().size)
        assertEquals(1, promptsWhileAway)
        assertEquals(21, engine.prompts.size)
    }

    @Test
    fun `a cancel during a reply stops the model and stores nothing`() = runTest {
        val replyStarted = CompletableDeferred<Unit>()
        val replyStopped = CompletableDeferred<Unit>()
        val endlessEngine = object : ModelEngine by engine {
            override suspend fun reply(
                prompt: String,
                seed: Int?,
                maxOutputTokens: Int,
                jsonSchema: String?,
            ): EngineReply = try {
                replyStarted.complete(Unit)
                awaitCancellation()
            } finally {
                replyStopped.complete(Unit)
            }
        }
        val steps = mutableListOf<FillStep>()
        val page = launch { fillFeedPage(endlessEngine)(type = null).collect { steps += it } }
        replyStarted.await()

        page.cancelAndJoin()

        assertTrue(replyStopped.isCompleted)
        assertEquals(emptyList(), steps)
        assertEquals(emptyList(), designs.addedPages)
    }

    @Test
    fun `a cancel during a write lets the write end and asks for no other design`() = runTest {
        val writeStarted = CompletableDeferred<Unit>()
        designs.writeMillis = 1_000
        queueGoodReplies(1..1)
        val watched = object : DesignRepository by designs {
            override suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult {
                writeStarted.complete(Unit)
                return designs.addToFeed(recipes, source)
            }
        }
        val page = launch { fillFeedPage(repository = watched)(type = null).collect {} }
        writeStarted.await()

        page.cancelAndJoin()

        assertEquals(1, designs.addedPages.size)
        assertEquals(1, engine.prompts.size)
    }

    @Test
    fun `a quick mix while the model writes brings no subject that the page still brings`() = runTest {
        repeat(20) { seed ->
            designs = FakeDesignRepository(templates = templates)
            queueGoodReplies(1..4)
            val material = FakeTemplateRepository(templates, presets = variedPresets, readyMade = sampleReadyMade)
            val readTastes = ReadTastes(tastes, FakeTasteSettingsRepository())
            val addQuickMix = AddQuickMix(designs, PlanFeedPage(designs, material, readTastes))
            var isMixed = false

            fillFeedPage(readyMade = sampleReadyMade)(type = null, Random(seed)).collect {
                if (!isMixed) addQuickMix(type = null, Random(seed + 100))
                isMixed = true
            }

            val subjects = designs.addedPages.flatten().filter { it.blocks != null }.map { it.title }
            assertEquals(subjects.distinct(), subjects, "seed $seed")
        }
    }

    @Test
    fun `a quick mix before battery saver goes on brings no subject of the rest of the page`() = runTest {
        repeat(20) { seed ->
            designs = FakeDesignRepository(templates = templates)
            phoneCondition.reason = null
            queueGoodReplies(1..4)
            val material = FakeTemplateRepository(templates, presets = variedPresets, readyMade = sampleReadyMade)
            val readTastes = ReadTastes(tastes, FakeTasteSettingsRepository())
            val addQuickMix = AddQuickMix(designs, PlanFeedPage(designs, material, readTastes))

            fillFeedPage(readyMade = sampleReadyMade)(type = null, Random(seed)).collect {
                if (phoneCondition.reason == null) addQuickMix(type = null, Random(seed + 100))
                phoneCondition.reason = RestReason.BATTERY_SAVER
            }

            val subjects = designs.addedPages.flatten().filter { it.blocks != null }.map { it.title }
            assertEquals(subjects.distinct(), subjects, "seed $seed")
        }
    }

    private fun TestScope.fillFeedPage(
        modelEngine: ModelEngine = engine,
        repository: DesignRepository = designs,
        usedTemplates: List<TemplateManifest> = templates,
        models: ModelRepository = FakeModelRepository(),
        session: ModelSession = ModelSession(modelEngine, models, backgroundScope),
        readyMade: List<ReadyMade> = emptyList(),
    ): FillFeedPage {
        val templateRepository =
            FakeTemplateRepository(usedTemplates, presets = variedPresets, readyMade = readyMade)
        val readTastes = ReadTastes(tastes, FakeTasteSettingsRepository())
        return FillFeedPage(
            PlanFeedPage(repository, templateRepository, readTastes),
            templateRepository,
            repository,
            GenerateRecipe(session),
            phoneCondition,
            models,
            ArrangeDesign(session, templateRepository),
        )
    }

    private suspend fun TestScope.fill(usedTemplates: List<TemplateManifest> = templates): List<FillStep> =
        fillFeedPage(usedTemplates = usedTemplates)(type = null, Random(SEED)).toList()

    private suspend fun TestScope.fillMixed(type: ComponentType?): List<FillStep> =
        fillFeedPage(readyMade = sampleReadyMade)(type, Random(SEED)).toList()

    private fun TestScope.fillNight(count: Int): Flow<FillStep> =
        fillFeedPage()(type = null, Random(SEED), count, RequestedBy.NIGHT)

    private fun plannedPage(type: ComponentType?): List<Recipe> {
        val material = DesignMaterial(templates, variedPresets, sampleThemeTexts)
        return planPage(material, PageWish(type, Tastes(), newestFirst = emptyList()), Random(SEED))
    }

    private fun mixedPage(type: ComponentType?): List<Recipe> {
        val material = DesignMaterial(templates, variedPresets, sampleThemeTexts, sampleReadyMade)
        return planPage(material, PageWish(type, Tastes(), emptyList(), isForModel = true), Random(SEED))
    }

    private fun queueGoodReplies(numbers: IntRange) = numbers.forEach { engine.queueReplies(reply(it)) }

    private fun reply(number: Int, name: String = "Design $number", colors: String = color(number)): EngineReply {
        val texts = templates.flatMap { it.slots.keys }.distinct().joinToString { "\"$it\":\"Text $number\"" }
        val shapes = listOf("bg", "surface", "primary", "accent").joinToString { "\"$it\":\"$colors\"" }
        return EngineReply.Text("""{"name":"$name",$texts,$shapes,"text":"#FFFFFF","tags":["calm"]}""", stats = null)
    }

    private fun color(number: Int): String =
        "#" + FAR_APART_LEVELS[number % 3] + FAR_APART_LEVELS[number / 3 % 3] + FAR_APART_LEVELS[number / 9 % 3]

    private fun storedColor(age: Int): String = color(20 + minOf(age, 3))

    private fun storeInFeed(count: Int) {
        val oldestFirst = (1..count).map { age ->
            val design = sampleDesign(age.toLong(), title = "Old $age")
            val colors = listOf("bg", "surface", "primary").associateWith { TokenValue.Color(storedColor(age)) }
            design.copy(recipe = design.recipe.copy(tokens = colors))
        }
        designs = FakeDesignRepository(oldestFirst, templates)
    }

    private fun storedPage(): List<Recipe> = designs.addedPages.map { it.single() }

    private fun Recipe.sizes() = tokens.filterValues { it !is TokenValue.Color }
}
