package dev.taiphuong.motif.domain.taste.model

sealed interface TasteChange {
    data class Toggle(val tag: Tag) : TasteChange

    data class Slide(val feel: Feel) : TasteChange

    data class StartOver(val picks: Picks, val feel: Feel) : TasteChange

    data object Reset : TasteChange
}
