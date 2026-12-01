package com.example.buscarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews

/**
 * Monta o widget principal AuraSearch 2.0 com o perfil Pure Glass escolhido,
 * escolhendo o layout responsivo pela largura real informada pelo launcher.
 *
 * Mantém-se dentro do contrato de RemoteViews: apenas troca de fundo, ícones,
 * cor de texto, visibilidade e PendingIntents.
 */
object GlassWidgetComposer {

    /** Layout responsivo para cada estado de tamanho. */
    fun layoutFor(state: WidgetSizeState): Int = when (state) {
        WidgetSizeState.COMPACT, WidgetSizeState.SMALL -> R.layout.widget_aura_compact
        WidgetSizeState.MEDIUM -> R.layout.widget_aura_medium
        WidgetSizeState.LARGE -> R.layout.widget_aura_large
    }

    fun update(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val config = WidgetConfigStore.repository(context).get(appWidgetId)
        val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
        val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val state = WidgetSizeState.forWidthDp(widthDp)
        val views = buildViews(context, appWidgetId, config.profile, state)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun buildViews(
        context: Context,
        appWidgetId: Int,
        profile: GlassProfile,
        state: WidgetSizeState
    ): RemoteViews {
        // Icon Only usa um layout circular próprio; os demais, as barras.
        val layoutRes = if (!profile.showsText) R.layout.widget_aura_icon else layoutFor(state)
        val views = RemoteViews(context.packageName, layoutRes).apply {
            setInt(R.id.widget_pill, "setBackgroundResource", profile.background)
            setImageViewResource(R.id.widget_icon, profile.searchIcon)
        }

        if (profile.showsText) {
            views.setImageViewResource(R.id.widget_mic, profile.micIcon)
            views.setTextColor(R.id.widget_label, profile.placeholderColor)
            // Microfone -> busca por voz.
            views.setOnClickPendingIntent(
                R.id.widget_mic,
                activityPendingIntent(
                    context,
                    appWidgetId,
                    requestCode = appWidgetId * 2 + 1,
                    target = VoiceSearchActivity::class.java,
                    scheme = "aurasearch://voice/$appWidgetId"
                )
            )
        }

        // Clique da pílula/círculo -> busca por texto.
        views.setOnClickPendingIntent(
            R.id.widget_pill,
            activityPendingIntent(
                context,
                appWidgetId,
                requestCode = appWidgetId * 2,
                target = SearchTrampolineActivity::class.java,
                scheme = "aurasearch://search/$appWidgetId"
            )
        )
        return views
    }

    private fun activityPendingIntent(
        context: Context,
        appWidgetId: Int,
        requestCode: Int,
        target: Class<*>,
        scheme: String
    ): PendingIntent {
        val intent = Intent(context, target).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            data = Uri.parse(scheme)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
