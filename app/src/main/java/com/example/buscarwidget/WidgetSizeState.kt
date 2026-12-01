package com.example.buscarwidget

/**
 * Estado responsivo do widget, escolhido pela largura real (dp) informada pelo
 * launcher. As faixas seguem as dimensões do Pure Glass Design Kit.
 *
 * O launcher continua decidindo o tamanho físico das células; aqui apenas
 * adaptamos o conteúdo (ícone, texto, paddings) ao espaço recebido.
 */
enum class WidgetSizeState {
    COMPACT,
    SMALL,
    MEDIUM,
    LARGE;

    companion object {
        /** Larguras de corte (dp) do Design Kit: 240, 280, 320. */
        fun forWidthDp(widthDp: Int): WidgetSizeState = when {
            widthDp <= 0 -> MEDIUM          // largura desconhecida: padrão seguro
            widthDp < 240 -> COMPACT
            widthDp < 280 -> SMALL
            widthDp < 320 -> MEDIUM
            else -> LARGE
        }
    }
}
