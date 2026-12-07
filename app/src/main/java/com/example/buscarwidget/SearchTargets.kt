package com.example.buscarwidget

/**
 * Registro de alvos de busca "especiais" (além dos navegadores detectados
 * dinamicamente). Cada alvo é identificado pelo pacote e sabe:
 *
 *  - [searchUrl]: deep link web que o app abre JÁ NA GUIA DE BUSCA (ou null se
 *    o app não expõe busca por URL — nesse caso só é possível abrir o app).
 *  - [queryParam]: como anexar um texto de voz à URL de busca (null = não dá).
 *
 * Mantido puro (sem Android) para permitir testes em JVM.
 *
 * Nota honesta: YouTube e YouTube Music têm URLs de busca públicas e estáveis
 * que o app intercepta como app link. Gemini, ChatGPT e Claude são apps
 * conversacionais, sem deep link público de busca — para eles o melhor
 * confiável é abrir o app (que abre no campo de entrada). Forçar uma tela
 * específica dependeria de esquemas internos que quebram em atualizações.
 */
object SearchTargets {

    data class Target(
        val packageName: String,
        /** URL de busca com placeholder {q} onde entra a query percent-encoded. */
        val searchUrlTemplate: String?
    ) {
        val supportsSearch: Boolean get() = searchUrlTemplate != null

        /** URL para abrir a guia de busca vazia (query em branco). */
        fun openSearchUrl(): String? = searchUrlTemplate?.replace("{q}", "")

        /** URL de busca já com a query (vinda da voz), percent-encoded. */
        fun searchUrlFor(rawQuery: String): String? {
            val template = searchUrlTemplate ?: return null
            return template.replace("{q}", PercentEncode.encode(rawQuery.trim()))
        }
    }

    const val PKG_YOUTUBE = "com.google.android.youtube"
    const val PKG_YOUTUBE_MUSIC = "com.google.android.apps.youtube.music"
    const val PKG_GEMINI = "com.google.android.apps.bard"
    const val PKG_CHATGPT = "com.openai.chatgpt"
    const val PKG_CLAUDE = "com.anthropic.claude"

    /**
     * Alvos especiais, na ordem em que devem aparecer. Apenas os instalados
     * entram na lista final (filtrado no AppRepository).
     */
    val all: List<Target> = listOf(
        Target(PKG_YOUTUBE, "https://www.youtube.com/results?search_query={q}"),
        Target(PKG_YOUTUBE_MUSIC, "https://music.youtube.com/search?q={q}"),
        Target(PKG_GEMINI, null),
        Target(PKG_CHATGPT, null),
        Target(PKG_CLAUDE, null)
    )

    private val byPackage: Map<String, Target> = all.associateBy { it.packageName }

    fun forPackage(packageName: String): Target? = byPackage[packageName]

    /** Pacotes que precisam ser declarados em <queries> do manifesto. */
    fun packages(): List<String> = all.map { it.packageName }
}
