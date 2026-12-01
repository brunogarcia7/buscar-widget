package com.example.buscarwidget

import android.content.Context
import android.content.SharedPreferences

/**
 * Configuração persistida de uma instância específica do widget.
 *
 * - [style] continua guiando os widgets legados (pílula/fina) da base 1.3.x.
 * - [profile] guia o widget principal AuraSearch 2.0 (perfis Pure Glass).
 */
data class WidgetInstanceConfig(
    val targetPackage: String,
    val style: WidgetStyle,
    val profile: GlassProfile = GlassProfile.default()
)

/** Porta mínima de persistência, separada do Android para permitir testes JVM. */
interface PreferenceBackend {
    fun get(key: String): String?
    fun put(key: String, value: String)
    fun remove(keys: Set<String>)
}

/**
 * Repositório de configuração por [appWidgetId].
 *
 * Um widget sem configuração própria herda o estado global legado. Isso mantém
 * widgets instalados antes da versão 2.0 funcionando durante a migração.
 */
class WidgetConfigRepository(
    private val backend: PreferenceBackend,
    private val legacy: WidgetInstanceConfig
) {
    fun get(appWidgetId: Int): WidgetInstanceConfig {
        val target = backend.get(targetKey(appWidgetId)) ?: legacy.targetPackage
        val style = backend.get(styleKey(appWidgetId))
            ?.let { stored -> runCatching { WidgetStyle.valueOf(stored) }.getOrNull() }
            ?: legacy.style
        val profile = GlassProfile.fromStoredName(backend.get(profileKey(appWidgetId)))
        return WidgetInstanceConfig(targetPackage = target, style = style, profile = profile)
    }

    fun save(appWidgetId: Int, config: WidgetInstanceConfig) {
        backend.put(targetKey(appWidgetId), config.targetPackage)
        backend.put(styleKey(appWidgetId), config.style.name)
        backend.put(profileKey(appWidgetId), config.profile.name)
    }

    fun remove(appWidgetId: Int) {
        backend.remove(
            setOf(targetKey(appWidgetId), styleKey(appWidgetId), profileKey(appWidgetId))
        )
    }

    companion object {
        internal fun targetKey(appWidgetId: Int) = "widget.$appWidgetId.target"
        internal fun styleKey(appWidgetId: Int) = "widget.$appWidgetId.style"
        internal fun profileKey(appWidgetId: Int) = "widget.$appWidgetId.profile"
    }
}

/** Adaptador de SharedPreferences usado em produção. */
private class SharedPreferencesBackend(
    private val preferences: SharedPreferences
) : PreferenceBackend {
    override fun get(key: String): String? = preferences.getString(key, null)

    override fun put(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }

    override fun remove(keys: Set<String>) {
        preferences.edit().apply {
            keys.forEach(::remove)
        }.apply()
    }
}

/** Ponto de criação do repositório Android, preservando o fallback legado. */
object WidgetConfigStore {
    private const val INSTANCE_PREFS = "aura_widget_instances"

    fun repository(context: Context): WidgetConfigRepository {
        val appContext = context.applicationContext
        return WidgetConfigRepository(
            backend = SharedPreferencesBackend(
                appContext.getSharedPreferences(INSTANCE_PREFS, Context.MODE_PRIVATE)
            ),
            legacy = WidgetInstanceConfig(
                targetPackage = SearchConfig.getTargetPackage(appContext),
                style = SearchConfig.getWidgetStyle(appContext)
            )
        )
    }
}
