package com.example.buscarwidget

import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Perfis visuais do widget AuraSearch 2.0 (referência: Pure Glass Design Kit).
 *
 * Cada perfil define o fundo da pílula, os ícones (lupa/microfone já tingidos),
 * a divisória, a cor do texto placeholder e se é o modo circular (só lupa).
 *
 * Os nomes antigos (GLASS_LIGHT, GLASS_DARK, FROSTED, SOLID_LIGHT) foram
 * mantidos como ALIASES no SearchConfig para não quebrar widgets já salvos.
 *
 * @property labelRes      nome exibido na seleção
 * @property background    drawable de fundo da pílula/círculo
 * @property searchIcon    lupa (já tingida)
 * @property micIcon       microfone (já tingido)
 * @property divider       drawable da divisória vertical
 * @property placeholderColor cor do texto "Pesquisar..."
 * @property iconOnly      true = modo circular (sem texto/mic)
 */
enum class WidgetStyle(
    @StringRes val labelRes: Int,
    @DrawableRes val background: Int,
    @DrawableRes val searchIcon: Int,
    @DrawableRes val micIcon: Int,
    @ColorInt val dividerColor: Int,
    @ColorInt val placeholderColor: Int,
    val iconOnly: Boolean = false
) {
    /** Pure White — pílula branca quase opaca, conteúdo escuro. */
    PURE_WHITE(
        labelRes = R.string.profile_pure_white,
        background = R.drawable.profile_pure_white,
        searchIcon = R.drawable.ic_search_dark,
        micIcon = R.drawable.ic_mic_dark,
        dividerColor = 0x33000000,
        placeholderColor = 0xFF6B6B70.toInt()
    );

    companion object {
        /** Ordem de exibição na seleção. */
        fun ordered(): List<WidgetStyle> = entries.toList()

        /** Perfil padrão. */
        fun default(): WidgetStyle = PURE_WHITE
    }
}
