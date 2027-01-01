package dev.taiphuong.motif.feature.widget.impl

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.util.SizeF
import android.view.View
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import java.io.ByteArrayOutputStream
import org.robolectric.Shadows.shadowOf

internal fun Context.placeWidget(place: PlaceId, vararg areas: WidgetArea) {
    val info = AppWidgetProviderInfo().apply {
        provider = ComponentName(this@placeWidget, HomeWidgetReceiver::class.java)
    }
    shadowOf(AppWidgetManager.getInstance(this)).addBoundWidget(place.value, info)
    resizeWidget(place, *areas)
}

internal fun Context.resizeWidget(place: PlaceId, vararg areas: WidgetArea) {
    val sizes = areas.map { SizeF(it.width.toFloat(), it.height.toFloat()) }
    val options = Bundle().apply {
        putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, ArrayList(sizes))
    }
    AppWidgetManager.getInstance(this).updateAppWidgetOptions(place.value, options)
}

internal fun Context.shownAt(place: PlaceId): View? =
    shadowOf(AppWidgetManager.getInstance(this)).getViewFor(place.value)

internal fun pngBytes(width: Int, height: Int): ByteArray {
    val output = ByteArrayOutputStream()
    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, output)
    return output.toByteArray()
}
