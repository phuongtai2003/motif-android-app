package dev.taiphuong.motif.feature.widget.impl.homescreen

import androidx.compose.ui.graphics.toArgb
import dev.taiphuong.motif.core.render.textColorOnBackground
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.core.render.widget.DayNames
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.blocksAt
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetDay
import dev.taiphuong.motif.domain.widget.model.WidgetDays
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.daysLeftOn
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.feature.widget.api.PhoneWidgets
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlinx.datetime.plus

private val phoneAreas = listOf(WidgetArea(160, 160), WidgetArea(338, 160), WidgetArea(338, 354))
private val PICKED_TIMEOUT = 5.seconds
private const val NEWEST_COPIES_KEPT = 10
private const val DAYS_BEFORE_TODAY = 2
private const val DAYS_FOR_FULL_PAGES = 40
private const val DAYS_FOR_PIECES = 400

internal class IosHomeScreen(
    private val repository: HomeWidgetRepository,
    private val phoneWidgets: PhoneWidgets,
    private val today: () -> LocalDate = ::today,
    private val currentLanguage: () -> String = ::phoneLanguage,
) : HomeScreen {
    override val kinds: Set<WidgetKind> = WidgetKind.entries.toSet() - WidgetKind.WEATHER

    override val language: String get() = currentLanguage()

    override suspend fun places(): Map<PlaceId, Set<WidgetArea>> =
        keptCopies().associate { PlaceId(it.id.value.toInt()) to phoneAreas.toSet() }

    override suspend fun askToAdd(widget: HomeWidget, preview: WidgetPage): Boolean {
        repository.put(widget.id, PlaceId(widget.id.value.toInt()))
        return false
    }

    override suspend fun update(place: PlaceId) {
        val widget = (repository.widgetAt(place) as? WidgetAtPlace.Found)?.widget ?: return
        val day = today()
        val activeLanguage = currentLanguage()
        val key = widget.pageKeyOn(day, activeLanguage)
        if (!repository.areasOf(widget.id, key).containsAll(phoneAreas)) return
        val days = WidgetDays(
            areas = phoneAreas,
            background = widget.recipe.toDesignTokens().bg.toArgb(),
            textColor = widget.recipe.textColorOnBackground().toArgb(),
            days = widget.daysAhead(day, activeLanguage),
        )
        repository.saveDays(widget.id, days)
    }

    override suspend fun showUpdates() = phoneWidgets.reload()

    override suspend fun cleanUp(repository: HomeWidgetRepository) {
        val picked = pickedIds() ?: return
        repository.keepCopies(NEWEST_COPIES_KEPT, picked)
    }

    private suspend fun keptCopies(): List<HomeWidget> {
        val copies = repository.widgets()
        val picked = pickedIds() ?: return copies
        return copies.filterIndexed { index, copy -> index < NEWEST_COPIES_KEPT || copy.id in picked }
    }

    private suspend fun pickedIds(): Set<HomeWidgetId>? = withTimeoutOrNull(PICKED_TIMEOUT) {
        suspendCancellableCoroutine { continuation ->
            phoneWidgets.findPicked { ids ->
                if (continuation.isActive) continuation.resume(ids?.map(::HomeWidgetId)?.toSet())
            }
        }
    }

    private fun HomeWidget.daysAhead(start: LocalDate, activeLanguage: String): List<WidgetDay> {
        val names = phoneDayNames(activeLanguage)
        val count = when (kind) {
            WidgetKind.MONTH, WidgetKind.PROGRESS -> DAYS_FOR_FULL_PAGES
            else -> DAYS_FOR_PIECES
        }
        return (-DAYS_BEFORE_TODAY until count).map { offset ->
            dayOf(start.plus(offset, DateTimeUnit.DAY), activeLanguage, names)
        }
    }

    private fun HomeWidget.dayOf(day: LocalDate, activeLanguage: String, names: DayNames): WidgetDay = WidgetDay(
        day = day,
        page = pageKeyOn(day, activeLanguage),
        texts = liveTextsOn(day),
        sentence = sentenceOn(day, names),
    )

    private fun HomeWidget.liveTextsOn(day: LocalDate): Map<LiveTextName, List<String>> = when (kind) {
        WidgetKind.DATE -> mapOf(
            LiveTextName.WEEKDAY to listOf("${day.dayOfWeek.isoDayNumber}"),
            LiveTextName.MONTH to listOf("${day.month.number}"),
            LiveTextName.DAY to "${day.day}".map { "$it" },
        )

        WidgetKind.COUNTDOWN -> mapOf(LiveTextName.DAYS_LEFT to "${daysLeftOn(day)}".map { "$it" })

        else -> emptyMap()
    }

    private fun HomeWidget.sentenceOn(day: LocalDate, names: DayNames): String = when (kind) {
        WidgetKind.CLOCK, WidgetKind.WEATHER -> ""

        WidgetKind.DATE ->
            "${names.weekdays[day.dayOfWeek.isoDayNumber - 1]}, ${day.day} ${names.months[day.month.number - 1]}"

        WidgetKind.COUNTDOWN -> {
            val daysLeft = daysLeftOn(day)
            "Countdown, $daysLeft ${countdownCaptionForVoice(daysLeft, textOn(day, BlockKind.CAPTION))}"
        }

        WidgetKind.MONTH -> "Month, ${textOn(day, BlockKind.CALENDAR)} ${day.day}, ${day.year}"

        WidgetKind.PROGRESS -> "Progress, ${textOn(day, BlockKind.RING)}% of ${day.year}"

        WidgetKind.QUOTE -> "Quote, ${textOn(day, BlockKind.HEADING)}"
    }

    private fun HomeWidget.textOn(day: LocalDate, kind: BlockKind): String =
        checkNotNull(recipe.blocks).blocksAt(day).find { it.kind == kind }?.value(0).orEmpty()
}
