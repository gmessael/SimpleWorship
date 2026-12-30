package com.simpleworship.app.data.model

enum class MotionCategory(val label: String) {
    NONE("None"),
    PRAISE("Praise"),
    WORSHIP("Worship")
}

enum class ShadowPreset(val label: String) {
    NONE("None"),
    SOFT("Soft"),
    STRONG("Strong"),
    HARD_OFFSET("Hard 3D") // tambahan untuk style Pop Sticker / Youth / Chunky 3D
}

enum class TextBoxPreset(val label: String) {
    NONE("None"),
    PILL_SOLID("Box Warna"),   // ala Video 1 (Pop Sticker)
    TAPE_DARK("Tape Gelap")    // ala Typewriter Clip
}

data class MotionConfig(
    val category: MotionCategory = MotionCategory.NONE,
    val presetId: String = "none",
    val speed: Float = 1f,          // 0.7f (lambat) .. 1.4f (cepat)
    val intensity: Float = 0.65f,   // 0.2f (halus) .. 1.0f (tegas)
    val lineStaggerMs: Int = 110    // jeda masuk antar baris (0 = barengan)
)

data class FontStyleConfig(
    val fontId: String = "jakarta-sans",
    val weight: Int = 700,
    val trackingEm: Float = 0f,
    val shadowPreset: ShadowPreset = ShadowPreset.SOFT,
    val isAllCaps: Boolean = false,
    val isItalic: Boolean = false,
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#FFE047", // warna baris ke-2 / variasi (Bilingual / Chunky 3D)
    val boxPreset: TextBoxPreset = TextBoxPreset.NONE,
    val strokeWidthPx: Float = 0f,
    val strokeColorHex: String = "#1A1A1A",
    val skewTiltDeg: Float = 0f             // miring santai (Youth Playful / Pop Sticker)
)

data class SongVisualStyle(
    val motion: MotionConfig = MotionConfig(),
    val font: FontStyleConfig = FontStyleConfig()
)