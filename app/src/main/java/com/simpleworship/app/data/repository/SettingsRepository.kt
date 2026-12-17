package com.simpleworship.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.simpleworship.app.data.model.DisplaySettings
import com.simpleworship.app.data.model.FontStyleOption
import com.simpleworship.app.data.model.OutputResolution
import com.simpleworship.app.data.model.TextPosition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("simpleworship_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<DisplaySettings> = _settings.asStateFlow()

    private fun loadSettings(): DisplaySettings {
        val fontStyleName = prefs.getString("font_style", FontStyleOption.SANS_SERIF_BOLD.name)
        val textPositionName = prefs.getString("text_position", TextPosition.CENTER.name)
        val outputResName = prefs.getString("output_resolution", OutputResolution.FHD_1080P.name)

        return DisplaySettings(
            textColorHex = prefs.getLong("text_color_hex", 0xFFFFFFFF),
            fontSizeSp = prefs.getInt("font_size_sp", 32).coerceIn(18, 64),
            fontStyle = runCatching { FontStyleOption.valueOf(fontStyleName ?: "") }
                .getOrDefault(FontStyleOption.SANS_SERIF_BOLD),
            customFontPath = prefs.getString("custom_font_path", null),
            customFontName = prefs.getString("custom_font_name", null),
            textPosition = runCatching { TextPosition.valueOf(textPositionName ?: "") }
                .getOrDefault(TextPosition.CENTER),
            dropShadow = prefs.getBoolean("drop_shadow", true),
            blackOutline = prefs.getBoolean("black_outline", false),
            outputResolution = runCatching { OutputResolution.valueOf(outputResName ?: "") }
                .getOrDefault(OutputResolution.FHD_1080P),
            backgroundDimmer = prefs.getFloat("background_dimmer", 0.35f).coerceIn(0f, 1f),
            autoScaleText = prefs.getBoolean("auto_scale_text", true),
            transitionDurationMs = prefs.getInt("transition_duration_ms", 300),
            setlistTitle = prefs.getString("setlist_title", "Setlist Ibadah") ?: "Setlist Ibadah",
            activeBackgroundId = prefs.getLong("active_background_id", 1L)
        )
    }

    fun update(transform: (DisplaySettings) -> DisplaySettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putLong("text_color_hex", updated.textColorHex)
            .putInt("font_size_sp", updated.fontSizeSp)
            .putString("font_style", updated.fontStyle.name)
            .putString("custom_font_path", updated.customFontPath)
            .putString("custom_font_name", updated.customFontName)
            .putString("text_position", updated.textPosition.name)
            .putBoolean("drop_shadow", updated.dropShadow)
            .putBoolean("black_outline", updated.blackOutline)
            .putString("output_resolution", updated.outputResolution.name)
            .putFloat("background_dimmer", updated.backgroundDimmer)
            .putBoolean("auto_scale_text", updated.autoScaleText)
            .putInt("transition_duration_ms", updated.transitionDurationMs)
            .putString("setlist_title", updated.setlistTitle)
            .putLong("active_background_id", updated.activeBackgroundId)
            .apply()
    }
}
