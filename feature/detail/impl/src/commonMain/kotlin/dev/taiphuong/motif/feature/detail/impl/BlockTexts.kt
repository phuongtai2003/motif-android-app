package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import org.jetbrains.compose.resources.StringResource

internal val BlockKind.label: StringResource
    get() = when (this) {
        BlockKind.HEADING -> Res.string.detail_block_heading
        BlockKind.TEXT -> Res.string.detail_token_text
        BlockKind.CAPTION -> Res.string.detail_block_caption
        BlockKind.BIG_VALUE -> Res.string.detail_block_big_value
        BlockKind.TWO_SIDES -> Res.string.detail_block_two_sides
        BlockKind.LINES -> Res.string.detail_block_lines
        BlockKind.PICTURE -> Res.string.detail_block_picture
        BlockKind.LIST -> Res.string.detail_type_list
        BlockKind.CHECKLIST -> Res.string.detail_block_checklist
        BlockKind.TABLE -> Res.string.detail_block_table
        BlockKind.TAGS -> Res.string.detail_block_tags
        BlockKind.CHAT -> Res.string.detail_block_chat
        BlockKind.BARS -> Res.string.detail_block_bars
        BlockKind.CURVE -> Res.string.detail_block_curve
        BlockKind.RING -> Res.string.detail_block_ring
        BlockKind.PROGRESS -> Res.string.detail_block_progress
        BlockKind.PLAYER -> Res.string.detail_block_player
        BlockKind.STARS -> Res.string.detail_block_stars
        BlockKind.BUTTON -> Res.string.detail_type_button
        BlockKind.SECOND_BUTTON -> Res.string.detail_block_second_button
        BlockKind.FIELD -> Res.string.detail_block_field
        BlockKind.SWITCH -> Res.string.detail_block_switch
        BlockKind.SLIDER -> Res.string.detail_block_slider
        BlockKind.STEPPER -> Res.string.detail_block_stepper
        BlockKind.KEYS -> Res.string.detail_block_keys
        BlockKind.CHOICE -> Res.string.detail_block_choice
        BlockKind.CALENDAR -> Res.string.detail_block_calendar
        BlockKind.NAVIGATION -> Res.string.detail_block_navigation
        BlockKind.LOADER -> Res.string.detail_type_loader
    }

