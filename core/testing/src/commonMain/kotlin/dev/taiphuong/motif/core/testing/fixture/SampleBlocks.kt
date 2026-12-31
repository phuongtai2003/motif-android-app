package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Recipe

data class SampleBlocks(val type: ComponentType, val title: String, val lines: String) {
    val arrangement: BlockArrangement
        get() = checkNotNull(readBlocks(lines, type)) { "$title has no block." }

    val recipe: Recipe
        get() = Recipe(
            template = ARRANGED_TEMPLATE,
            title = title,
            slots = emptyMap(),
            tokens = sampler01.tokens,
            tags = listOf("minimal", "warm"),
            blocks = arrangement,
        )
}

val sampleBlocks: List<SampleBlocks> = listOf(
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Drum Room",
        lines = """
            label: Session 4, take 2
            item: 🥁 | Kick | Deep and dry | 100
            item: 🔔 | Hi-hat | Soft, every eighth | 50
            keys: 1 | 2 | 3
            keys: 4 | 5 | 6
            keys: 7 | 8 | 9
            > slider: Tempo | 64
            button: Play the loop
            link: New beat
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Harbor Lift",
        lines = """
            label: Harbor Tower, lift B
            big: 4 | Going up
            keys: 10 | 11 | 12
            keys: 7 | 8 | 9
            keys: 4 | 5 | 6
            keys: 1 | 2 | 3
            keys: Open | Close | Call
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Night Train",
        lines = """
            label: Night train 482
            title: Sleep your way to Bergen
            > versus: Oslo | 22:05 | Bergen | 06:51
            > cells: Coach | Berth | Platform
            > cells: 14 | 32, lower | 19
            > progress: 20 | Boarding | Leaves in 25 min
            switch: Wake me before Voss | on
            button: Show the ticket
            link: Change my berth
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Karaoke Night",
        lines = """
            label: Karaoke, song 7 of 12
            lines: We left the light on in the hall | and danced until the milk was cold | the neighbors knew the words by then
            player: 46 | 1:32 | 3:20
            tags: Duet | Slow | Key of G
            button: Pass the microphone
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Moon Sleep",
        lines = """
            title: Last night
            ring: 82 | 7 h 12 min asleep
            bars: 6.1 7.4 5.2 8 7.9 6.6 7.2
            item: 🌙 | Fell asleep | faster than on Monday | 23:18
            item: ☀️ | Woke up | before the alarm | 06:30
            button: Set the alarm
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Ramen Timer",
        lines = """
            progress: 50 | Step 3 of 6 | 18 min left
            art: 🍜
            title: Rest the eggs in ice water
            text: Two minutes are enough. The shell comes off in one piece, and the yolk stays soft.
            stepper: Eggs | 4
            button: Next step
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Garden Chat",
        lines = """
            title: Grandma
            label: In the garden since six
            them: The tomatoes are red. All of them. At once.
            me: How many are we talking about?
            them: Bring the big car.
            me: On my way with two baskets
            input: Write to Grandma
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Third Quarter",
        lines = """
            label: Third quarter, 4:15 left
            versus: Owls | 58 | Foxes | 55
            curve: 2 5 4 8 7 11 9 14 12
            choice: Q1 | Q2 | Q3 | Q4
            item: 🏀 | Mia Torres | Owls, number 9 | 22
            item: 🏀 | Sam Okafor | Foxes, number 4 | 18
            button: Next quarter
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "High Water",
        lines = """
            label: Harbor of Elie, today
            art: 🌊 || title: High water at four
            > big: 2.4 m | High tide || big: 0.6 m | Low tide
            > curve: 3 7 9 8 5 2 1 3 6 9
            stars: 4
            tags: Calm | Good for swimming
            button: Warn me before the tide
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.SCREEN,
        title = "Lisbon Bag",
        lines = """
            title: A week in Lisbon
            progress: 60 | 3 of 5 packed | Flight on Friday
            check: Passport and tickets | done
            check: Shoes for steep streets | done
            check: Charger with a round plug | done
            check: Swimsuit | open
            check: The good sunglasses | open
            input: Add something
            button: Share the list
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.CARD,
        title = "Biscuit Alert",
        lines = """
            art: 🐈
            title: Have you seen Olive?
            text: Gray, shy and very fond of tuna. Last seen by the bakery on Tuesday.
            tags: Gray | Green collar
            button: I saw Olive
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.BUTTON,
        title = "Ring Ring",
        lines = """
            button: Answer
            link: Not now
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.INPUT,
        title = "Leaf Finder",
        lines = """
            label: What does the leaf look like?
            input: Long, waxy, dark green
            tags: Waxy | Round | Hairy
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.TOGGLE,
        title = "Porch Light",
        lines = """
            switch: Light until sunrise | on
            label: Turns on again tomorrow at 18:40
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.NAVIGATION,
        title = "Hive Bar",
        lines = """
            nav: 🐝 Hives | 🍯 Honey | 🌼 Blooms | 🧺 Shop
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.LIST,
        title = "Rainy Bus Songs",
        lines = """
            title: For a rainy bus ride
            item: 🎧 | Window Seat | Low Tide Radio | 3:12
            item: ☔ | Two Stops Early | The Umbrellas | 2:48
            item: 🚌 | Line 14 | Night Market Tapes | 4:05
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.CHART,
        title = "Beam Count",
        lines = """
            title: Lighthouse visitors
            bars: 12 18 9 22 31 54 47
            label: Saturday was the best day
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.LOADER,
        title = "Warm Oven",
        lines = """
            loader: Heating the oven to 220 degrees
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.DATE_PICKER,
        title = "Bell Day",
        lines = """
            days: May | 14
            button: Pick up my bike
        """.trimIndent(),
    ),
    SampleBlocks(
        type = ComponentType.EMPTY_STATE,
        title = "Quiet Branch",
        lines = """
            art: 🐦
            title: No birds yet
            text: The first one usually comes around breakfast.
            button: Add a bird
        """.trimIndent(),
    ),
)
