package com.example.buscarwidget

import android.app.ActivityOptions
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/** Activity transparente que abre o alvo de pesquisa da instância tocada. */
class SearchTrampolineActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        launchSearch()
        finish()
    }

    private fun launchSearch() {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val targetPackage = if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            SearchConfig.getTargetPackage(this)
        } else {
            WidgetConfigStore.repository(this).get(appWidgetId).targetPackage
        }
        val searchIntent = AppRepository.buildSearchIntent(this, targetPackage)
        val options = ActivityOptions.makeCustomAnimation(
            this,
            R.anim.ios_activity_open,
            R.anim.ios_activity_close
        ).toBundle()

        if (searchIntent != null) {
            searchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { startActivity(searchIntent, options) }.isSuccess) return
        }

        Toast.makeText(this, R.string.error_app_not_found, Toast.LENGTH_SHORT).show()
        runCatching {
            startActivity(
                Intent(this, AppPickerActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                options
            )
        }
    }
}
