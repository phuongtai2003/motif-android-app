package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import androidx.core.os.BundleCompat
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.nextChangeOfWeather
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.rule.weatherAt
import dev.taiphuong.motif.domain.widget.rule.weatherCity
import dev.taiphuong.motif.feature.widget.impl.ACTION_ADDED
import dev.taiphuong.motif.feature.widget.impl.EXTRA_HOME_WIDGET
import dev.taiphuong.motif.feature.widget.impl.HomeWidgetReceiver
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.LocalDate

private val QUESTION_OPEN_TIMEOUT = 2.seconds
private val QUESTION_STAY_TIME = 500.milliseconds

internal class AndroidHomeScreen(
    private val context: Context,
    private val repository: HomeWidgetRepository,
    private val views: WidgetViews,
    private val nextDayAlarm: NextDayAlarm,
    private val isInFront: StateFlow<Boolean> = MutableStateFlow(true),
    private val today: () -> LocalDate = ::today,
    private val now: () -> Instant = Clock.System::now,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : HomeScreen {
    private val receiver = ComponentName(context, HomeWidgetReceiver::class.java)
    private val managerOrNull: AppWidgetManager? = AppWidgetManager.getInstance(context)
    private val manager: AppWidgetManager get() = checkNotNull(managerOrNull) { "This phone has no widgets." }
    private val oneUpdateAtATime = Mutex()

    override val kinds: Set<WidgetKind> =
        if (managerOrNull != null) WidgetKind.entries.toSet() else emptySet()

    override val language: String get() = phoneLanguage()

    override val widgetsLoadForecasts: Boolean = false

    override fun weatherNow(city: City, forecast: Forecast?): WeatherTexts =
        weatherAt(now(), forecast, city, phoneUsesFahrenheit(), context.phoneUsesTwelveHours())

    override suspend fun places(): Map<PlaceId, Set<WidgetArea>> = withContext(dispatcher) {
        manager.getAppWidgetIds(receiver).associate { PlaceId(it) to areasOf(PlaceId(it)) }
    }

    override suspend fun askToAdd(widget: WidgetCopy, preview: WidgetPage): Boolean = withContext(dispatcher) {
        if (!manager.isRequestPinAppWidgetSupported) return@withContext false
        val placesBefore = placeIds()
        val extras = Bundle().apply {
            putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, views.preview(widget, preview))
        }
        val accepted = try {
            manager.requestPinAppWidget(receiver, extras, answerIntent(widget.id))
        } catch (_: IllegalStateException) {
            false
        }
        if (!accepted) return@withContext false
        didQuestionStay() || hasNewPlace(placesBefore)
    }

    override suspend fun update(place: PlaceId) = withContext(dispatcher) {
        nextDayAlarm.schedule()
        oneUpdateAtATime.withLock {
            val contents = when (val found = repository.widgetAt(place)) {
                is WidgetAtPlace.Found -> {
                    val day = today()
                    views.bestFirst(found.widget, pagesOf(found.widget, place, day), day, weatherOf(found.widget))
                }

                WidgetAtPlace.None -> sequenceOf(views.empty())

                WidgetAtPlace.NotReadable -> return@withLock
            }
            showFirstThatFits(place, contents)
        }
    }

    override suspend fun showUpdates() = Unit

    private suspend fun weatherOf(widget: WidgetCopy): WeatherTexts? {
        val city = widget.weatherCity ?: return null
        val forecast = repository.forecastOf(widget.id)
        nextDayAlarm.scheduleHour(nextChangeOfWeather(now(), forecast).toJavaInstant())
        return weatherNow(city, forecast)
    }

    private suspend fun didQuestionStay(): Boolean {
        val leftFront = withTimeoutOrNull(QUESTION_OPEN_TIMEOUT) { isInFront.first { !it } } != null
        if (!leftFront) return false
        val returnedEarly = withTimeoutOrNull(QUESTION_STAY_TIME) { isInFront.first { it } } != null
        return !returnedEarly
    }

    private fun placeIds(): Set<Int> = manager.getAppWidgetIds(receiver).toSet()

    private fun hasNewPlace(before: Set<Int>): Boolean = placeIds().any { it !in before }

    private fun showFirstThatFits(place: PlaceId, contents: Sequence<RemoteViews>) {
        for (content in contents) {
            try {
                return manager.updateAppWidget(place.value, content)
            } catch (_: IllegalArgumentException) {
                continue
            }
        }
    }

    private fun answerIntent(id: HomeWidgetId): PendingIntent = PendingIntent.getBroadcast(
        context,
        id.value.toInt(),
        Intent(context, HomeWidgetReceiver::class.java).setAction(ACTION_ADDED).putExtra(EXTRA_HOME_WIDGET, id.value),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
    )

    private suspend fun pagesOf(widget: WidgetCopy, place: PlaceId, day: LocalDate): List<DecodedPage> {
        val key = widget.pageKeyOn(day, language)
        val drawnAreas = repository.areasOf(widget.id, key)
        val reportedAreas = areasOf(place).ifEmpty { drawnAreas }
        return reportedAreas
            .mapNotNull { drawnAreas.nearestTo(it) }
            .distinct()
            .mapNotNull { decodeOrDelete(widget.id, it, key) }
    }

    private suspend fun decodeOrDelete(id: HomeWidgetId, area: WidgetArea, key: PageKey): DecodedPage? {
        val page = repository.page(id, area, key) ?: return null
        val picture = page.decodedPicture()
        if (picture != null) return DecodedPage(page, picture)
        repository.deletePage(id, area, key)
        return null
    }

    private fun Set<WidgetArea>.nearestTo(area: WidgetArea): WidgetArea? =
        minByOrNull { abs(it.width - area.width) + abs(it.height - area.height) }

    private fun areasOf(place: PlaceId): Set<WidgetArea> {
        val options = manager.getAppWidgetOptions(place.value)
        val sizes = BundleCompat
            .getParcelableArrayList(options, AppWidgetManager.OPTION_APPWIDGET_SIZES, SizeF::class.java)
            .orEmpty()
        return sizes.ifEmpty { options.uprightAndTurnedSizes() }
            .filter { it.width >= 1f && it.height >= 1f }
            .map { WidgetArea(it.width.roundToInt(), it.height.roundToInt()) }
            .fold(emptySet()) { areas, area -> if (areas.any { it.isAlmost(area) }) areas else areas + area }
    }

    private fun WidgetArea.isAlmost(other: WidgetArea): Boolean =
        abs(width - other.width) <= 1 && abs(height - other.height) <= 1

    private fun Bundle.uprightAndTurnedSizes(): List<SizeF> = listOf(
        sizeOf(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT),
        sizeOf(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT),
    )

    private fun Bundle.sizeOf(width: String, height: String) =
        SizeF(getInt(width).toFloat(), getInt(height).toFloat())
}
