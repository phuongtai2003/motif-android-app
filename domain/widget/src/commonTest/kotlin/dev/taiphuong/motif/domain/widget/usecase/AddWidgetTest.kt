package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.widget.model.AddWidgetResult
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class AddWidgetTest {
    private val today = LocalDate(2027, 5, 14)
    private val countdown = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }

    @Test
    fun `stores the ready widget before asking the home screen with a wide preview`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val live = LiveText(
            name = LiveTextName.TIME,
            left = 10f,
            baseline = 80f,
            width = 100f,
            size = 48f,
            isBold = true,
            letterSpacing = 0f,
            color = -1,
            isCentered = false,
            isCapitals = false,
            plate = TextPlate(color = -16777216, radius = 8f, left = 4f, top = 20f, height = 64f),
        )
        val painter = FakeWidgetPainter(
            onPaintPreview = { widget, area, day ->
                WidgetPage(area, widget.pageKeyOn(day, "en-US"), listOf(live), byteArrayOf(1, 2))
            },
        )
        val homeScreen = FakeHomeScreen()
        var storedWhenAsked = false
        homeScreen.onAsk = { widget, _ -> storedWhenAsked = repository.readyWidget == widget }
        val addWidget = AddWidget(repository, painter, homeScreen) { today }

        val result = addWidget(strawberryClock)

        assertEquals(AddWidgetResult.ASKED, result)
        assertEquals(true, storedWhenAsked)
        assertEquals(1, painter.paintedPreviews.size)
        assertEquals(WidgetSize.WIDE, painter.paintedPreviews.single().second.size)
        assertEquals(listOf(live), homeScreen.asked.single().second.texts)
        assertEquals(0, painter.painted.size)
    }

    @Test
    fun `returns by hand when the home screen refuses`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val homeScreen = FakeHomeScreen(acceptsPin = false)
        val addWidget = AddWidget(repository, FakeWidgetPainter(), homeScreen) { today }

        val result = addWidget(strawberryClock)

        assertEquals(AddWidgetResult.BY_HAND, result)
        assertNotNull(repository.readyWidget)
    }

    @Test
    fun `countdown without a day asks for a day without storing anything`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val homeScreen = FakeHomeScreen()
        val addWidget = AddWidget(repository, FakeWidgetPainter(), homeScreen) { today }

        val result = addWidget(countdown, WidgetSetup.None)

        assertEquals(AddWidgetResult.NEEDS_DAY, result)
        assertNull(repository.readyWidget)
        assertEquals(emptyList(), homeScreen.asked)
    }

    @Test
    fun `countdown with a day is stored and asked`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val homeScreen = FakeHomeScreen()
        val addWidget = AddWidget(repository, FakeWidgetPainter(), homeScreen) { today }

        val result = addWidget(countdown, WidgetSetup.Countdown(LocalDate(2027, 6, 1)))

        assertEquals(AddWidgetResult.ASKED, result)
        assertEquals(WidgetSetup.Countdown(LocalDate(2027, 6, 1)), repository.readyWidget?.setup)
    }

    @Test
    fun `returns failed when nothing can be stored or nothing is drawn in time`() = runTest {
        val fullRepository = FakeHomeWidgetRepository().apply { canStore = false }
        val addWhenFull = AddWidget(fullRepository, FakeWidgetPainter(), FakeHomeScreen()) { today }
        assertEquals(AddWidgetResult.FAILED, addWhenFull(strawberryClock))

        val nullPainter = FakeWidgetPainter(onPaintPreview = { _, _, _ -> null })
        val addWhenNull = AddWidget(FakeHomeWidgetRepository(), nullPainter, FakeHomeScreen()) { today }
        assertEquals(AddWidgetResult.FAILED, addWhenNull(strawberryClock))

        val slowPainter = FakeWidgetPainter(
            onPaintPreview = { _, _, _ ->
                delay(10.seconds)
                null
            },
        )
        val addWhenSlow = AddWidget(FakeHomeWidgetRepository(), slowPainter, FakeHomeScreen()) { today }
        assertEquals(AddWidgetResult.FAILED, addWhenSlow(strawberryClock))
    }
}
