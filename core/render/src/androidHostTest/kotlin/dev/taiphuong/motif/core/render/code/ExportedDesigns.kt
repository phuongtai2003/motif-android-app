package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.blocks.BlocksPalette
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.arrangedRecipe
import dev.taiphuong.motif.core.render.blocks.midnight
import dev.taiphuong.motif.core.render.blocks.sampleRecipes
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.core.render.templateFiles
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.blocks.addRow
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Recipe

internal class ExportedDesign(val name: String, val recipe: Recipe) {
    val fileName = name.replaceFirstChar(Char::uppercase)

    override fun toString(): String = name
}

private val playful = screen(
    title = "Playful",
    style = BlocksStyle.PLAYFUL,
    palette = warm,
    lines = """
        label: Every Thursday
        title: Soup for a rainy day
        art: 🍜
        > big: 4 | Plates
        > item: 🧅 | Onions | cut small | 2
        > item: 🥕 | Carrots | in rings | 4
        > item: 🧄 | Garlic
        art: 🥄 || text: Stir it slowly.
        versus: Soup | 58 | Stew | 55
        > them: Is it ready?
        > me: Two more minutes, then you can bring the bowls and the big spoon.
        lines: Turn the heat down | and wait for the first bubble | then add the noodles
        check: Cut the onions | done
        check: Boil the water | open
        cells: Day | Soup | Guests
        cells: Mon | Ramen | 4
        cells: Tue | Borscht | 12
        tags: Warm | Quick | For four
        bars: 4 7 5.5 9 -2
        > curve: 3 7 9 8 5 2 1 3 6 9
        ring: 82 | Of the soup is left
        ring: 20 || ring: 64 | Warm
        > progress: 64 | Step 3 of 5 | 18 min left
        stars: 4.5
        switch: Keep it warm | on
        switch: Ring when the noodles are soft enough to eat with a spoon | off
        > slider: Heat | 64
        > stepper: Plates | 4
        choice: Mild | Warm | Hot | Very hot | Dragon
        loader: Heating the big pot
        button: Start cooking
        nav: 🍜 Soup | 🥕 Shopping | 👤 Me
    """,
    BlockLook.HEADING_LARGE,
    BlockLook.TEXT_PLAIN,
    BlockLook.CAPTION_PLAIN,
    BlockLook.BIG_VALUE_COLORED,
    BlockLook.TWO_SIDES_FILLED,
    BlockLook.LINES_LARGE,
    BlockLook.PICTURE_SCENE,
    BlockLook.LIST_STICKERS,
    BlockLook.CHECKLIST_CIRCLES,
    BlockLook.TABLE_LINES,
    BlockLook.TAGS_FILLED,
    BlockLook.CHAT_BUBBLES,
    BlockLook.BARS_SOLID,
    BlockLook.CURVE_AREA,
    BlockLook.RING_GAUGE,
    BlockLook.PROGRESS_WAVE,
    BlockLook.STARS_NUMBER,
    BlockLook.SWITCH_ROUND,
    BlockLook.SLIDER_THUMB,
    BlockLook.STEPPER_ROUND,
    BlockLook.CHOICE_CHIPS,
    BlockLook.LOADER_DOTS,
    BlockLook.BUTTON_FILLED,
    BlockLook.NAVIGATION_FLOATING,
)

private val glass = screen(
    title = "Glass",
    style = BlocksStyle.GLASS,
    palette = midnight,
    lines = """
        > label: Night train 482
        > title: Sleep your way to Bergen
        > art: 🚂 || big: 7 h | Until Bergen
        > text: The dining car closes at eleven. Breakfast comes to your door.
        > versus: Oslo | 22:05 | Bergen | 06:51
        > lines: The lights go out | somewhere after Voss | and the lake is black
        > item: 🛏️ | Lower berth | Coach 14 | 32
        > item: 🧳 | Two bags | Under the berth
        > check: Ticket | done
        > check: Passport | open
        > cells: Coach | Berth | Platform
        > cells: 14 | 32, lower | 19
        > cells: 15 | 7, upper | 19
        > tags: Quiet | Window
        > them: Are you on board?
        > me: Just found my berth.
        > bars: 6.1 7.4 5.2 8 7.9 6.6 7.2
        > curve: 2 5 4 8 7 11 9
        > ring: 72 | Of the way to Bergen
        > ring: 72 | Battery || ring: 30
        > progress: 20 | Boarding | Leaves in 25 min
        > player: 46 | 1:32 | 3:20
        > choice: Seat | Berth | Cabin
        > days: October | 14
        > keys: 1 | 2 | 3
        > keys: Call | 0 | Delete
        > input: Write to the conductor
        > link: Change my berth
        > loader: Looking for your train
        > nav: 🚂 Trip | Tickets | 👤 Me
    """,
    BlockLook.HEADING_COLORED,
    BlockLook.TEXT_QUOTE,
    BlockLook.CAPTION_CAPITALS,
    BlockLook.BIG_VALUE_PLAIN,
    BlockLook.TWO_SIDES_LINE,
    BlockLook.LINES_MARKER,
    BlockLook.PICTURE_FLOWER,
    BlockLook.LIST_LINES,
    BlockLook.CHECKLIST_BOXES,
    BlockLook.TABLE_HEADER,
    BlockLook.TAGS_OUTLINED,
    BlockLook.CHAT_LINES,
    BlockLook.BARS_SLIM,
    BlockLook.CURVE_LINE,
    BlockLook.RING_THIN,
    BlockLook.PROGRESS_BAR,
    BlockLook.PLAYER_SOUND,
    BlockLook.CHOICE_JOINED,
    BlockLook.CALENDAR_CIRCLE,
    BlockLook.KEYS_TILES,
    BlockLook.FIELD_FILLED,
    BlockLook.SECOND_BUTTON_SOFT,
    BlockLook.LOADER_RING,
    BlockLook.NAVIGATION_PILL,
)

