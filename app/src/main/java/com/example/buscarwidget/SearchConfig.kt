package com.example.buscarwidget

import android.content.Context

/**
 * Configuração central do widget de busca.
 *
 * Agora o app-alvo é DINÂMICO: o usuário escolhe na tela de configuração
 * ([AppPickerActivity]) e a escolha fica salva em SharedPreferences. Caso o
 * usuário ainda não tenha escolhido nada, usamos [DEFAULT_PACKAGE] como padrão.
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │  >>> PADRÃO DE FÁBRICA <<<                                             │
 * │  Para mudar o app aberto "de fábrica" (antes de o usuário escolher),  │
 * │  altere DEFAULT_PACKAGE. O usuário sempre pode sobrescrever pela tela │
 * │  de configuração.                                                     │
 * └─────────────────────────────────────────────────────────────────────┘
 */
object SearchConfig {

    /** Pacote usado enquanto o usuário não escolheu nada. */
    const val DEFAULT_PACKAGE: String = "rk.android.app.pixelsearch"

    private const val PREFS_NAME = "buscar_widget_prefs"
    private const val KEY_TARGET_PACKAGE = "target_package"
    private const val KEY_WIDGET_STYLE = "widget_style"
    private const val KEY_GLASS_PROFILE = "glass_profile"

    /**
     * Retorna o pacote do app que o widget deve abrir: o escolhido pelo
     * usuário ou, na ausência dele, o [DEFAULT_PACKAGE].
     */
    fun getTargetPackage(context: Context): String {
        return prefs(context).getString(KEY_TARGET_PACKAGE, DEFAULT_PACKAGE)
            ?: DEFAULT_PACKAGE
    }

    /** Salva o pacote escolhido pelo usuário. */
    fun setTargetPackage(context: Context, packageName: String) {
        prefs(context).edit()
            .putString(KEY_TARGET_PACKAGE, packageName)
            .apply()
    }

    /** Estilo visual do widget escolhido pelo usuário. */
    fun getWidgetStyle(context: Context): WidgetStyle {
        // Padrão SOLID_LIGHT: pílula branca quase opaca com lupa/texto escuros.
        // O vidro translúcido (GLASS_LIGHT) ficava invisível sobre papéis de
        // parede claros — no Android 15 o launcher não garante blur atrás do
        // widget, então o padrão precisa ter contraste próprio.
        val name = prefs(context).getString(KEY_WIDGET_STYLE, WidgetStyle.SOLID_LIGHT.name)
        return runCatching { WidgetStyle.valueOf(name!!) }.getOrDefault(WidgetStyle.SOLID_LIGHT)
    }

    /** Salva o estilo visual escolhido. */
    fun setWidgetStyle(context: Context, style: WidgetStyle) {
        prefs(context).edit().putString(KEY_WIDGET_STYLE, style.name).apply()
    }

    /**
     * Perfil Pure Glass padrão global do widget principal AuraSearch 2.0.
     *
     * Enquanto o usuário não escolheu um perfil, retorna [GlassProfile.default]
     * (Pure White). Instâncias individuais são resolvidas por
     * [WidgetConfigRepository]; este padrão alimenta o fallback legado.
     */
    fun getProfile(context: Context): GlassProfile =
        GlassProfile.fromStoredName(prefs(context).getString(KEY_GLASS_PROFILE, null))

    /** Salva o perfil Pure Glass padrão global. */
    fun setProfile(context: Context, profile: GlassProfile) {
        prefs(context).edit().putString(KEY_GLASS_PROFILE, profile.name).apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
