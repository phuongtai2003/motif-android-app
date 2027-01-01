package dev.taiphuong.motif.domain.generation.model

data class SortingRow(val number: Int, val case: SortingCase, val result: ReadRequestResult, val millis: Long) {
    val isRight: Boolean
        get() = result is ReadRequestResult.Read &&
            result.wishes.component == case.component &&
            result.wishes.widget == case.widget
}
