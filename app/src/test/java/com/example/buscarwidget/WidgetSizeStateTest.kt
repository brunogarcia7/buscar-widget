package com.example.buscarwidget

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Define a seleção de estado responsivo do widget a partir da largura real
 * (dp) informada pelo launcher. Dimensões de referência do Pure Glass Design
 * Kit: Compacto 200, Pequeno 240, Médio 280, Grande 320.
 */
class WidgetSizeStateTest {

    @Test
    fun `very narrow width selects compact`() {
        assertEquals(WidgetSizeState.COMPACT, WidgetSizeState.forWidthDp(150))
        assertEquals(WidgetSizeState.COMPACT, WidgetSizeState.forWidthDp(200))
        assertEquals(WidgetSizeState.COMPACT, WidgetSizeState.forWidthDp(239))
    }

    @Test
    fun `small range selects small`() {
        assertEquals(WidgetSizeState.SMALL, WidgetSizeState.forWidthDp(240))
        assertEquals(WidgetSizeState.SMALL, WidgetSizeState.forWidthDp(279))
    }

    @Test
    fun `medium range selects medium`() {
        assertEquals(WidgetSizeState.MEDIUM, WidgetSizeState.forWidthDp(280))
        assertEquals(WidgetSizeState.MEDIUM, WidgetSizeState.forWidthDp(319))
    }

    @Test
    fun `wide range selects large`() {
        assertEquals(WidgetSizeState.LARGE, WidgetSizeState.forWidthDp(320))
        assertEquals(WidgetSizeState.LARGE, WidgetSizeState.forWidthDp(640))
    }

    @Test
    fun `unknown width falls back to medium`() {
        assertEquals(WidgetSizeState.MEDIUM, WidgetSizeState.forWidthDp(0))
        assertEquals(WidgetSizeState.MEDIUM, WidgetSizeState.forWidthDp(-1))
    }
}