private val brutalist = screen(
    title = "Brutalist",
    style = BlocksStyle.BRUTALIST,
    palette = BlocksPalette("#FFD8C2", "#3A150A", "#C2410C", "#E8587A", "#3A150A"),
    lines = """
        label: Third quarter
        title: Sales went up
        big: 1.2 M | Euro
        > label: By region
        > item: 🏙️ | North | Two new shops | 58
        > item: 🌊 | South | One closed | 55
        > check: Report sent | done
        > check: Call the south | open
        item: 🏆 | Best week | In August | 31
        check: Plan the winter | open
        > art: 📈 || big: 12 % | More than last year
        text: Three shops opened, one closed.
        > text: The next report comes in January.
        versus: North | 58 | South | 55
        lines: Next quarter | we open in the harbor | and stay there
        cells: Shop | Sales
        cells: Harbor | 31
        > cells: Old town | 27
        > cells: Station | 12
        tags: Shops | 2026
        > tags: Plan | Winter
        them: Are these numbers final?
        > them: And the south?
        > me: It recovers.
        bars: 12 31 27 18 40
        > ring: 72 | Of the plan for this year
        ring: 58 | North || ring: 55 | South
        progress: 50
        > progress: 60 | 3 of 5 shops | Open
        stars: 3
        > stars: 4
        switch: Show the south | off
        > switch: Weekly report | on
        slider: Budget | 40
        days: Someday | 9
        keys: 7 | 8 | 9
        > keys: Send | | Save as draft
        input: Add a note
        > choice: Shops | Regions
        > button: Share the numbers
    """,
    BlockLook.HEADING_MARKER,
    BlockLook.TEXT_PLAIN,
    BlockLook.CAPTION_CHIP,
    BlockLook.BIG_VALUE_FILLED,
    BlockLook.TWO_SIDES_FILLED,
    BlockLook.LINES_MARKER,
    BlockLook.PICTURE_CIRCLE,
    BlockLook.LIST_CARDS,
    BlockLook.CHECKLIST_BOXES,
    BlockLook.TABLE_HEADER,
    BlockLook.TAGS_OUTLINED,
    BlockLook.CHAT_BUBBLES,
    BlockLook.BARS_STEPS,
    BlockLook.RING_THICK,
    BlockLook.PROGRESS_STEPS,
    BlockLook.STARS_STARS,
    BlockLook.SWITCH_SQUARE,
    BlockLook.SLIDER_BLOCK,
    BlockLook.CALENDAR_TILES,
    BlockLook.KEYS_OUTLINED,
    BlockLook.FIELD_LINE,
    BlockLook.CHOICE_ROWS,
    BlockLook.BUTTON_SHADOW,
)

