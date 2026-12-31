package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.placementProblems
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.core.testing.fixture.screenSizes
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val ROUNDING = 0.1f

class PlaceBlocksTest {
    private val screens = sampleBlocks.map { it.arrangement }.filter { it.type == ComponentType.SCREEN }
    private val components = sampleBlocks.map { it.arrangement }.filter { it.type != ComponentType.SCREEN }

    @Test
    fun `no block of a screen overlaps another or leaves the page at any size`() {
        screenSizes.forEach { size -> screens.forEach { assertEverythingHasItsPlace(it, size) } }
    }

    @Test
    fun `no block of a component overlaps another or leaves the page at any size`() {
        components.forEach { component ->
            (screenSizes + pageSizeOf(component.type)).forEach { assertEverythingHasItsPlace(component, it) }
        }
    }

    @Test
    fun `only a screen that is wider than high has two columns`() {
        screenSizes.forEach { size ->
            val expected = if (size.width > size.height) 2 else 1
            screens.forEach { assertEquals(expected, columnsOf(it, size), "$size $it") }
            components.forEach { assertEquals(1, columnsOf(it, size), "$size $it") }
        }
    }

    @Test
    fun `a wide screen with two rows stays in one column and its prompt says so`() {
        val screen = checkNotNull(readBlocks("title: Songs\nitem: 🎧 | Window Seat", ComponentType.SCREEN))

        assertEquals(
            "Keep the phone screen at most 360px wide and centered on larger screens.",
            screen.toManifest("Songs").responsivePrompt,
        )
        assertEquals(1, columnsOf(screen, PageSize(1280f, 800f)))
    }

    @Test
    fun `a heading is at the top and buttons are at the bottom`() {
        val page = placeOnPhone("title: Last night\ntext: Two minutes.\nbutton: Set the alarm\nlink: Not now")

        assertEquals(24f, page.frameOf(BlockKind.HEADING).y)
        assertEquals(740f - 24f, page.frameOf(BlockKind.SECOND_BUTTON).bottom, ROUNDING)
        val gapAboveButtons = page.frameOf(BlockKind.BUTTON).y - page.frameOf(BlockKind.TEXT).bottom
        assertTrue(gapAboveButtons > 300, "$page")
    }

    @Test
    fun `the field is at the bottom only in a chat`() {
        val chat = placeOnPhone("title: Grandma\nthem: Bring the big car.\ninput: Write to Grandma")
        val form = placeOnPhone("title: Grandma\ntext: Bring the big car.\ninput: Write to Grandma")

        assertEquals(740f - 24f, chat.frameOf(BlockKind.FIELD).bottom, ROUNDING)
        assertTrue(form.frameOf(BlockKind.FIELD).bottom < 300, "$form")
    }

    @Test
    fun `free room first goes to the block that can grow`() {
        val page = placeOnPhone("title: Visitors\nbars: 12 18 9\nlabel: Saturday was the best day")

        assertEquals(220f, page.frameOf(BlockKind.BARS).height, ROUNDING)
    }

    private fun assertEverythingHasItsPlace(arrangement: BlockArrangement, size: PageSize) {
        val random = Random(size.width.toInt())
        repeat(3) {
            assertEquals(emptyList(), placementProblems(arrangement.withRandomLooks(random), size))
        }
    }

    private fun columnsOf(arrangement: BlockArrangement, size: PageSize): Int {
        val page = placeBlocks(arrangement, 20, size.width, size.height, guessLinesInWidestFont)
        val firstBlocks = arrangement.rows.runningFold(0) { index, row -> index + row.blocks.size }.dropLast(1)
        val starts = firstBlocks.map { page.blocks[it] }.map { if (it.isOnPanel) it.frame.x - 20 else it.frame.x }
        return starts.distinctBy { it.roundToInt() }.size
    }

    private fun placeOnPhone(lines: String): BlockPage {
        val arrangement = checkNotNull(readBlocks(lines, ComponentType.SCREEN))
        return placeBlocks(arrangement, 20, 360f, 740f, guessLinesInWidestFont)
    }

    private fun BlockPage.frameOf(kind: BlockKind): Frame = blocks.single { it.block.kind == kind }.frame

    private val Frame.bottom: Float get() = y + height
}
