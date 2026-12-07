package com.example.buscarwidget

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build

/**
 * Representa um app instalado que pode ser escolhido pelo usuário.
 */
data class AppEntry(
    val label: String,
    val packageName: String,
    val icon: Drawable?
)

/**
 * Descobre, via Intents do Android, os NAVEGADORES instalados (+ o Pixel
 * Search) e sabe abrir cada um DIRETO NO CAMPO DE BUSCA.
 *
 * Por que só navegadores + Pixel Search?
 * A ação genérica ACTION_SEARCH puxava apps que não servem para busca
 * (Contatos, Drive, Gmail, Play Services, shims do sistema...). Para uma lista
 * limpa e previsível, filtramos por navegadores reais — apps que atendem
 * ACTION_VIEW de uma URL https com a categoria BROWSABLE — e incluímos o Pixel
 * Search por pacote.
 */
object AppRepository {

    /** Alvo especial: abre a gaveta de apps do launcher. */
    const val LAUNCHER_APP_SEARCH = "__launcher_app_search__"

    /**
     * Apps de busca "especiais" (não são navegadores BROWSABLE, mas fazem
     * pesquisa). Incluídos por pacote sempre que estiverem instalados.
     */
    private val EXTRA_SEARCH_PACKAGES = listOf(
        "com.google.android.googlequicksearchbox", // app Google (nativo)
        "rk.android.app.pixelsearch"               // Pixel Search
    ) + SearchTargets.packages()                   // YouTube, YT Music, Gemini, ChatGPT, Claude

