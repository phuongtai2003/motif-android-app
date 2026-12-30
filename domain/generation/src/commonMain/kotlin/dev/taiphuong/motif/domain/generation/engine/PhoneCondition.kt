package dev.taiphuong.motif.domain.generation.engine

fun interface PhoneCondition {
    fun reasonToRest(): RestReason?
}

enum class RestReason { BATTERY_SAVER, TOO_HOT }
