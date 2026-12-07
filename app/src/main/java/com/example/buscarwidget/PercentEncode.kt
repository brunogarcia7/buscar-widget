package com.example.buscarwidget

/**
 * Percent-encoding determinístico (RFC 3986), independente do Android para ser
 * testável em JVM. Espaço vira %20. Usado pelas URLs de busca.
 */
object PercentEncode {

    private val UNRESERVED =
        ('A'..'Z') + ('a'..'z') + ('0'..'9') + listOf('-', '_', '.', '~')

    fun encode(value: String): String {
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
