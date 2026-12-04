package `in`.nijatva.unisearch.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import `in`.nijatva.unisearch.MainActivity
import `in`.nijatva.unisearch.R

class UnisearchWidgetProvider : AppWidgetProvider() {

    companion object {
        /** Redraws one widget after its configuration screen closes. */
        fun push(context: Context, widgetId: Int) {
            if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
            val manager = AppWidgetManager.getInstance(context)
            val provider = android.content.ComponentName(
                context, UnisearchWidgetProvider::class.java
            )
            UnisearchWidgetProvider().onUpdate(context, manager, intArrayOf(widgetId))
            manager.requestWidgetUpdate(provider, intArrayOf(widgetId))
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                widgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val views = RemoteViews(context.packageName, R.layout.widget_unisearch_bar).apply {
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
