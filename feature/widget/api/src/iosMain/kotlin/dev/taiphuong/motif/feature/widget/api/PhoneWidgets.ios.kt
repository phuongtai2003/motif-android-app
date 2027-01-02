package dev.taiphuong.motif.feature.widget.api

interface PhoneWidgets {
    fun reload()

    fun findPicked(answer: (List<Long>?) -> Unit)
}
