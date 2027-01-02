package dev.taiphuong.motif.feature.widget.impl

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.impl.homescreen.NextDayAlarm
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

internal const val ACTION_NEXT_DAY = "dev.taiphuong.motif.feature.widget.NEXT_DAY"
internal const val ACTION_NEXT_HOUR = "dev.taiphuong.motif.feature.widget.NEXT_HOUR"
internal const val ACTION_ADDED = "dev.taiphuong.motif.feature.widget.ADDED"
internal const val EXTRA_HOME_WIDGET = "dev.taiphuong.motif.feature.widget.HOME_WIDGET"
private const val NO_HOME_WIDGET = 0L
private val LONGEST_RUN = 8.seconds

internal class HomeWidgetReceiver(private val dispatcher: CoroutineDispatcher = Dispatchers.Default) :
    AppWidgetProvider(),
    KoinComponent {
    private val repository: HomeWidgetRepository by inject()
    private val homeScreen: HomeScreen by inject()
    private val keepWidgetsRight: KeepWidgetsRight by inject()
    private val nextDayAlarm: NextDayAlarm by inject()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_ADDED -> showAdded(context, intent)

            ACTION_NEXT_HOUR -> runInBackground { keepWidgetsRight.showThisHour() }

            ACTION_NEXT_DAY,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
            -> runInBackground { keepWidgetsRight() }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        runInBackground { keepWidgetsRight.showThisHour() }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        runInBackground { keepWidgetsRight.showToday(PlaceId(appWidgetId)) }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        nextDayAlarm.cancelHours()
        runInBackground {
            repository.keepOnly { homeScreen.places().keys }
            keepWidgetsRight.showToday()
        }
    }

    override fun onDisabled(context: Context) {
        nextDayAlarm.cancel()
    }

    private fun showAdded(context: Context, intent: Intent) {
        val place = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val widget = intent.getLongExtra(EXTRA_HOME_WIDGET, NO_HOME_WIDGET)
        if (place == AppWidgetManager.INVALID_APPWIDGET_ID || widget == NO_HOME_WIDGET) return
        runInBackground {
            repository.put(HomeWidgetId(widget), PlaceId(place))
            keepWidgetsRight.showToday(PlaceId(place))
            goHome(context)
            keepWidgetsRight()
        }
    }

    private fun goHome(context: Context) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun runInBackground(work: suspend () -> Unit) {
        val broadcast: PendingResult? = goAsync()
        CoroutineScope(dispatcher).launch {
            try {
                withTimeoutOrNull(LONGEST_RUN) { work() }
            } finally {
                broadcast?.finish()
            }
        }
    }
}
