package com.example.buscarwidget

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Busca por voz FUNCIONAL, acionada pelo microfone do widget.
 *
 * Fluxo (100% nativo, sem serviços próprios):
 *   1. Abre o reconhecimento de voz do Android (RecognizerIntent).
 *   2. Recebe o texto falado e encaminha para o mecanismo de busca já usado
 *      pelo AuraSearch (AppRepository.buildSearchIntentWithQuery).
 *   3. Trata a indisponibilidade do reconhecedor com uma mensagem clara.
 *
 * Não precisa da permissão RECORD_AUDIO: o reconhecedor do sistema é quem
 * captura o áudio (ele roda no processo do app de voz, não no nosso).
 */
class VoiceSearchActivity : AppCompatActivity() {

    private val recognize =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val text = result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (text.isNotEmpty()) {
                    runSearch(text)
                }
            }
            finish()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startVoice()
    }

    private fun startVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt))
        }
        try {
            recognize.launch(intent)
        } catch (e: ActivityNotFoundException) {
            // Reconhecedor de voz indisponível no aparelho.
            Toast.makeText(this, R.string.voice_unavailable, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun runSearch(query: String) {
        val pkg = SearchConfig.getTargetPackage(this)
        val intent = AppRepository.buildSearchIntentWithQuery(this, pkg, query)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { startActivity(intent) }
                .onFailure {
                    Toast.makeText(this, R.string.error_app_not_found, Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, R.string.error_app_not_found, Toast.LENGTH_SHORT).show()
        }
    }
}
