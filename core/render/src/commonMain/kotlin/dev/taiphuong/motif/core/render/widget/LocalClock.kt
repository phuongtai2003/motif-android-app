package dev.taiphuong.motif.core.render.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

val LocalClock: ProvidableCompositionLocal<Clock> = staticCompositionLocalOf { Clock.System }

@Composable
internal fun rememberToday(): LocalDate {
    val clock = LocalClock.current
    return remember(clock) { clock.todayIn(TimeZone.currentSystemDefault()) }
}
