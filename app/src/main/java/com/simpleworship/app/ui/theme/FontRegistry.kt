package com.simpleworship.app.ui.theme


import androidx.compose.ui.text.font.FontFamily

data class FontPreset(
    val id: String,
    val label: String,
    val tag: String, // "Clean", "Praise", "Worship"
    val fontFamily: FontFamily
)

object FontRegistry {

    val PRESETS = listOf(
        FontPreset("jakarta-sans", "Jakarta Sans", "Clean", FontFamily.SansSerif),
        FontPreset("dm-sans", "DM Sans", "Clean", FontFamily.SansSerif),
        FontPreset("anton-display", "Bold Display", "Praise", FontFamily.SansSerif),
        FontPreset("condensed-impact", "Condensed", "Praise", FontFamily.SansSerif),
        FontPreset("serif-editorial", "Editorial Serif", "Worship", FontFamily.Serif),
        FontPreset("classic-hymn", "Classic Hymn", "Worship", FontFamily.Serif),
        FontPreset("mono-stage", "Stage Mono", "Clean", FontFamily.Monospace)
    )

    fun byId(id: String): FontPreset = PRESETS.firstOrNull { it.id == id } ?: PRESETS.first()
}