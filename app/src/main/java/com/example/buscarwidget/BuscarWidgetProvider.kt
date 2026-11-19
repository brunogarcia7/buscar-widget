package com.example.buscarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.RemoteViews

/**
 * Provider do widget AuraSearch 2.0.
 *
 * Monta a barra de busca conforme o perfil ([WidgetStyle]): fundo, lupa,
 * microfone, divisória e cor do placeholder. Dois cliques distintos:
 *   - área de busca (lupa + texto) -> abre o app de busca (texto).
 *   - microfone -> busca por voz ([VoiceSearchActivity]).
 */
class BuscarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_aura)
        val style = SearchConfig.getWidgetStyle(context)

        // Aparência do perfil.
        views.setInt(R.id.widget_pill, "setBackgroundResource", style.background)
        views.setImageViewResource(R.id.widget_icon, style.searchIcon)

        if (style.iconOnly) {
            // Modo circular: só a lupa, sem texto/divisória/microfone.
            views.setViewVisibility(R.id.widget_label, View.GONE)
            views.setViewVisibility(R.id.widget_divider, View.GONE)
            views.setViewVisibility(R.id.widget_mic, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_label, View.VISIBLE)
            views.setViewVisibility(R.id.widget_divider, View.VISIBLE)
            views.setViewVisibility(R.id.widget_mic, View.VISIBLE)
            views.setTextColor(R.id.widget_label, style.placeholderColor)
            views.setImageViewResource(R.id.widget_mic, style.micIcon)
            views.setInt(R.id.widget_divider, "setBackgroundColor", style.dividerColor)
        }

        // Clique da área de busca (texto) -> trampolim de busca.
        val searchPi = PendingIntent.getActivity(
            context,
            appWidgetId * 10,
            Intent(context, SearchTrampolineActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                data = Uri.parse("aura://search/$appWidgetId")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_search_area, searchPi)
        // No modo circular, a lupa toda abre a busca.
        views.setOnClickPendingIntent(R.id.widget_pill, searchPi)

        // Clique do microfone -> busca por voz.
        val voicePi = PendingIntent.getActivity(
            context,
            appWidgetId * 10 + 1,
            Intent(context, VoiceSearchActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                data = Uri.parse("aura://voice/$appWidgetId")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_mic, voicePi)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
