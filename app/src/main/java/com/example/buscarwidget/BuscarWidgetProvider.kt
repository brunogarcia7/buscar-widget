package com.example.buscarwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle

/**
 * Provider do widget principal AuraSearch 2.0.
 *
 * Renderiza o perfil Pure Glass da instância através do [GlassWidgetComposer],
 * escolhendo o layout responsivo conforme o tamanho real. Reage a mudanças de
 * tamanho e limpa a configuração ao remover a instância.
 */
class BuscarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { update(context, appWidgetManager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        update(context, appWidgetManager, appWidgetId)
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
            GlassWidgetComposer.update(context, appWidgetManager, appWidgetId)
        }
    }
}
