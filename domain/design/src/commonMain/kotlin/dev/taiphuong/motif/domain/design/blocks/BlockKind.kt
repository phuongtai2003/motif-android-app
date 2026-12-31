package dev.taiphuong.motif.domain.design.blocks

enum class BlockKind(val lineKeys: List<String>, val isRepeated: Boolean = false, val fewestValues: Int = 1) {
    HEADING(listOf("title")),
    TEXT(listOf("text")),
    CAPTION(listOf("label")),
    BIG_VALUE(listOf("big")),
    TWO_SIDES(listOf("versus"), fewestValues = 4),
    LINES(listOf("lines"), fewestValues = 3),
    PICTURE(listOf("art")),
    LIST(listOf("item"), isRepeated = true, fewestValues = 2),
    CHECKLIST(listOf("check"), isRepeated = true, fewestValues = 2),
    TABLE(listOf("cells"), isRepeated = true, fewestValues = 2),
    TAGS(listOf("tags")),
    CHAT(listOf("them", "me"), isRepeated = true, fewestValues = 2),

    BARS(listOf("bars"), fewestValues = 2),
    CURVE(listOf("curve"), fewestValues = 2),
    RING(listOf("ring")),
    PROGRESS(listOf("progress")),
    PLAYER(listOf("player")),
    STARS(listOf("stars")),

    BUTTON(listOf("button")),
    SECOND_BUTTON(listOf("link")),
    FIELD(listOf("input")),
    SWITCH(listOf("switch"), fewestValues = 2),
    SLIDER(listOf("slider"), fewestValues = 2),
    STEPPER(listOf("stepper"), fewestValues = 2),
    KEYS(listOf("keys"), isRepeated = true, fewestValues = 2),
    CHOICE(listOf("choice"), fewestValues = 2),
    CALENDAR(listOf("days"), fewestValues = 2),
    NAVIGATION(listOf("nav"), fewestValues = 2),
    LOADER(listOf("loader")),
    ;

    val looks: List<BlockLook> get() = BlockLook.entries.filter { it.kind == this }
    val defaultLook: BlockLook get() = BlockLook.entries.first { it.kind == this }
}