private val retro = screen(
    title = "Retro",
    style = BlocksStyle.RETRO,
    palette = BlocksPalette("#DDF5E8", "#21382E", "#6DBB9A", "#FFC9A3", "#21382E"),
    lines = """
        title: Garden radio
        label: Channel 7
        art: 📻
        big: 98.4 || big: 7 | Songs left
        > title: On air
        > big: 21:30 | Until midnight
        > text: We only play songs that rain can sing along to.
        text: Send us yours before nine.
        > item: 🎺 | Brass hour | With Wilma | 21:30
        > item: 🎻 | Slow strings | With Otto | 22:15
        versus: Rain | 12 | Sun | 3
        > lines: We left the light on | and danced | the neighbors sang along
        check: Water the radio | done
        check: Feed the antenna | open
        > cells: Song | Time
        > cells: Puddle | 3:20
        > cells: Umbrella | 2:58
        tags: Rain | Brass
        them: Play the puddle song!
        me: After the news.
        curve: 3 7 2 8 5
        player: 46 | 1:32 | 3:20
        > player: 0 | 0:00 | 4:10
        stepper: Volume | 3
        > stepper: Bass | -2
        keys: 1 | 2 | 3
        input: Name of your song
        > input: Who is it for?
        > button: Play it next
        button: Call the studio || link: Not now
        loader: Tuning in
        nav: 📻 Radio | 🎺 Songs | 👤 Me
    """,
    BlockLook.HEADING_COLORED,
    BlockLook.TEXT_QUOTE,
    BlockLook.CAPTION_CAPITALS,
    BlockLook.BIG_VALUE_PLAIN,
    BlockLook.TWO_SIDES_LINE,
    BlockLook.LINES_LARGE,
    BlockLook.PICTURE_PLAIN,
    BlockLook.LIST_LINES,
    BlockLook.CHECKLIST_CIRCLES,
    BlockLook.TABLE_LINES,
    BlockLook.TAGS_FILLED,
    BlockLook.CHAT_LINES,
    BlockLook.CURVE_DOTS,
    BlockLook.PLAYER_BAR,
    BlockLook.STEPPER_JOINED,
    BlockLook.KEYS_ROUND,
    BlockLook.FIELD_OUTLINED,
    BlockLook.BUTTON_OUTLINED,
    BlockLook.SECOND_BUTTON_UNDERLINED,
    BlockLook.LOADER_WAVE,
    BlockLook.NAVIGATION_LINE,
)

private val special = arrangedRecipe(
    arrangement = BlockArrangement(
        type = ComponentType.SCREEN,
        rows = listOf(
            row(BlockKind.HEADING, "\"Cash\" & \${x} \\ 🚀"),
            row(BlockKind.PICTURE, "👩‍🚀"),
            row(BlockKind.BIG_VALUE, "$4.50", "for \$name by \"Ann\""),
            row(BlockKind.TAGS, "C:\\temp", "\"\"\"", "\$\$", "'a'", isOnPanel = true),
        ),
    ),
    style = BlocksStyle.PLAYFUL_WITH_BORDER,
    palette = warm,
    title = "\"Cash\" & \${x} \\ 🚀",
).withNumber("surfaceAlpha", 45)

internal val designsWithEveryLook: List<ExportedDesign> = listOf(
    ExportedDesign("playful", playful),
    ExportedDesign("glass", glass),
    ExportedDesign("brutalist", brutalist),
    ExportedDesign("retro", retro),
)

internal val exportedDesigns: List<ExportedDesign> = designsWithEveryLook + listOf(
    ExportedDesign("special", special),
    ExportedDesign("karaoke", sample("Karaoke Night")),
    ExportedDesign("moon", sample("Moon Sleep")),
    ExportedDesign("water", sample("High Water")),
    ExportedDesign("biscuit", sample("Biscuit Alert")),
    ExportedDesign("hive", sample("Hive Bar")),
    ExportedDesign("cta", template("cta_button_01")),
    ExportedDesign("music", template("music_card_03")),
    ExportedDesign("sampler", template("sampler_01")),
)

internal val kindsToRead = BlockKind.entries.filter { it <= BlockKind.CHAT }

internal val exportedSwiftDesigns: List<ExportedDesign> =
    (designsWithEveryLook + ExportedDesign("special", special)).map { ExportedDesign(it.name, it.recipe.onlyToRead()) }

private fun Recipe.onlyToRead(): Recipe {
    val arrangement = checkNotNull(blocks)
    val rows = arrangement.rows.filter { row -> row.blocks.all { it.kind in kindsToRead } }
    val looks = arrangement.looks.filterKeys { it in kindsToRead }
    return copy(blocks = arrangement.copy(rows = rows, looks = looks))
}

private fun sample(title: String): Recipe = sampleRecipes.first { it.title == title }

private fun template(id: String): Recipe = templateFiles.first { it.id == id }.defaults

private fun screen(
    title: String,
    style: BlocksStyle,
    palette: BlocksPalette,
    lines: String,
    vararg looks: BlockLook,
): Recipe {
    val rows = lines.trim().lines()
        .flatMap { line -> checkNotNull(readBlocks(line, ComponentType.SCREEN)).rows }
        .fold(emptyList(), ::addRow)
    val arrangement = BlockArrangement(ComponentType.SCREEN, rows, looks.associateBy { it.kind })
    return arrangedRecipe(arrangement, style, palette, title)
}

private fun row(kind: BlockKind, vararg values: String, isOnPanel: Boolean = false) =
    BlockRow(listOf(Block(kind, listOf(values.toList()))), isOnPanel)
