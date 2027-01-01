package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.picked
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.DAYS_IN_WEEK
import dev.taiphuong.motif.domain.design.blocks.daysInMonth
import dev.taiphuong.motif.domain.design.blocks.emptyDaysBefore
import dev.taiphuong.motif.domain.design.blocks.weeksInMonth

private val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
private val LargestTileRadius = 9.dp

@Composable
internal fun CalendarBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val month = block.value(0)
    val year = block.value(2).toIntOrNull()
    val emptyDays = emptyDaysBefore(month, year)
    var pickedDay by remember(block) { mutableIntStateOf(block.value(1).toInt()) }
    Column(Modifier.fillMaxSize()) {
        BlockText(month, BlockTextStyle.Subheading, colors.text, Modifier.height(30.dp))
        Row(Modifier.fillMaxWidth().height(24.dp)) {
            weekdays.forEach { weekday ->
                BlockText(weekday, BlockTextStyle.Small, colors.quiet, Modifier.weight(1f), align = TextAlign.Center)
            }
        }
        repeat(weeksInMonth(month, year)) { week ->
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(DAYS_IN_WEEK) { weekday ->
                    val day = week * DAYS_IN_WEEK + weekday - emptyDays + 1
                    val cell = Modifier.weight(1f).fillMaxHeight()
                    if (day in 1..daysInMonth(month, year)) {
                        Day(
                            day = day,
                            isPicked = day == pickedDay,
                            look = look,
                            tokens = tokens,
                            colors = colors,
                            modifier = cell.picked(tokens, day == pickedDay, Role.RadioButton) { pickedDay = day },
                        )
                    } else {
                        Spacer(cell)
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(
    day: Int,
    isPicked: Boolean,
    look: BlockLook,
    tokens: DesignTokens,
    colors: BlockColors,
    modifier: Modifier,
) {
    val isTile = look == BlockLook.CALENDAR_TILES
    val shape = if (isTile) tokens.shape(LargestTileRadius, part = 0.4f) else CircleShape
    val size = if (isTile) {
        Modifier.fillMaxSize().padding(vertical = 1.5.dp)
    } else {
        Modifier.aspectRatio(1f)
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = when {
                isPicked -> size.part("primary").background(colors.primary, shape)
                isTile -> size.part("surface", "surfaceAlpha", "radius").background(colors.fill, shape)
                else -> size
            },
            contentAlignment = Alignment.Center,
        ) {
            BlockText(
                text = "$day",
                style = if (isPicked) BlockTextStyle.Cell.copy(fontWeight = FontWeight.Bold) else BlockTextStyle.Cell,
                color = if (isPicked) {
                    colors.onPrimary
                } else if (isTile) {
                    colors.textOnFill
                } else {
                    colors.text
                },
                colorToken = if (isPicked) "primary" else "text",
            )
        }
    }
}
