package dev.taiphuong.motif.core.render.blocks

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.numbers.BarsBlock
import dev.taiphuong.motif.core.render.blocks.numbers.CurveBlock
import dev.taiphuong.motif.core.render.blocks.numbers.PlayerBlock
import dev.taiphuong.motif.core.render.blocks.numbers.ProgressBlock
import dev.taiphuong.motif.core.render.blocks.numbers.RingBlock
import dev.taiphuong.motif.core.render.blocks.numbers.StarsBlock
import dev.taiphuong.motif.core.render.blocks.reading.BigValueBlock
import dev.taiphuong.motif.core.render.blocks.reading.CaptionBlock
import dev.taiphuong.motif.core.render.blocks.reading.ChatBlock
import dev.taiphuong.motif.core.render.blocks.reading.ChecklistBlock
import dev.taiphuong.motif.core.render.blocks.reading.HeadingBlock
import dev.taiphuong.motif.core.render.blocks.reading.LinesBlock
import dev.taiphuong.motif.core.render.blocks.reading.ListBlock
import dev.taiphuong.motif.core.render.blocks.reading.PictureBlock
import dev.taiphuong.motif.core.render.blocks.reading.TableBlock
import dev.taiphuong.motif.core.render.blocks.reading.TagsBlock
import dev.taiphuong.motif.core.render.blocks.reading.TextBlock
import dev.taiphuong.motif.core.render.blocks.reading.TwoSidesBlock
import dev.taiphuong.motif.core.render.blocks.touching.ButtonBlock
import dev.taiphuong.motif.core.render.blocks.touching.CalendarBlock
import dev.taiphuong.motif.core.render.blocks.touching.ChoiceBlock
import dev.taiphuong.motif.core.render.blocks.touching.FieldBlock
import dev.taiphuong.motif.core.render.blocks.touching.KeysBlock
import dev.taiphuong.motif.core.render.blocks.touching.LoaderBlock
import dev.taiphuong.motif.core.render.blocks.touching.NavigationBlock
import dev.taiphuong.motif.core.render.blocks.touching.SecondButtonBlock
import dev.taiphuong.motif.core.render.blocks.touching.SliderBlock
import dev.taiphuong.motif.core.render.blocks.touching.StepperBlock
import dev.taiphuong.motif.core.render.blocks.touching.SwitchBlock
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

@Composable
internal fun DrawBlock(
    placed: PlacedBlock,
    isAloneInRow: Boolean,
    tokens: DesignTokens,
    colors: BlockColors,
    countLines: CountLines,
) {
    val block = placed.block
    val look = placed.look
    val width = placed.frame.width.dp
    val height = placed.frame.height.dp
    when (block.kind) {
        BlockKind.HEADING -> HeadingBlock(block, look, tokens, colors)

        BlockKind.TEXT -> TextBlock(block, look, colors)

        BlockKind.CAPTION -> CaptionBlock(block, look, colors)

        BlockKind.BIG_VALUE -> {
            val isCentered = isAloneInRow && !placed.isOnPanel
            BigValueBlock(block, look, width, isCentered, tokens, colors, countLines)
        }

        BlockKind.TWO_SIDES -> TwoSidesBlock(block, look, width, tokens, colors, countLines)

        BlockKind.LINES -> LinesBlock(block, look, tokens, colors)

        BlockKind.PICTURE -> PictureBlock(block, look, width, height, tokens, colors)

        BlockKind.LIST -> ListBlock(block, look, width, tokens, colors, countLines)

        BlockKind.CHECKLIST -> ChecklistBlock(block, look, tokens, colors)

        BlockKind.TABLE -> TableBlock(block, look, tokens, colors)

        BlockKind.TAGS -> TagsBlock(block, look, tokens, colors)

        BlockKind.CHAT -> ChatBlock(block, look, width, tokens, colors)

        BlockKind.BARS -> BarsBlock(block, look, tokens, colors)

        BlockKind.CURVE -> CurveBlock(block, look, colors)

        BlockKind.RING -> RingBlock(block, look, width, height, colors)

        BlockKind.PROGRESS -> ProgressBlock(block, look, tokens, colors)

        BlockKind.PLAYER -> PlayerBlock(block, look, tokens, colors)

        BlockKind.STARS -> StarsBlock(block, look, tokens, colors)

        BlockKind.BUTTON -> ButtonBlock(block, look, tokens, colors)

        BlockKind.SECOND_BUTTON -> SecondButtonBlock(block, look, tokens, colors)

        BlockKind.FIELD -> FieldBlock(block, look, tokens, colors)

        BlockKind.SWITCH -> SwitchBlock(block, look, tokens, colors)

        BlockKind.SLIDER -> SliderBlock(block, look, width, tokens, colors)

        BlockKind.STEPPER -> StepperBlock(block, look, tokens, colors)

        BlockKind.KEYS -> KeysBlock(block, look, tokens, colors)

        BlockKind.CHOICE -> ChoiceBlock(block, look, tokens, colors)

        BlockKind.CALENDAR -> CalendarBlock(block, look, tokens, colors)

        BlockKind.NAVIGATION -> NavigationBlock(block, look, tokens, colors)

        BlockKind.LOADER -> LoaderBlock(block, look, colors)
    }
}
