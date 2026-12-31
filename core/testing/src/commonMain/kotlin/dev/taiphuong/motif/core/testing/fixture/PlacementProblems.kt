package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.Frame
import dev.taiphuong.motif.domain.design.blocks.PageSize
import dev.taiphuong.motif.domain.design.blocks.guessLinesInWidestFont
import dev.taiphuong.motif.domain.design.blocks.placeBlocks

private const val ROUNDING = 0.1f

val screenSizes = listOf(
    PageSize(360f, 740f),
    PageSize(670f, 840f),
    PageSize(1280f, 800f),
    PageSize(800f, 360f),
)

fun placementProblems(arrangement: BlockArrangement, size: PageSize): List<String> =
    listOf(8, 20, 32).flatMap { space ->
        val page = placeBlocks(arrangement, space, size.width, size.height, guessLinesInWidestFont)
        page.problems(arrangement, size).map { "$it at $size, space $space: $page" }
    }

private fun BlockPage.problems(arrangement: BlockArrangement, size: PageSize): List<String> {
    val wholePage = Frame(0f, 0f, size.width / scale, size.height / scale)
    val framesOnPage = panels + blocks.filter { !it.isOnPanel }.map { it.frame }
    val framesOnPanels = blocks.filter { it.isOnPanel }.map { it.frame }
    return listOfNotNull(
        "Blocks are missing".takeIf { arrangement.rows.flatMap { it.blocks } != blocks.map { it.block } },
        "Something leaves the page".takeIf { framesOnPage.any { !it.isInside(wholePage) } },
        "Something leaves its panel".takeIf { framesOnPanels.any { frame -> panels.none { frame.isInside(it) } } },
        "Something overlaps".takeIf { framesOnPage.haveOverlap() || framesOnPanels.haveOverlap() },
    )
}

private fun List<Frame>.haveOverlap(): Boolean =
    indices.any { index -> drop(index + 1).any { other -> this[index].overlaps(other) } }

private val Frame.right: Float get() = x + width
private val Frame.bottom: Float get() = y + height

private fun Frame.isInside(other: Frame): Boolean =
    x >= other.x - ROUNDING && y >= other.y - ROUNDING &&
        right <= other.right + ROUNDING && bottom <= other.bottom + ROUNDING

private fun Frame.overlaps(other: Frame): Boolean =
    x < other.right - ROUNDING && other.x < right - ROUNDING &&
        y < other.bottom - ROUNDING && other.y < bottom - ROUNDING
