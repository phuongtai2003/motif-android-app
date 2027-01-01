package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement

private val sampleLines = mapOf(
    WidgetKind.CLOCK to "art: 🍓\nlabel: Strawberry o'clock",
    WidgetKind.DATE to "art: 🌿",
    WidgetKind.MONTH to "art: 🐢\nlabel: Slow and steady",
    WidgetKind.WEATHER to "label: Hoi An",
    WidgetKind.COUNTDOWN to "art: ⛩️\nlabel: days until Japan",
    WidgetKind.PROGRESS to "art: 🚀",
    WidgetKind.QUOTE to "art: 📖\nlabel: Today's line\ntitle: One\ntitle: Two\ntitle: Three",
)

internal fun sampleWidget(kind: WidgetKind): BlockArrangement = checkNotNull(
    readWidget(sampleLines.getValue(kind), kind),
)
