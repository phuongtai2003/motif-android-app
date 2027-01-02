package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.SizeF
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import dev.taiphuong.motif.core.render.textColorOnBackground
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.recipeOn
import dev.taiphuong.motif.domain.widget.rule.weatherWithoutForecast
import dev.taiphuong.motif.feature.widget.impl.R
import kotlinx.datetime.LocalDate

private const val MAX_WIDGET_SIZES = 16
private const val SMALLER_SCALE = 0.7f

internal class DecodedPage(val page: WidgetPage, val picture: Bitmap)

internal fun WidgetPage.decodedPicture(): Bitmap? = BitmapFactory.decodeByteArray(picture, 0, picture.size)

internal fun pagesWithinLimit(pages: List<DecodedPage>, screenWidth: Int, screenHeight: Int): List<DecodedPage> {
    val isTurned = screenWidth > screenHeight
    val widestFirst = pages.sortedByDescending { it.page.area.width.toFloat() / it.page.area.height }
    var pixelsLeft = screenWidth.toLong() * screenHeight * 3 / 2
    return (if (isTurned) widestFirst else widestFirst.reversed())
        .filter {
            val pixels = it.picture.width.toLong() * it.picture.height
            val fits = pixels <= pixelsLeft
            if (fits) pixelsLeft -= pixels
            fits
        }
        .take(MAX_WIDGET_SIZES)
}

private fun List<DecodedPage>.smaller(): List<DecodedPage>? =
    if (size > 1) dropLast(1) else single().scaledDown()?.let(::listOf)

private fun DecodedPage.scaledDown(): DecodedPage? {
    val width = (picture.width * SMALLER_SCALE).toInt()
    val height = (picture.height * SMALLER_SCALE).toInt()
    if (width == 0 || height == 0) return null
    return DecodedPage(page, Bitmap.createScaledBitmap(picture, width, height, true))
}

internal class WidgetViews(private val context: Context) {
    fun empty(): RemoteViews = message(R.string.widget_make_in_motif)

    fun preview(widget: WidgetCopy, page: WidgetPage): RemoteViews? {
        val picture = page.decodedPicture() ?: return null
        return root(R.layout.widget_root, picture.getPixel(0, 0)).apply {
            setImageViewBitmap(R.id.picture, picture)
            setContentDescription(android.R.id.background, widget.title)
        }
    }

    fun bestFirst(
        widget: WidgetCopy,
        pages: List<DecodedPage>,
        day: LocalDate,
        weather: WeatherTexts? = null,
    ): Sequence<RemoteViews> {
        val screen = context.resources.displayMetrics
        val bestPages = pagesWithinLimit(pages, screen.widthPixels, screen.heightPixels).ifEmpty { null }
        return generateSequence(bestPages) { it.smaller() }.map { pagesView(widget, it, day, weather) } +
            openMotifOnce(widget, day)
    }

    private fun pagesView(
        widget: WidgetCopy,
        pages: List<DecodedPage>,
        day: LocalDate,
        weather: WeatherTexts?,
    ): RemoteViews =
        if (pages.size == 1) {
            pageView(widget, pages.single(), day, weather)
        } else {
            RemoteViews(pages.associate { it.page.sizeInDp() to pageView(widget, it, day, weather) })
        }

    fun pageView(
        widget: WidgetCopy,
        decoded: DecodedPage,
        day: LocalDate,
        weather: WeatherTexts? = null,
    ): RemoteViews {
        val area = decoded.page.area
        val shownWeather = weather ?: (widget as? HomeWidget)?.weatherWithoutForecast()
        return root(R.layout.widget_root, decoded.picture.getPixel(0, 0)).apply {
            setContentDescription(android.R.id.background, context.descriptionOf(widget, day, shownWeather))
            setViewLayoutWidth(R.id.page, area.width.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            setViewLayoutHeight(R.id.page, area.height.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            setImageViewBitmap(R.id.picture, decoded.picture)
            removeAllViews(R.id.texts)
            if (widget is HomeWidget) {
                decoded.page.texts.forEach {
                    addView(R.id.texts, context.writtenText(it, widget, area, day, shownWeather))
                }
            }
        }
    }

    private fun openMotifOnce(widget: WidgetCopy, day: LocalDate): RemoteViews {
        val recipe = widget.recipeOn(day) ?: return message(R.string.widget_open_motif_once)
        return message(
            text = R.string.widget_open_motif_once,
            background = recipe.toDesignTokens().bg.toArgb(),
            textColor = recipe.textColorOnBackground().toArgb(),
        )
    }

    private fun message(
        text: Int,
        background: Int = context.getColor(R.color.widget_empty_background),
        textColor: Int = context.getColor(R.color.widget_empty_text),
    ): RemoteViews = root(R.layout.widget_message, background).apply {
        setTextViewText(R.id.message, context.getString(text))
        setTextColor(R.id.message, textColor)
    }

    private fun root(layout: Int, background: Int): RemoteViews = RemoteViews(context.packageName, layout).apply {
        setInt(android.R.id.background, "setBackgroundColor", background)
        setViewOutlinePreferredRadiusDimen(
            android.R.id.background,
            android.R.dimen.system_app_widget_background_radius,
        )
        openAppIntent(context)?.let { setOnClickPendingIntent(android.R.id.background, it) }
    }

    private fun WidgetPage.sizeInDp() = SizeF(area.width.toFloat(), area.height.toFloat())
}
