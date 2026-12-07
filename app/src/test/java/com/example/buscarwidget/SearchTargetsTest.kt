package com.example.buscarwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Contrato dos alvos de busca especiais (deep links e suporte a query). */
class SearchTargetsTest {

    @Test
    fun `youtube builds search url with encoded query`() {
        val target = SearchTargets.forPackage(SearchTargets.PKG_YOUTUBE)!!
        assertTrue(target.supportsSearch)
        assertEquals(
            "https://www.youtube.com/results?search_query=lofi%20beats",
            target.searchUrlFor("lofi beats")
        )
    }

    @Test
    fun `youtube music builds search url`() {
        val target = SearchTargets.forPackage(SearchTargets.PKG_YOUTUBE_MUSIC)!!
        assertEquals(
            "https://music.youtube.com/search?q=jazz",
            target.searchUrlFor("jazz")
        )
    }

    @Test
    fun `open search url has empty query`() {
        val yt = SearchTargets.forPackage(SearchTargets.PKG_YOUTUBE)!!
        assertEquals("https://www.youtube.com/results?search_query=", yt.openSearchUrl())
    }

    @Test
    fun `conversational apps do not support url search`() {
        listOf(
            SearchTargets.PKG_GEMINI,
            SearchTargets.PKG_CHATGPT,
            SearchTargets.PKG_CLAUDE
        ).forEach { pkg ->
            val target = SearchTargets.forPackage(pkg)!!
            assertFalse("$pkg não deveria suportar busca por URL", target.supportsSearch)
            assertNull(target.searchUrlFor("qualquer coisa"))
            assertNull(target.openSearchUrl())
        }
    }

    @Test
    fun `unknown package is not a special target`() {
        assertNull(SearchTargets.forPackage("com.example.desconhecido"))
    }

    @Test
    fun `all five special packages are registered`() {
        assertEquals(
            listOf(
                SearchTargets.PKG_YOUTUBE,
                SearchTargets.PKG_YOUTUBE_MUSIC,
                SearchTargets.PKG_GEMINI,
                SearchTargets.PKG_CHATGPT,
                SearchTargets.PKG_CLAUDE
            ),
            SearchTargets.packages()
        )
    }
}
