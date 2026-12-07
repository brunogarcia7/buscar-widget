package com.example.buscarwidget

/**
 * Constrói a URL de busca do Google para uma consulta de texto (usada como
 * fallback da busca por voz quando o app alvo não aceita ACTION_WEB_SEARCH).
 *
 * Mantido puro (sem Android) para ser testável em JVM. Usa percent-encoding
 * determinístico (espaço vira %20), compatível com a maioria dos navegadores.
 */
object SearchQueryUrl {

    private const val BASE = "https://www.google.com/search?q="

    fun build(rawQuery: String): String = BASE + PercentEncode.encode(rawQuery.trim())
}
