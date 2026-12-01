package com.example.buscarwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Seleciona o PERFIL Pure Glass e o alvo de pesquisa.
 *
 * Aberta pelo ícone do app, edita os padrões globais. Aberta pelo launcher com
 * EXTRA_APPWIDGET_ID, configura apenas aquela instância, seguindo o contrato
 * oficial de Activity de configuração de App Widgets:
 * https://developer.android.com/develop/ui/views/appwidgets/configuration
 */
class AppPickerActivity : AppCompatActivity() {

    private lateinit var styleRow: LinearLayout
    private var animationsEnabled = true
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private var selectedProfile = GlassProfile.default()
    private var selectedTarget = SearchConfig.DEFAULT_PACKAGE

    private val isWidgetConfiguration: Boolean
        get() = appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_picker)

        appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val initial = if (isWidgetConfiguration) {
            WidgetConfigStore.repository(this).get(appWidgetId)
        } else {
            WidgetInstanceConfig(
                targetPackage = SearchConfig.getTargetPackage(this),
                style = SearchConfig.getWidgetStyle(this),
                profile = SearchConfig.getProfile(this)
            )
        }
        selectedProfile = initial.profile
        selectedTarget = initial.targetPackage

        if (isWidgetConfiguration) {
            val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(Activity.RESULT_CANCELED, result)
            findViewById<TextView>(R.id.configure_apply).apply {
                visibility = View.VISIBLE
                setOnClickListener { completeWidgetConfiguration() }
            }
        }

        applyWindowInsets()
        animationsEnabled = !isReduceMotionOn()
        applyBlur()
        setupProfilePicker()
        setupAppList()
        if (animationsEnabled) runEntranceAnimations()
    }

    /**
     * No targetSdk 35 o edge-to-edge é forçado: a janela ocupa a área das
     * barras de sistema. Somamos os insets ao padding de design do conteúdo
     * para que título e botão "Aplicar" não fiquem sob a status/navigation bar.
     * O fundo de vidro continua desenhando por trás das barras (intencional).
     */
    private fun applyWindowInsets() {
        val content = findViewById<View>(R.id.content)
        val baseTop = content.paddingTop
        val baseBottom = content.paddingBottom
        val baseLeft = content.paddingLeft
        val baseRight = content.paddingRight
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(
                left = baseLeft + bars.left,
                top = baseTop + bars.top,
                right = baseRight + bars.right,
                bottom = baseBottom + bars.bottom
            )
            insets
        }
    }

    private fun isReduceMotionOn(): Boolean =
        Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f

    private fun applyBlur() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            findViewById<View>(R.id.blur_backdrop).setRenderEffect(
                RenderEffect.createBlurEffect(90f, 90f, Shader.TileMode.CLAMP)
            )
        }
    }

    private fun runEntranceAnimations() {
        findViewById<View>(R.id.title).startAnimation(
            AnimationUtils.loadAnimation(this, R.anim.fade_slide_down)
        )
        val styleAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_slide_down)
            .apply { startOffset = 80 }
        findViewById<View>(R.id.style_header).startAnimation(styleAnimation)
        findViewById<View>(R.id.style_scroll).startAnimation(styleAnimation)

        val appAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_slide_down)
            .apply { startOffset = 140 }
        findViewById<View>(R.id.app_header).startAnimation(appAnimation)
    }

    private fun setupProfilePicker() {
        styleRow = findViewById(R.id.style_row)
        val inflater = LayoutInflater.from(this)

        GlassProfile.ordered().forEachIndexed { index, profile ->
            val chip = inflater.inflate(R.layout.item_style, styleRow, false)
            bindProfileChip(chip, profile)
            chip.isSelected = profile == selectedProfile

            val selectProfile = {
                selectedProfile = profile
                updateChipSelection(profile)
                if (!isWidgetConfiguration) {
                    SearchConfig.setProfile(this, profile)
                    refreshAllSearchWidgets(this)
                    Toast.makeText(this, R.string.style_saved, Toast.LENGTH_SHORT).show()
                }
            }
            if (animationsEnabled) {
                SpringPress.attach(chip) { selectProfile() }
            } else {
                chip.setOnClickListener { selectProfile() }
            }
            styleRow.addView(chip)

            if (animationsEnabled) {
                chip.alpha = 0f
                chip.translationY = 24f
                chip.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(120L + index * 60L)
                    .setDuration(420L)
                    .start()
            }
        }
    }

    private fun bindProfileChip(chip: View, profile: GlassProfile) {
        chip.findViewById<LinearLayout>(R.id.preview_pill)
            .setBackgroundResource(profile.background)
        chip.findViewById<ImageView>(R.id.preview_icon)
            .setImageResource(profile.searchIcon)
        chip.findViewById<TextView>(R.id.preview_label).apply {
            setTextColor(profile.placeholderColor)
            // Icon Only não mostra texto na prévia.
            visibility = if (profile.showsText) View.VISIBLE else View.GONE
        }
        chip.findViewById<TextView>(R.id.style_name).setText(profile.labelRes)
    }

    private fun updateChipSelection(selected: GlassProfile) {
        val profiles = GlassProfile.ordered()
        for (index in 0 until styleRow.childCount) {
            styleRow.getChildAt(index).isSelected = profiles[index] == selected
        }
    }

    private fun setupAppList() {
        val list = findViewById<RecyclerView>(R.id.app_list)
        val empty = findViewById<TextView>(R.id.empty_view)
        val apps = AppRepository.getSearchCapableApps(this)

        if (apps.isEmpty()) {
            list.visibility = View.GONE
            empty.visibility = View.VISIBLE
            return
        }

        list.layoutManager = LinearLayoutManager(this)
        list.adapter = AppListAdapter(apps, selectedTarget) { entry ->
            selectedTarget = entry.packageName
            if (!isWidgetConfiguration) {
                SearchConfig.setTargetPackage(this, entry.packageName)
                refreshAllSearchWidgets(this)
            }
            Toast.makeText(
                this,
                getString(R.string.picker_saved, entry.label),
                Toast.LENGTH_SHORT
            ).show()
        }

        if (animationsEnabled) {
            list.layoutAnimation = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_stagger)
            list.scheduleLayoutAnimation()
        }
    }

    private fun completeWidgetConfiguration() {
        val legacyStyle = WidgetConfigStore.repository(this).get(appWidgetId).style
        WidgetConfigStore.repository(this).save(
            appWidgetId,
            WidgetInstanceConfig(selectedTarget, legacyStyle, selectedProfile)
        )
        updateConfiguredWidget(appWidgetId)

        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(Activity.RESULT_OK, result)
        Toast.makeText(this, R.string.configure_widget_saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun updateConfiguredWidget(id: Int) {
        val manager = AppWidgetManager.getInstance(this)
        val providerName = manager.getAppWidgetInfo(id)?.provider?.className
        when (providerName) {
            ThinPillWidgetProvider::class.java.name ->
                ThinPillWidgetProvider.update(this, manager, id)
            else -> BuscarWidgetProvider.update(this, manager, id)
        }
    }

    private fun refreshAllSearchWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        manager.getAppWidgetIds(ComponentName(context, BuscarWidgetProvider::class.java))
            .forEach { BuscarWidgetProvider.update(context, manager, it) }
        manager.getAppWidgetIds(ComponentName(context, ThinPillWidgetProvider::class.java))
            .forEach { ThinPillWidgetProvider.update(context, manager, it) }
    }
}
