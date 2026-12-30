package com.simpleworship.app.data.model


data class MotionPreset(
    val id: String,
    val label: String,
    val category: MotionCategory,
    val defaultDurationMs: Int,
    val description: String
)

object MotionRegistry {

    val NONE = MotionPreset(
        id = "none",
        label = "None",
        category = MotionCategory.NONE,
        defaultDurationMs = 0,
        description = "Tanpa animasi (cut instan)"
    )

    val PRAISE_PRESETS = listOf(
        MotionPreset("cartoon-beat-up", "Cartoon Beat-Up", MotionCategory.PRAISE, 360, "Squash & stretch ala kartun 2D"),
        MotionPreset("punch-pop", "Punch Pop", MotionCategory.PRAISE, 320, "Pop cepat dengan bounce ala CapCut"),
        MotionPreset("kinetic-slide-up", "Kinetic Slide Up", MotionCategory.PRAISE, 300, "Naik tegas dari bawah"),
        MotionPreset("beat-pulse-glow", "Beat Pulse Glow", MotionCategory.PRAISE, 380, "Denyut scale halus + glow"),
        MotionPreset("type-snap-line", "Type Snap Line", MotionCategory.PRAISE, 260, "Snap cepat per baris"),
        MotionPreset("split-reveal", "Split Reveal", MotionCategory.PRAISE, 340, "Membuka dari tengah"),
        MotionPreset("spring-slam", "Spring Slam", MotionCategory.PRAISE, 360, "Hentakan spring pendek"),
        MotionPreset("rubber-flip", "Rubber Flip", MotionCategory.PRAISE, 350, "Tilt 3D tipis lalu mengunci"),
        MotionPreset("staircase-cascade", "Staircase Cascade", MotionCategory.PRAISE, 400, "Masuk berjenjang diagonal"),
        MotionPreset("flash-accent", "Flash Accent", MotionCategory.PRAISE, 280, "Snap cepat dengan aksen kilat"),
        MotionPreset("zoom-whip", "Zoom Whip", MotionCategory.PRAISE, 300, "Zoom pendek berarah"),
        MotionPreset("eq-bounce", "EQ Bounce", MotionCategory.PRAISE, 340, "Micro-lift berirama"),
        MotionPreset("hop-in", "Hop In", MotionCategory.PRAISE, 360, "Loncatan pendek yang playful"),
        MotionPreset("drop-squash", "Drop Squash", MotionCategory.PRAISE, 380, "Jatuh dari atas lalu membal"),
        MotionPreset("elastic-slide", "Elastic Slide", MotionCategory.PRAISE, 400, "Geser samping elastis"),
        MotionPreset("stamp-hit", "Stamp Hit", MotionCategory.PRAISE, 250, "Hantam cepat ala stempel"),
        MotionPreset("tilt-pop", "Tilt Pop", MotionCategory.PRAISE, 320, "Pop dengan sedikit rotasi"),
        MotionPreset("energetic-zoom", "Energetic Zoom", MotionCategory.PRAISE, 300, "Scale cepat untuk chorus")
    )

    val WORSHIP_PRESETS = listOf(
        MotionPreset("soft-breath-fade", "Soft Breath Fade", MotionCategory.WORSHIP, 800, "Fade pelan dengan drift tipis"),
        MotionPreset("candlelight-blur", "Candlelight Blur-In", MotionCategory.WORSHIP, 850, "Blur halus ke fokus penuh"),
        MotionPreset("horizon-glide", "Horizon Glide", MotionCategory.WORSHIP, 900, "Geser horizontal sangat pelan"),
        MotionPreset("echo-verse-stack", "Echo Verse Stack", MotionCategory.WORSHIP, 750, "Transisi naik yang tenang"),
        MotionPreset("ken-burns-lyric", "Ken Burns Lyric", MotionCategory.WORSHIP, 1000, "Push sangat halus & sinematik"),
        MotionPreset("silk-curtain", "Silk Curtain", MotionCategory.WORSHIP, 850, "Reveal lembut seperti tirai"),
        MotionPreset("morning-mist", "Morning Mist", MotionCategory.WORSHIP, 950, "Fade naik perlahan & lapang"),
        MotionPreset("warm-vignette-drift", "Warm Vignette Drift", MotionCategory.WORSHIP, 1000, "Zoom mikro tanpa bounce"),
        MotionPreset("page-turn-whisper", "Page Turn Whisper", MotionCategory.WORSHIP, 750, "Cross-fade dengan shift tipis"),
        MotionPreset("hymn-float", "Hymn Float", MotionCategory.WORSHIP, 950, "Melayang mikro yang khidmat"),
        MotionPreset("quiet-line-swap", "Quiet Line Swap", MotionCategory.WORSHIP, 650, "Pergantian seamless tanpa flash"),
        MotionPreset("sanctuary-hold", "Sanctuary Hold", MotionCategory.WORSHIP, 1100, "Transisi keluar-masuk paling halus"),
        MotionPreset("cloud-rise", "Cloud Rise", MotionCategory.WORSHIP, 900, "Naik pelan seperti kabut"),
        MotionPreset("ember-glow", "Ember Glow", MotionCategory.WORSHIP, 850, "Masuk hangat dengan fade lembut"),
        MotionPreset("still-waters", "Still Waters", MotionCategory.WORSHIP, 1000, "Tenang dan stabil untuk ayat"),
        MotionPreset("soft-zoom-out", "Soft Zoom Out", MotionCategory.WORSHIP, 900, "Zoom out sangat tipis ke 1.0"),
        MotionPreset("gentle-drop", "Gentle Drop", MotionCategory.WORSHIP, 800, "Turun perlahan tanpa hentakan"),
        MotionPreset("veil-dissolve", "Veil Dissolve", MotionCategory.WORSHIP, 850, "Dissolve murni yang bersih")
    )

    val ALL: List<MotionPreset> = listOf(NONE) + PRAISE_PRESETS + WORSHIP_PRESETS

    fun byId(id: String): MotionPreset = ALL.firstOrNull { it.id == id } ?: NONE

    fun byCategory(category: MotionCategory): List<MotionPreset> = when (category) {
        MotionCategory.NONE -> listOf(NONE)
        MotionCategory.PRAISE -> PRAISE_PRESETS
        MotionCategory.WORSHIP -> WORSHIP_PRESETS
    }
}