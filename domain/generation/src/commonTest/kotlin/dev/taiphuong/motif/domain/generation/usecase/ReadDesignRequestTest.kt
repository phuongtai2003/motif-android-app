package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.ReadRequestResult
import dev.taiphuong.motif.domain.generation.model.benchmarkCases
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class ReadDesignRequestTest {
    private val engine = FakeModelEngine()
    private val models = FakeModelRepository()

    private fun TestScope.session() = ModelSession(engine, models, backgroundScope)

    private suspend fun TestScope.sort(canArrange: Boolean = false, text: String = "a card for a trip") =
        ReadDesignRequest(session(), FakeTemplateRepository())(text, canArrange)

    @Test
    fun `a good reply gives its wishes after one call`() = runTest {
        val reply = """{"component":"card","theme":"travel","styles":["brutalist"],"tone":"warm"}"""
        engine.queueReplies(EngineReply.Text(reply, stats = null))

        val result = sort()

        val wishes = DesignWishes(ComponentType.CARD, "travel", listOf("brutalist"), "warm")
        assertEquals(ReadRequestResult.Read(wishes), result)
        assertEquals(1, engine.prompts.size)
    }

    @Test
    fun `a broken reply gives empty wishes after one call`() = runTest {
        engine.queueReplies(EngineReply.Text("Sure! Here you go:", stats = null))

        assertEquals(ReadRequestResult.Read(DesignWishes()), sort())
        assertEquals(1, engine.prompts.size)
    }

    @Test
    fun `a request without a known type is a screen for a model that arranges and stays open for another`() = runTest {
        listOf("none", "carousel").forEach { component ->
            listOf(true to ComponentType.SCREEN, false to null).forEach { (canArrange, expected) ->
                engine.queueReplies(EngineReply.Text("""{"component":"$component","theme":"travel"}""", stats = null))

                assertEquals(ReadRequestResult.Read(DesignWishes(expected, theme = "travel")), sort(canArrange))
            }
        }
    }

    @Test
    fun `a named type stays for a model that arranges`() = runTest {
        engine.queueReplies(EngineReply.Text("""{"component":"list"}""", stats = null))

        val result = sort(canArrange = true, "a checklist for moving house")

        assertEquals(ReadRequestResult.Read(DesignWishes(ComponentType.LIST)), result)
    }

    @Test
    fun `a type that the request does not name is a screen for a model that arranges and stays for another`() =
        runTest {
            listOf(true to ComponentType.SCREEN, false to ComponentType.LIST).forEach { (canArrange, expected) ->
                engine.queueReplies(EngineReply.Text("""{"component":"list"}""", stats = null))

                val result = sort(canArrange, "the score of a darts game between friends")

                assertEquals(ReadRequestResult.Read(DesignWishes(expected)), result)
            }
        }

    @Test
    fun `sorting asks without a seed`() = runTest {
        sort()

        assertEquals<List<Int?>>(listOf(null), engine.seeds)
    }

    @Test
    fun `a failed load gives its reason`() = runTest {
        engine.loadResult = EngineLoadResult.Failed(FailureReason.OUT_OF_MEMORY, "no memory")

        assertEquals(ReadRequestResult.Failed(FailureReason.OUT_OF_MEMORY), sort())
    }

    @Test
    fun `a failed reply gives its reason`() = runTest {
        engine.queueReplies(EngineReply.Failed(FailureReason.UNKNOWN, "broken"))

        assertEquals(ReadRequestResult.Failed(FailureReason.UNKNOWN), sort())
    }

    @Test
    fun `no model gives the reason that it is missing`() = runTest {
        models.readyModels = emptyList()

        assertEquals(ReadRequestResult.Failed(FailureReason.MODEL_MISSING), sort())
    }

    @Test
    fun `sorting and then making a design loads the model once`() = runTest {
        val session = session()

        ReadDesignRequest(session, FakeTemplateRepository())("a card for a trip")
        val design = GenerateRecipe(session)(benchmarkCases.first(), listOf(musicCard03), seed = 7)

        assertIs<GenerationResult.Success>(design)
        assertEquals(listOf("load", "reply", "reply"), engine.events)
    }

    @Test
    fun `the word widget forces a widget for both models and keeps the kind`() = runTest {
        listOf(true, false).forEach { canArrange ->
            engine.queueReplies(EngineReply.Text("""{"component":"clock widget"}""", stats = null))
            assertEquals(
                ReadRequestResult.Read(DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)),
                sort(canArrange, "a clock widget"),
            )

            engine.queueReplies(EngineReply.Text("""{"component":"card"}""", stats = null))
            assertEquals(
                ReadRequestResult.Read(DesignWishes(ComponentType.WIDGET)),
                sort(canArrange, "a battery widget"),
            )
        }
    }

    @Test
    fun `widgets and home screen keep the model answer for both models`() = runTest {
        listOf(true, false).forEach { canArrange ->
            engine.queueReplies(EngineReply.Text("""{"component":"clock widget"}""", stats = null))
            assertEquals(
                ReadRequestResult.Read(DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)),
                sort(canArrange, "a clock for my home screen"),
            )

            engine.queueReplies(EngineReply.Text("""{"component":"screen"}""", stats = null))
            assertEquals(
                ReadRequestResult.Read(DesignWishes(ComponentType.SCREEN)),
                sort(canArrange, "home screen of a banking app"),
            )
        }
    }

    @Test
    fun `without the three widget names a widget reply becomes screen or open`() = runTest {
        listOf(true to ComponentType.SCREEN, false to null).forEach { (canArrange, expected) ->
            engine.queueReplies(EngineReply.Text("""{"component":"clock widget"}""", stats = null))

            assertEquals(
                ReadRequestResult.Read(DesignWishes(expected)),
                sort(canArrange, "a clock in pastel pink"),
            )
        }
    }
}
