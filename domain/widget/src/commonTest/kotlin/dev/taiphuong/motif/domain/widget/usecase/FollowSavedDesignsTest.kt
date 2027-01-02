package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.rule.designOn
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class FollowSavedDesignsTest {
    private val today = LocalDate(2027, 1, 2)
    private val area = WidgetArea(338, 160)
    private val place = PlaceId(1)
    private val designRepository = FakeDesignRepository()
    private val repository = FakeHomeWidgetRepository()
    private val homeScreen = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
    private val painter = FakeWidgetPainter()
    private val observeDesignsOfTheDay = ObserveDesignsOfTheDay(designRepository, FakeTemplateRepository())
    private val keepForecastsFresh = KeepForecastsFresh(homeScreen, repository, FakeWeatherService())
    private val keepWidgetsRight = KeepWidgetsRight(homeScreen, repository, painter, keepForecastsFresh) { today }
    private val followSavedDesigns = FollowSavedDesigns(observeDesignsOfTheDay, repository, keepWidgetsRight) { today }

    @Test
    fun `a saved design is the only one that is drawn and today's stays`() = runTest {
        saveDesigns(3, 2, 1)
        addToHomeScreen()
        followInBackground()

        saveDesigns(4, 3, 2, 1)
        runCurrent()

        assertEquals(listOf(PageKey("design 4")), paintedPages())
        assertEquals(DesignId(3), widget()?.designOn(today)?.id)
        assertEquals(pageKeys(1, 2, 3, 4), drawnPages())
    }

    @Test
    fun `removing the design of today shows the next one and deletes its picture`() = runTest {
        saveDesigns(3, 2, 1)
        addToHomeScreen()
        followInBackground()

        saveDesigns(2, 1)
        runCurrent()

        assertEquals(DesignId(2), widget()?.designOn(today)?.id)
        assertEquals(emptyList(), painter.painted)
        assertEquals(listOf(place), homeScreen.updated)
        assertEquals(pageKeys(1, 2), drawnPages())
    }

    @Test
    fun `without a copy nothing is drawn`() = runTest {
        followInBackground()

        saveDesigns(1)
        runCurrent()

        assertEquals(emptyList(), painter.painted)
        assertEquals(emptyList(), homeScreen.updated)
    }

    @Test
    fun `unchanged designs draw nothing`() = runTest {
        saveDesigns(2, 1)
        addToHomeScreen()

        followInBackground()

        assertEquals(emptyList(), painter.painted)
        assertEquals(emptyList(), homeScreen.updated)
    }

    @Test
    fun `after an empty list a design with an old number is drawn anew`() = runTest {
        saveDesigns(1)
        addToHomeScreen()
        followInBackground()

        saveDesigns()
        runCurrent()
        assertEquals(setOf(PageKey("none")), drawnPages())
        painter.painted.clear()

        saveDesigns(1)
        runCurrent()

        assertEquals(listOf(PageKey("design 1")), paintedPages())
        assertEquals(pageKeys(1), drawnPages())
    }

    @Test
    fun `a file that can not be written changes nothing and the next change is followed again`() = runTest {
        saveDesigns(1)
        addToHomeScreen()
        followInBackground()

        repository.canStore = false
        saveDesigns(2, 1)
        runCurrent()
        assertEquals(listOf(DesignId(1)), widget()?.designs?.map { it.id })

        repository.canStore = true
        saveDesigns(3, 2, 1)
        runCurrent()
        assertEquals(listOf(1L, 3L, 2L).map(::DesignId), widget()?.designs?.map { it.id })
    }

    @Test
    fun `the picture of a removed design is deleted when the widget is no longer on the home screen`() = runTest {
        saveDesigns(2, 1)
        addToHomeScreen()
        homeScreen.currentPlaces = emptyMap()
        followInBackground()

        saveDesigns(1)
        runCurrent()

        assertEquals(pageKeys(1), drawnPages())
    }

    @Test
    fun `an older run that is still drawing keeps the picture of a design saved meanwhile`() = runTest {
        saveDesigns(2, 1)
        addToHomeScreen()
        repository.deletePage(assertNotNull(widget()).id, area, PageKey("design 1"))
        val olderDrawing = CompletableDeferred<Unit>()
        painter.onPaint = { widget, area, day ->
            val key = keyOf(widget, day)
            if (key == PageKey("design 1")) olderDrawing.await()
            WidgetPage(area, key, emptyList(), byteArrayOf(1))
        }
        backgroundScope.launch { keepWidgetsRight() }
        followInBackground()

        saveDesigns(3)
        runCurrent()
        olderDrawing.complete(Unit)
        runCurrent()

        assertEquals(1, paintedPages().count { it == PageKey("design 3") })
        assertEquals(pageKeys(3), drawnPages())
    }

    @Test
    fun `a removal that could not be written is made by the next catch-up`() = runTest {
        saveDesigns(2, 1)
        addToHomeScreen()
        followInBackground()
        repository.canStore = false
        saveDesigns(1)
        runCurrent()
        repository.canStore = true

        followSavedDesigns.catchUp()

        assertEquals(listOf(DesignId(1)), widget()?.designs?.map { it.id })
        assertEquals(pageKeys(1), drawnPages())
    }

    @Test
    fun `an older catch-up never replaces what a newer one wrote`() = runTest {
        saveDesigns(1)
        addToHomeScreen()
        val olderWrite = CompletableDeferred<Unit>()
        val slowRepository = object : HomeWidgetRepository by repository {
            override suspend fun changeDesigns(widget: DesignOfTheDay): Boolean {
                if (widget.designs.size == 2) olderWrite.await()
                return repository.changeDesigns(widget)
            }
        }
        val follow = FollowSavedDesigns(observeDesignsOfTheDay, slowRepository, keepWidgetsRight) { today }

        saveDesigns(2, 1)
        backgroundScope.launch { follow.catchUp() }
        runCurrent()
        saveDesigns(3, 2, 1)
        backgroundScope.launch { follow.catchUp() }
        runCurrent()
        olderWrite.complete(Unit)
        runCurrent()

        assertEquals(setOf(1L, 2L, 3L).map(::DesignId).toSet(), widget()?.designs?.map { it.id }?.toSet())
    }

    @Test
    fun `forgetting the designs leaves an empty copy without pictures`() = runTest {
        saveDesigns(2, 1)
        addToHomeScreen()

        followSavedDesigns.forgetDesigns()

        assertEquals(emptyList(), widget()?.designs)
        assertEquals(emptySet(), drawnPages())
    }

    @Test
    fun `after forgetting a new design with an old number shows its own recipe`() = runTest {
        saveDesigns(1)
        addToHomeScreen()

        followSavedDesigns.forgetDesigns()
        val newDesign = sampleBlocks.first().recipe.copy(title = "Quiet Tide")
        designRepository.setDesigns(listOf(Design(DesignId(1), newDesign, isSaved = true)))
        followSavedDesigns.catchUp()

        assertEquals(listOf("Quiet Tide"), widget()?.designs?.map { it.recipe.title })
        assertEquals(pageKeys(1), drawnPages())
    }

    private fun saveDesigns(vararg newestFirst: Long) = designRepository.setDesigns(
        newestFirst.map { Design(DesignId(it), sampleBlocks.first().recipe, isSaved = true) },
    )

    private suspend fun addToHomeScreen() {
        val designs = observeDesignsOfTheDay().first()
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(designs, firstDay = today))
        repository.put(widget.id, place)
        keepWidgetsRight()
        painter.painted.clear()
        homeScreen.updated.clear()
    }

    private fun TestScope.followInBackground() {
        backgroundScope.launch { followSavedDesigns() }
        runCurrent()
    }

    private suspend fun widget(): DesignOfTheDay? =
        repository.widgets().filterIsInstance<DesignOfTheDay>().firstOrNull()

    private fun keyOf(widget: WidgetCopy, day: LocalDate): PageKey = widget.pageKeyOn(day, homeScreen.language)

    private fun paintedPages(): List<PageKey> = painter.painted.map { (widget, _, day) -> keyOf(widget, day) }

    private suspend fun drawnPages(): Set<PageKey> = repository.keysOf(assertNotNull(widget()).id, area)

    private fun pageKeys(vararg numbers: Long): Set<PageKey> = numbers.map { PageKey("design $it") }.toSet()
}
