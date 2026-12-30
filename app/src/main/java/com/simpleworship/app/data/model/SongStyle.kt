package com.simpleworship.app.data.model



enum class MotionCategory(val label: String) {
    NONE("None"),
    PRAISE("Praise"),
    WORSHIP("Worship")
}

enum class ShadowPreset(val label: String) {
    NONE("None"),
    SOFT("Soft"),
    STRONG("Strong")
}

data class MotionConfig(
    val category: MotionCategory = MotionCategory.NONE,
    val presetId: String = "none",
    val speed: Float = 1f,        // 0.7f (lambat) .. 1.4f (cepat)
    val intensity: Float = 0.65f  // 0.2f (halus) .. 1.0f (tegas)
)

data class FontStyleConfig(
    val fontId: String = "jakarta-sans",
    val weight: Int = 700,
    val trackingEm: Float = 0f,
    val shadowPreset: ShadowPreset = ShadowPreset.SOFT
)

data class SongVisualStyle(
    val motion: MotionConfig = MotionConfig(),
    val font: FontStyleConfig = FontStyleConfig()
)