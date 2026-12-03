package com.example.buscarwidget

import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Perfis visuais Pure Glass do widget principal AuraSearch 2.0.
 *
 * Todos os perfis vivem no MESMO widget; o usuário alterna entre eles na tela
 * de configuração. Nesta fase há apenas Pure White; Frosted, Silver Premium e
 * Icon Only entram na Fase F reutilizando esta estrutura.
 *
 * @property labelRes        nome exibido na seleção
 * @property background      drawable de fundo da pílula/círculo
 * @property searchIcon      lupa já tingida
 * @property micIcon         microfone já tingido
 * @property dividerDrawable divisória vertical (ImageView; nunca <View>)
 * @property placeholderColor cor do texto "Pesquisar…"
 * @property showsText       false = modo circular (somente lupa)
 */
enum class GlassProfile(
    @StringRes val labelRes: Int,
    @DrawableRes val background: Int,
    @DrawableRes val searchIcon: Int,
    @DrawableRes val micIcon: Int,
    @DrawableRes val dividerDrawable: Int,
    @ColorInt val placeholderColor: Int,
    val showsText: Boolean = true
) {
    PURE_WHITE(
        labelRes = R.string.profile_pure_white,
        background = R.drawable.profile_pure_white,
        searchIcon = R.drawable.ic_search_dark,
        micIcon = R.drawable.ic_mic_dark,
        dividerDrawable = R.drawable.divider_dark,
        placeholderColor = 0xFF6B6B70.toInt()
    ),

    /** Vidro fosco acinzentado com aro iluminado; conteúdo escuro. */
    FROSTED_GLASS(
        labelRes = R.string.profile_frosted_glass,
        background = R.drawable.profile_frosted,
        searchIcon = R.drawable.ic_search_dark,
        micIcon = R.drawable.ic_mic_dark,
        dividerDrawable = R.drawable.divider_dark,
        placeholderColor = 0xFF55585F.toInt()
    ),

    /** Prateado metálico; conteúdo escuro. */
    SILVER_PREMIUM(
        labelRes = R.string.profile_silver_premium,
        background = R.drawable.profile_silver,
        searchIcon = R.drawable.ic_search_dark,
        micIcon = R.drawable.ic_mic_dark,
        dividerDrawable = R.drawable.divider_dark,
        placeholderColor = 0xFF4A4D54.toInt()
    ),

    /** Vidro claro translúcido: deixa o wallpaper aparecer; conteúdo escuro. */
    GLASS_LIGHT(
        labelRes = R.string.profile_glass_light,
        background = R.drawable.profile_glass_light,
        searchIcon = R.drawable.ic_search_dark,
        micIcon = R.drawable.ic_mic_dark,
        dividerDrawable = R.drawable.divider_dark,
        placeholderColor = 0xFF1C1C1E.toInt()
    ),

    /** Vidro escuro/fumê translúcido: wallpaper por trás; conteúdo claro. */
    GLASS_DARK(
        labelRes = R.string.profile_glass_dark,
        background = R.drawable.profile_glass_dark,
        searchIcon = R.drawable.ic_search_light,
        micIcon = R.drawable.ic_mic_light,
        dividerDrawable = R.drawable.divider_light,
        placeholderColor = 0xFFF2F2F7.toInt()
    ),

    /** Botão circular de vidro; somente a lupa. */
    ICON_ONLY(
        labelRes = R.string.profile_icon_only,
        background = R.drawable.profile_icon_only,
        searchIcon = R.drawable.ic_search_dark,
        micIcon = R.drawable.ic_mic_dark,
        dividerDrawable = R.drawable.divider_dark,
        placeholderColor = 0xFF6B6B70.toInt(),
        showsText = false
    );

    companion object {
        fun default(): GlassProfile = PURE_WHITE

        fun ordered(): List<GlassProfile> = entries.toList()

        fun fromStoredName(name: String?): GlassProfile {
            if (name.isNullOrEmpty()) return default()
            return runCatching { valueOf(name) }.getOrDefault(default())
        }
    }
}
