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

    // Caracteres não reservados (RFC 3986): não precisam de codificação.
    private val UNRESERVED =
        ('A'..'Z') + ('a'..'z') + ('0'..'9') + listOf('-', '_', '.', '~')

    fun build(rawQuery: String): String = BASE + encode(rawQuery.trim())

    private fun encode(value: String): String {
        val out = StringBuilder()
        for (byte in value.toByteArray(Charsets.UTF_8)) {
            val ch = byte.toInt().toChar()
            if (byte in 0..127 && ch in UNRESERVED) {
                out.append(ch)
            } else {
                out.append('%')
                out.append("%02X".format(byte.toInt() and 0xFF))
            }
        }
        return out.toString()
    }
}
