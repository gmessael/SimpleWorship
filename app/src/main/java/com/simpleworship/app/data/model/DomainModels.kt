package com.simpleworship.app.data.model

enum class MediaCategory {
    IMAGE,
    VIDEO,
    ALERT,
    BUILT_IN_GRADIENT
}

enum class FontStyleOption(val label: String) {
    SANS_SERIF_BOLD("Sans-Serif Bold"),
    SERIF_CLASSIC("Serif Klasik"),
    CONDENSED("Condensed"),
    CUSTOM_TTF("Custom Font")
}

enum class TextPosition(val label: String) {
    CENTER("Tengah"),
    LOWER_THIRD("Bawah / Lower-Third")
}

enum class OutputResolution(val label: String, val shortLabel: String) {
    FHD_1080P("1080p Full HD • 16:9", "1080p"),
    HD_720P("720p HD • 16:9", "720p"),
    AUTO("Auto (Native Display)", "Auto")
}

data class DisplaySettings(
    val textColorHex: Long = 0xFFFFFFFF,
    val fontSizeSp: Int = 32,
    val fontStyle: FontStyleOption = FontStyleOption.SANS_SERIF_BOLD,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val textPosition: TextPosition = TextPosition.CENTER,
    val dropShadow: Boolean = true,
    val blackOutline: Boolean = false,
    val outputResolution: OutputResolution = OutputResolution.FHD_1080P,
    val backgroundDimmer: Float = 0.35f,
    val autoScaleText: Boolean = true,
    val transitionDurationMs: Int = 300,
    val setlistTitle: String = "Setlist Ibadah",
    val activeBackgroundId: Long = 1L,
    val visualStyle: SongVisualStyle = SongVisualStyle()
)

data class LivePresentationState(
    val isConnectedExternalDisplay: Boolean = false,
    val externalDisplayName: String = "Tidak Ada Layar",
    val currentSetlistItemIndex: Int = 0,
    val totalSetlistItems: Int = 0,
    val currentSongTitle: String = "",
    val currentSongSubtitle: String = "",
    val slides: List<String> = emptyList(),
    val currentSlideIndex: Int = 0,
    val isClearText: Boolean = false,
    val isBlackScreen: Boolean = false,
    val isFrozen: Boolean = false,
    val alertText: String = "",
    val isAlertActive: Boolean = false,
    val activeMediaUri: String = "builtin://sunset_hands",
    val activeMediaType: MediaCategory = MediaCategory.BUILT_IN_GRADIENT,
    val displaySettings: DisplaySettings = DisplaySettings(),
    val mediaRevision: Long = 0L,
    val visualStyle: SongVisualStyle = SongVisualStyle()
) {
    val currentText: String
        get() = slides.getOrNull(currentSlideIndex).orEmpty()

    val nextText: String
        get() = slides.getOrNull(currentSlideIndex + 1).orEmpty()
}
