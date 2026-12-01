package com.example.buscarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews

/** Provider legado da pílula fina, preservado para instalações existentes. */
class ThinPillWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { update(context, appWidgetManager, it) }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val repository = WidgetConfigStore.repository(context)
        appWidgetIds.forEach(repository::remove)
    }

    companion object {
        internal fun update(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val style = WidgetConfigStore.repository(context).get(appWidgetId).style
            val views = RemoteViews(context.packageName, R.layout.widget_buscar_thin).apply {
                setInt(R.id.widget_pill, "setBackgroundResource", style.background)
                setImageViewResource(R.id.widget_icon, style.icon)
                setTextColor(R.id.widget_label, style.contentColor)
            }

            val launchIntent = Intent(context, SearchTrampolineActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = Uri.parse("aurasearch://thin/$appWidgetId")
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_pill, pendingIntent)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
