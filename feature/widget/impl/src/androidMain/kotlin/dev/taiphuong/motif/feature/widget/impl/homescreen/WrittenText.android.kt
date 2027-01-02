package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.widget.RemoteViews
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.rule.daysLeftOn
import dev.taiphuong.motif.feature.widget.impl.R
import kotlin.math.roundToInt
import kotlinx.datetime.LocalDate

private const val DIP = TypedValue.COMPLEX_UNIT_DIP
private const val BOLD_WEIGHT = 700
private const val WEEKDAY_FORMAT = "EEEE"
private const val MONTH_FORMAT = "LLLL"
private const val DAY_FORMAT = "d"
private val unroundedText =
    Paint(Paint.ANTI_ALIAS_FLAG).flags or Paint.LINEAR_TEXT_FLAG or Paint.SUBPIXEL_TEXT_FLAG
private val clockTexts = setOf(LiveTextName.TIME, LiveTextName.WEEKDAY, LiveTextName.MONTH, LiveTextName.DAY)
private val skyTexts = setOf(LiveTextName.SKY, LiveTextName.HOUR_SKY)

internal fun Context.writtenText(
    text: LiveText,
    widget: HomeWidget,
    area: WidgetArea,
    day: LocalDate,
    weather: WeatherTexts? = null,
): RemoteViews {
    val font = if (text.name in skyTexts) WrittenFont.SANS else widget.writtenFont()
    return RemoteViews(packageName, font.layoutFor(text)).apply {
        setTextViewTextSize(R.id.live, DIP, text.size)
        setTextColor(R.id.live, text.color)
        setFloat(R.id.live, "setLetterSpacing", text.letterSpacing / text.size)
        val plate = text.plate
        if (plate == null) {
            placeAlone(text, font.topOf(text, resources.displayMetrics.density), area)
        } else {
            placeOnPlate(text, plate, resources.displayMetrics.density)
        }
        when (text.name) {
            LiveTextName.TIME -> Unit

            LiveTextName.WEEKDAY -> setClockFormat(WEEKDAY_FORMAT)

            LiveTextName.MONTH -> setClockFormat(MONTH_FORMAT)

            LiveTextName.DAY -> setClockFormat(DAY_FORMAT)

            LiveTextName.DAYS_LEFT -> setTextViewText(R.id.live, "${widget.daysLeftOn(day)}")

            else -> {
                setInt(R.id.live, "setPaintFlags", unroundedText)
                setTextViewText(R.id.live, weather?.valueOf(text))
            }
        }
    }
}

private fun WeatherTexts.valueOf(text: LiveText): String? {
    val nextTime = hours.getOrNull(text.number)
    return when (text.name) {
        LiveTextName.TEMPERATURE -> temperature
        LiveTextName.HIGH_AND_LOW -> highAndLow
        LiveTextName.SKY -> sky
        LiveTextName.SOURCE -> source
        LiveTextName.HOUR -> nextTime?.hour
        LiveTextName.HOUR_SKY -> nextTime?.sky
        LiveTextName.HOUR_DEGREES -> nextTime?.degrees
        else -> null
    }
}

private fun RemoteViews.placeAlone(text: LiveText, top: Float, area: WidgetArea) {
    setViewLayoutMargin(R.id.live, RemoteViews.MARGIN_TOP, top, DIP)
    if (!text.isCentered) {
        setViewLayoutMargin(R.id.live, RemoteViews.MARGIN_LEFT, text.left, DIP)
        return
    }
    val center = text.left + text.width / 2f
    val roomOnEachSide = minOf(center, area.width - center)
    setViewLayoutMargin(R.id.live, RemoteViews.MARGIN_LEFT, center - roomOnEachSide, DIP)
    setViewLayoutWidth(R.id.live, roomOnEachSide * 2f, DIP)
    setInt(R.id.live, "setGravity", Gravity.CENTER_HORIZONTAL or Gravity.TOP)
}

private fun RemoteViews.placeOnPlate(text: LiveText, plate: TextPlate, density: Float) {
    setViewLayoutMargin(R.id.live, RemoteViews.MARGIN_LEFT, plate.left, DIP)
    setViewLayoutMargin(R.id.live, RemoteViews.MARGIN_TOP, plate.top, DIP)
    setViewLayoutHeight(R.id.live, plate.height, DIP)
    setInt(R.id.live, "setBackgroundColor", plate.color)
    setViewOutlinePreferredRadius(R.id.live, minOf(plate.radius, plate.height / 2f), DIP)
    setBoolean(R.id.live, "setClipToOutline", true)
    setInt(R.id.live, "setGravity", Gravity.CENTER_VERTICAL or Gravity.START)
    val padding = ((text.left - plate.left) * density).roundToInt()
    setViewPadding(R.id.live, padding, 0, padding, 0)
}

private fun RemoteViews.setClockFormat(format: String) {
    setCharSequence(R.id.live, "setFormat12Hour", format)
    setCharSequence(R.id.live, "setFormat24Hour", format)
}

private enum class WrittenFont(
    val family: String,
    val normalClock: Int,
    val boldClock: Int,
    val capitalsClock: Int,
    val normalText: Int,
    val boldText: Int,
) {
    SANS(
        family = "sans-serif",
        normalClock = R.layout.widget_clock_sans_normal,
        boldClock = R.layout.widget_clock_sans_bold,
        capitalsClock = R.layout.widget_clock_sans_capitals,
        normalText = R.layout.widget_text_sans_normal,
        boldText = R.layout.widget_text_sans_bold,
    ),
    SERIF(
        family = "serif",
        normalClock = R.layout.widget_clock_serif_normal,
        boldClock = R.layout.widget_clock_serif_bold,
        capitalsClock = R.layout.widget_clock_serif_capitals,
        normalText = R.layout.widget_text_serif_normal,
        boldText = R.layout.widget_text_serif_bold,
    ),
    MONO(
        family = "monospace",
        normalClock = R.layout.widget_clock_mono_normal,
        boldClock = R.layout.widget_clock_mono_bold,
        capitalsClock = R.layout.widget_clock_mono_capitals,
        normalText = R.layout.widget_text_mono_normal,
        boldText = R.layout.widget_text_mono_bold,
    ),
    ;

    fun layoutFor(text: LiveText): Int = when {
        text.name !in clockTexts -> if (text.isBold) boldText else normalText
        text.isCapitals -> capitalsClock
        text.isBold -> boldClock
        else -> normalClock
    }

    fun topOf(text: LiveText, density: Float): Float {
        val normal = Typeface.create(family, Typeface.NORMAL)
        val paint = Paint().apply {
            typeface = if (text.isBold || text.isCapitals) Typeface.create(normal, BOLD_WEIGHT, false) else normal
            textSize = text.size * density
        }
        return text.baseline + paint.fontMetricsInt.ascent / density
    }
}

private fun HomeWidget.writtenFont(): WrittenFont = when ((recipe.tokens["font"] as? TokenValue.Option)?.name) {
    "serif" -> WrittenFont.SERIF
    "mono" -> WrittenFont.MONO
    else -> WrittenFont.SANS
}
