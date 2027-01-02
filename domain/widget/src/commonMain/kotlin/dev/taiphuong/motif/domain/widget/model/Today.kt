package dev.taiphuong.motif.domain.widget.model

import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn

fun today(): LocalDate = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())