internal val BlockLook.label: StringResource
    get() = when (this) {
        BlockLook.HEADING_LARGE -> Res.string.detail_block_large
        BlockLook.HEADING_COLORED -> Res.string.detail_block_colored
        BlockLook.HEADING_MARKER -> Res.string.detail_block_marker
        BlockLook.TEXT_PLAIN -> Res.string.detail_block_plain
        BlockLook.TEXT_QUOTE -> Res.string.detail_block_quote
        BlockLook.CAPTION_PLAIN -> Res.string.detail_block_plain
        BlockLook.CAPTION_CAPITALS -> Res.string.detail_block_capitals
        BlockLook.CAPTION_CHIP -> Res.string.detail_block_chip
        BlockLook.BIG_VALUE_PLAIN -> Res.string.detail_block_plain
        BlockLook.BIG_VALUE_COLORED -> Res.string.detail_block_colored
        BlockLook.BIG_VALUE_FILLED -> Res.string.detail_block_filled
        BlockLook.TWO_SIDES_LINE -> Res.string.detail_block_line
        BlockLook.TWO_SIDES_FILLED -> Res.string.detail_block_filled
        BlockLook.LINES_LARGE -> Res.string.detail_block_large
        BlockLook.LINES_MARKER -> Res.string.detail_block_marker
        BlockLook.PICTURE_CIRCLE -> Res.string.detail_block_circle
        BlockLook.PICTURE_FLOWER -> Res.string.detail_block_flower
        BlockLook.PICTURE_SCENE -> Res.string.detail_block_scene
        BlockLook.PICTURE_PLAIN -> Res.string.detail_block_plain
        BlockLook.LIST_STICKERS -> Res.string.detail_block_stickers
        BlockLook.LIST_LINES -> Res.string.detail_block_lines
        BlockLook.LIST_CARDS -> Res.string.detail_block_cards
        BlockLook.CHECKLIST_BOXES -> Res.string.detail_block_boxes
        BlockLook.CHECKLIST_CIRCLES -> Res.string.detail_block_circles
        BlockLook.TABLE_LINES -> Res.string.detail_block_lines
        BlockLook.TABLE_HEADER -> Res.string.detail_block_header
        BlockLook.TAGS_OUTLINED -> Res.string.detail_block_outlined
        BlockLook.TAGS_FILLED -> Res.string.detail_block_filled
        BlockLook.CHAT_BUBBLES -> Res.string.detail_block_bubbles
        BlockLook.CHAT_LINES -> Res.string.detail_block_lines
        BlockLook.BARS_SOLID -> Res.string.detail_block_solid
        BlockLook.BARS_SLIM -> Res.string.detail_block_slim
        BlockLook.BARS_STEPS -> Res.string.detail_block_steps
        BlockLook.CURVE_LINE -> Res.string.detail_block_line
        BlockLook.CURVE_AREA -> Res.string.detail_block_area
        BlockLook.CURVE_DOTS -> Res.string.detail_block_dots
        BlockLook.RING_THIN -> Res.string.detail_block_thin
        BlockLook.RING_THICK -> Res.string.detail_block_thick
        BlockLook.RING_GAUGE -> Res.string.detail_block_gauge
        BlockLook.PROGRESS_BAR -> Res.string.detail_block_bar
        BlockLook.PROGRESS_WAVE -> Res.string.detail_block_wave
        BlockLook.PROGRESS_STEPS -> Res.string.detail_block_steps
        BlockLook.PLAYER_BAR -> Res.string.detail_block_bar
        BlockLook.PLAYER_SOUND -> Res.string.detail_block_sound
        BlockLook.STARS_STARS -> Res.string.detail_block_stars
        BlockLook.STARS_NUMBER -> Res.string.detail_block_number
        BlockLook.BUTTON_FILLED -> Res.string.detail_block_filled
        BlockLook.BUTTON_OUTLINED -> Res.string.detail_block_outlined
        BlockLook.BUTTON_SHADOW -> Res.string.detail_block_shadow
        BlockLook.SECOND_BUTTON_UNDERLINED -> Res.string.detail_block_underlined
        BlockLook.SECOND_BUTTON_SOFT -> Res.string.detail_block_soft
        BlockLook.FIELD_OUTLINED -> Res.string.detail_block_outlined
        BlockLook.FIELD_FILLED -> Res.string.detail_block_filled
        BlockLook.FIELD_LINE -> Res.string.detail_block_line
        BlockLook.SWITCH_ROUND -> Res.string.detail_block_round
        BlockLook.SWITCH_SQUARE -> Res.string.detail_block_square
        BlockLook.SLIDER_THUMB -> Res.string.detail_block_thumb
        BlockLook.SLIDER_BLOCK -> Res.string.detail_block_block
        BlockLook.STEPPER_ROUND -> Res.string.detail_block_round
        BlockLook.STEPPER_JOINED -> Res.string.detail_block_joined
        BlockLook.KEYS_TILES -> Res.string.detail_block_tiles
        BlockLook.KEYS_OUTLINED -> Res.string.detail_block_outlined
        BlockLook.KEYS_ROUND -> Res.string.detail_block_round
        BlockLook.CHOICE_JOINED -> Res.string.detail_block_joined
        BlockLook.CHOICE_CHIPS -> Res.string.detail_block_chips
        BlockLook.CHOICE_ROWS -> Res.string.detail_block_rows
        BlockLook.CALENDAR_CIRCLE -> Res.string.detail_block_circle
        BlockLook.CALENDAR_TILES -> Res.string.detail_block_tiles
        BlockLook.NAVIGATION_PILL -> Res.string.detail_block_pill
        BlockLook.NAVIGATION_FLOATING -> Res.string.detail_block_floating
        BlockLook.NAVIGATION_LINE -> Res.string.detail_block_line
        BlockLook.LOADER_RING -> Res.string.detail_block_ring
        BlockLook.LOADER_DOTS -> Res.string.detail_block_dots
        BlockLook.LOADER_WAVE -> Res.string.detail_block_wave
    }
