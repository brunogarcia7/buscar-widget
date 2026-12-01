package com.example.buscarwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

/**
 * Busca por voz funcional, acionada pelo microfone do widget.
 *
 * Fluxo nativo, sem serviços próprios:
 *   1. Abre o reconhecedor de voz do Android (RecognizerIntent).
 *   2. Encaminha o texto reconhecido ao mecanismo de busca já existente
 *      ([AppRepository.buildSearchIntentWithQuery]).
 *   3. Trata a indisponibilidade do reconhecedor com mensagem clara.
 *
 * Não requer RECORD_AUDIO: o reconhecedor do sistema captura o áudio.
 */
class VoiceSearchActivity : AppCompatActivity() {

    private val recognize =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val spoken = result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (spoken.isNotEmpty()) runSearch(spoken)
            }
            finish()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            Toast.makeText(this, R.string.voice_unavailable, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun runSearch(query: String) {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val targetPackage = if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            SearchConfig.getTargetPackage(this)
        } else {
            WidgetConfigStore.repository(this).get(appWidgetId).targetPackage
        }

        val searchIntent = AppRepository.buildSearchIntentWithQuery(this, targetPackage, query)
        if (searchIntent != null) {
            searchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { startActivity(searchIntent) }
                .onFailure {
                    Toast.makeText(this, R.string.error_app_not_found, Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, R.string.error_app_not_found, Toast.LENGTH_SHORT).show()
        }
    }
}
