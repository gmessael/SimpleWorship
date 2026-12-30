package com.simpleworship.app.ui.theme

import androidx.compose.ui.text.font.FontFamily

data class FontPreset(
    val id: String,
    val label: String,
    val tag: String, // "Clean", "Praise", "Worship"
    val fontFamily: FontFamily,
    val cssFamily: String = "'Plus Jakarta Sans', sans-serif"
)

object FontRegistry {

    val PRESETS = listOf(
        FontPreset("jakarta-sans", "Jakarta Sans", "Clean", FontFamily.SansSerif, "'Plus Jakarta Sans', sans-serif"),
        FontPreset("dm-sans", "DM Sans", "Clean", FontFamily.SansSerif, "'DM Sans', sans-serif"),
        FontPreset("anton-display", "Bold Display", "Praise", FontFamily.SansSerif, "'Archivo Black', 'Impact', sans-serif"),
        FontPreset("condensed-impact", "Condensed", "Praise", FontFamily.SansSerif, "'Oswald', 'Barlow Condensed', sans-serif"),
        FontPreset("montserrat-italic", "Street Italic", "Praise", FontFamily.SansSerif, "'Montserrat', sans-serif"),
        FontPreset("fredoka-bold", "Playful Round", "Praise", FontFamily.SansSerif, "'Fredoka', sans-serif"),
        FontPreset("serif-editorial", "Editorial Serif", "Worship", FontFamily.Serif, "'Cinzel', 'Cormorant Garamond', serif"),
        FontPreset("classic-hymn", "Classic Hymn", "Worship", FontFamily.Serif, "'Playfair Display', serif"),
        FontPreset("mono-stage", "Stage Mono", "Clean", FontFamily.Monospace, "'Space Mono', monospace")
    )

    fun byId(id: String): FontPreset = PRESETS.firstOrNull { it.id == id } ?: PRESETS.first()
}