package com.example.buscarwidget

import org.junit.Assert.assertEquals
import org.junit.Test

/** Verifica a construção da URL de busca usada no fallback da busca por voz. */
class SearchQueryUrlTest {

    @Test
    fun `encodes spaces and special characters`() {
        assertEquals(
            "https://www.google.com/search?q=caf%C3%A9%20quente",
            SearchQueryUrl.build("café quente")
        )
    }

    @Test
    fun `trims surrounding whitespace`() {
        assertEquals(
            "https://www.google.com/search?q=android",
            SearchQueryUrl.build("  android  ")
        )
    }

    @Test
    fun `encodes ampersand and plus`() {
        assertEquals(
            "https://www.google.com/search?q=a%20%26%20b%2Bc",
            SearchQueryUrl.build("a & b+c")
        )
    }
}
