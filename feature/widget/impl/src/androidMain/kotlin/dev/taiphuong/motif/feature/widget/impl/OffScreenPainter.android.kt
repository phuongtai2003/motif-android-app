package dev.taiphuong.motif.feature.widget.impl

import android.graphics.Bitmap
import dev.taiphuong.motif.core.render.widget.DayNames
import dev.taiphuong.motif.core.render.widget.HomeWidgetPage
import dev.taiphuong.motif.core.render.widget.LiveTexts
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.daysLeftOn
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.feature.widget.impl.homescreen.phoneDayNames
import dev.taiphuong.motif.feature.widget.impl.homescreen.phoneLanguage
import dev.taiphuong.motif.feature.widget.impl.homescreen.phoneLocale
import java.io.ByteArrayOutputStream
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.LocalDate

private const val BEST_QUALITY = 100
private val LONGEST_PICTURE = 3.seconds

internal class OffScreenPainter(
    private val display: OffScreenDisplay,
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val pngDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : WidgetPainter {
    override suspend fun paint(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? =
        withTimeoutOrNull(LONGEST_PICTURE) { pageOrNull(widget, area, day, LiveTexts()) }

    override suspend fun paintPreview(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage? =
        pageOrNull(widget, area, day, liveTexts = null)

    private suspend fun pageOrNull(
        widget: HomeWidget,
        area: WidgetArea,
        day: LocalDate,
        liveTexts: LiveTexts?,
    ): WidgetPage? = try {
        val locale = phoneLocale()
        val language = phoneLanguage(locale)
        val names = phoneDayNames(locale)
        val picture = draw(widget, area, day, liveTexts, names)
        WidgetPage(
            area = area,
            key = widget.pageKeyOn(day, language),
            texts = liveTexts?.all().orEmpty(),
            picture = withContext(pngDispatcher) { picture.toPng() },
        )
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: RuntimeException) {
        null
    }

    private suspend fun draw(
        widget: HomeWidget,
        area: WidgetArea,
        day: LocalDate,
        liveTexts: LiveTexts?,
        names: DayNames,
    ): Bitmap = withContext(mainDispatcher) {
        display.draw {
            HomeWidgetPage(
                recipe = widget.recipe,
                area = area,
                day = day,
                liveTexts = liveTexts,
                daysLeft = widget.daysLeftOn(day),
                names = names,
            )
        }
    }

    private fun Bitmap.toPng(): ByteArray {
        val readablePicture = copy(Bitmap.Config.ARGB_8888, false)
        val output = ByteArrayOutputStream()
        check(readablePicture.compress(Bitmap.CompressFormat.PNG, BEST_QUALITY, output)) { "No PNG was written." }
        return output.toByteArray()
    }
}