    fun getSearchCapableApps(context: Context): List<AppEntry> {
        val pm = context.packageManager
        val resolved = LinkedHashMap<String, ResolveInfo>()

        // 1. Navegadores reais: ACTION_VIEW de https + categoria BROWSABLE.
        val browserProbe = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        for (info in queryActivities(pm, browserProbe)) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == context.packageName) continue
            resolved.putIfAbsent(pkg, info)
        }

        // 2. Apps de busca especiais (Pixel Search) por pacote, se instalados.
        for (pkg in EXTRA_SEARCH_PACKAGES) {
            if (resolved.containsKey(pkg)) continue
            val launch = pm.getLaunchIntentForPackage(pkg) ?: continue
            val match = queryActivities(pm, launch).firstOrNull() ?: continue
            resolved.putIfAbsent(pkg, match)
        }

        val apps = resolved.values
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                AppEntry(
                    label = info.loadLabel(pm).toString(),
                    packageName = pkg,
                    icon = runCatching { info.loadIcon(pm) }.getOrNull()
                )
            }
            .sortedBy { it.label.lowercase() }

        val launcherEntry = AppEntry(
            label = context.getString(R.string.launcher_app_search),
            packageName = LAUNCHER_APP_SEARCH,
            icon = null
        )
        return listOf(launcherEntry) + apps
    }

    /**
     * Monta o melhor Intent para abrir o app DIRETO NA BUSCA.
     *
     * Ordem de tentativa (do mais específico ao mais genérico):
     *   1. ACTION_WEB_SEARCH direcionado ao pacote, com query vazia — a maioria
     *      dos navegadores (Chrome, Brave, Firefox...) abre focando o campo de
     *      busca/endereço quando recebe esse intent.
     *   2. ACTION_SEARCH direcionado ao pacote — busca interna (Pixel Search).
     *   3. getLaunchIntentForPackage — abre o app normalmente (fallback).
     *
     * Retorna null se o pacote não estiver instalado/visível.
     */
    fun buildSearchIntent(context: Context, packageName: String): Intent? {
        val pm = context.packageManager

        if (packageName == LAUNCHER_APP_SEARCH) {
            return buildLauncherSearchIntent(pm)
        }

        // 0. Alvos especiais (YouTube, YT Music, Gemini, ChatGPT, Claude).
        SearchTargets.forPackage(packageName)?.let { target ->
            // YouTube / YT Music: abrem na guia de busca via deep link web.
            target.openSearchUrl()?.let { url ->
                val view = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    setPackage(packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (queryActivities(pm, view).isNotEmpty()) return view
            }
            // Conversacionais ou deep link indisponível: abre o app.
            return pm.getLaunchIntentForPackage(packageName)
        }

        // 1. Busca web focada no app escolhido (campo de busca em foco).
        //    Cobre navegadores (Chrome, Brave, Firefox...) e o app Google.
        //    query vazia = abre a tela de busca sem disparar resultados.
        val webSearch = Intent(Intent.ACTION_WEB_SEARCH).apply {
            setPackage(packageName)
            putExtra(SearchManager.QUERY, "")
        }
        if (queryActivities(pm, webSearch).isNotEmpty()) {
            return webSearch.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        }

        // 2. Busca interna do app (ex.: Pixel Search abre já na barra).
        val appSearch = Intent(Intent.ACTION_SEARCH).apply { setPackage(packageName) }
        resolveExplicit(pm, appSearch)?.let { return it }

        // 3. Assistente/busca por voz-texto (fallback para o app Google).
        val assist = Intent(Intent.ACTION_ASSIST).apply { setPackage(packageName) }
        resolveExplicit(pm, assist)?.let { return it }

        // 4. Último recurso: só abre o app.
        return pm.getLaunchIntentForPackage(packageName)
    }

    /**
     * Monta um Intent para PESQUISAR UM TEXTO (vindo da busca por voz) no app
     * escolhido. Ao contrário de [buildSearchIntent], aqui já levamos a query.
     *
     * Ordem:
     *   1. ACTION_WEB_SEARCH com a query, direcionado ao app (faz a busca).
     *   2. ACTION_VIEW de uma URL de busca do Google no app escolhido.
     *   3. ACTION_WEB_SEARCH genérico (qualquer app que resolva).
     */
    fun buildSearchIntentWithQuery(context: Context, packageName: String, query: String): Intent? {
        val pm = context.packageManager
        val text = query.trim()
        if (text.isEmpty()) return buildSearchIntent(context, packageName)
        if (packageName == LAUNCHER_APP_SEARCH) return buildLauncherSearchIntent(pm)

        // Alvos especiais: YouTube/YT Music buscam a query via deep link; os
        // conversacionais (sem busca por URL) apenas abrem o app.
        SearchTargets.forPackage(packageName)?.let { target ->
            target.searchUrlFor(text)?.let { url ->
                val view = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    setPackage(packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (queryActivities(pm, view).isNotEmpty()) return view
            }
            return pm.getLaunchIntentForPackage(packageName)
        }

        val webSearch = Intent(Intent.ACTION_WEB_SEARCH).apply {
            setPackage(packageName)
            putExtra(SearchManager.QUERY, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (queryActivities(pm, webSearch).isNotEmpty()) return webSearch

        val view = Intent(Intent.ACTION_VIEW, Uri.parse(SearchQueryUrl.build(text))).apply {
            setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (queryActivities(pm, view).isNotEmpty()) return view

        val generic = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return generic.takeIf { it.resolveActivity(pm) != null }
    }

    /** Abre a gaveta de apps quando o launcher expõe ACTION_ALL_APPS. */
    private fun buildLauncherSearchIntent(pm: PackageManager): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val allApps = Intent(Intent.ACTION_ALL_APPS).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (allApps.resolveActivity(pm) != null) return allApps
        }

        val assist = Intent(Intent.ACTION_ASSIST).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return assist.takeIf { it.resolveActivity(pm) != null }
    }

    /** Converte uma intent com setPackage em intent EXPLÍCITA (classe exata). */
    private fun resolveExplicit(pm: PackageManager, intent: Intent): Intent? {
        val match = queryActivities(pm, intent).firstOrNull() ?: return null
        val activityInfo = match.activityInfo ?: return null
        return Intent(intent.action).apply {
            setClassName(activityInfo.packageName, activityInfo.name)
        }
    }

    private fun queryActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        }
    }
}
