package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val ROUNDING = 0.1f

class PlaceBlocksTest {
    private val screens = sampleBlocks.map { it.arrangement }.filter { it.type == ComponentType.SCREEN }
    private val components = sampleBlocks.map { it.arrangement }.filter { it.type != ComponentType.SCREEN }
    private val screenSizes = listOf(
        PageSize(360f, 740f),
        PageSize(670f, 840f),
        PageSize(1280f, 800f),
        PageSize(800f, 360f),
    )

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
        listOf(8, 20, 32).forEach { space ->
            val looks = arrangement.withRandomLooks(random)
            val page = placeBlocks(looks, space, size.width, size.height, guessLinesInWidestFont)
            val problem = "$size, space $space: $page"
            assertEquals(arrangement.rows.flatMap { it.blocks }, page.blocks.map { it.block }, problem)
            val framesOnPage = page.panels + page.blocks.filter { !it.isOnPanel }.map { it.frame }
            val wholePage = Frame(0f, 0f, size.width / page.scale, size.height / page.scale)
            assertTrue(framesOnPage.all { it.isInside(wholePage) }, problem)
            assertNoOverlap(framesOnPage, problem)
            val framesOnPanels = page.blocks.filter { it.isOnPanel }.map { it.frame }
            assertTrue(framesOnPanels.all { frame -> page.panels.any { frame.isInside(it) } }, problem)
            assertNoOverlap(framesOnPanels, problem)
        }
    }

    private fun assertNoOverlap(frames: List<Frame>, problem: String) = frames.forEachIndexed { index, frame ->
        frames.drop(index + 1).forEach { other -> assertTrue(!frame.overlaps(other), "$frame and $other in $problem") }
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

    private val Frame.right: Float get() = x + width
    private val Frame.bottom: Float get() = y + height

    private fun Frame.isInside(other: Frame): Boolean =
        x >= other.x - ROUNDING && y >= other.y - ROUNDING &&
            right <= other.right + ROUNDING && bottom <= other.bottom + ROUNDING

    private fun Frame.overlaps(other: Frame): Boolean =
        x < other.right - ROUNDING && other.x < right - ROUNDING &&
            y < other.bottom - ROUNDING && other.y < bottom - ROUNDING
}
