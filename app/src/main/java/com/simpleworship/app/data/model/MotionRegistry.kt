package com.simpleworship.app.data.model


data class MotionPreset(
    val id: String,
    val label: String,
    val category: MotionCategory,
    val defaultDurationMs: Int,
    val description: String,
    val defaultLineStaggerMs: Int = 110,
    val recommendedFontId: String? = null // agar preset CapCut bisa auto-pasangkan font saat dipilih
)

object MotionRegistry {

    val NONE = MotionPreset(
        id = "none",
        label = "None",
        category = MotionCategory.NONE,
        defaultDurationMs = 0,
        description = "Tanpa animasi (cut instan)",
        defaultLineStaggerMs = 0
    )

    val PRAISE_PRESETS = listOf(
        // === CAPCUT STYLE BUNDLES (Dari Video Referensi & Tambahan) ===
        MotionPreset("pop-sticker", "Pop Sticker", MotionCategory.PRAISE, 450, "Box warna miring + bounce pop (CapCut)", 90, "condensed-impact"),
        MotionPreset("street-italic", "Street Italic", MotionCategory.PRAISE, 500, "Extra-bold italic + skew slide-in (CapCut)", 110, "montserrat-italic"),
        MotionPreset("youth-playful", "Youth Playful", MotionCategory.PRAISE, 480, "Rounded bold + hard 3D shadow bounce", 90, "fredoka-bold"),
        MotionPreset("chunky-3d", "Chunky 3D", MotionCategory.PRAISE, 520, "Ultra-bold 3D kuning-putih stagger pop", 130, "anton-display"),
        MotionPreset("neon-night", "Neon Night", MotionCategory.PRAISE, 700, "Glow neon cyan + flicker glow-in", 120, "montserrat-italic"),
        MotionPreset("retro-vhs", "Retro VHS", MotionCategory.PRAISE, 420, "Glitch snap retro + aksen neon pink-cyan", 100, "mono-stage"),
        MotionPreset("comic-boom", "Comic Boom", MotionCategory.PRAISE, 460, "Hard outline miring + zoom smash kartun", 85, "anton-display"),
        MotionPreset("banner-ribbon", "Banner Ribbon", MotionCategory.PRAISE, 440, "Box pita miring + wipe cepat dari kiri", 95, "condensed-impact"),
        MotionPreset("spotlight-strobe", "Spotlight Strobe", MotionCategory.PRAISE, 380, "Flash kilat panggung + punch scale", 80, "montserrat-italic"),

        // === KINETIC MOTION BARU ===
        MotionPreset("flip-3d-x", "3D Flip X", MotionCategory.PRAISE, 460, "Flip vertikal 3D seperti papan skor", 110),
        MotionPreset("swing-pendulum", "Swing In", MotionCategory.PRAISE, 520, "Berayun dari atas lalu mengunci lurus", 100),
        MotionPreset("whip-pan-right", "Whip Pan Right", MotionCategory.PRAISE, 320, "Lesat cepat dari kanan lalu berhenti tajam", 90),
        MotionPreset("rubber-stretch", "Rubber Stretch", MotionCategory.PRAISE, 400, "Melar horizontal lalu snap padat", 105),
        MotionPreset("spiral-pop", "Spiral Pop", MotionCategory.PRAISE, 440, "Putar cepat sambil membesar ke tengah", 95),
        MotionPreset("domino-drop", "Domino Drop", MotionCategory.PRAISE, 420, "Jatuh beruntun miring per baris", 130),

        // === PRESET PRAISE LAMA (Tetap dipertahankan) ===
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
        // === CAPCUT STYLE BUNDLES (Dari Video Referensi & Tambahan) ===
        MotionPreset("modern-glow", "Modern Glow", MotionCategory.WORSHIP, 900, "Tracking lebar + blur rise sinematik", 180, "jakarta-sans"),
        MotionPreset("silk-serif", "Silk Serif", MotionCategory.WORSHIP, 1100, "Serif elegan + graceful blur fade per baris", 250, "serif-editorial"),
        MotionPreset("bilingual-clean", "Bilingual Clean", MotionCategory.WORSHIP, 650, "Condensed putih + baris 2 warna emas", 100, "condensed-impact"),
        MotionPreset("typewriter-clip", "Typewriter Clip", MotionCategory.WORSHIP, 800, "Monospace box gelap + clip reveal", 220, "mono-stage"),
        MotionPreset("minimal-cinema", "Minimal Cinema", MotionCategory.WORSHIP, 1200, "Font tipis + tracking-expand halus", 160, "dm-sans"),
        MotionPreset("gold-luxury", "Gold Luxury", MotionCategory.WORSHIP, 950, "Serif emas gradien + shimmer rise", 180, "classic-hymn"),
        MotionPreset("glass-pill", "Glass Pill", MotionCategory.WORSHIP, 880, "Kaca buram lembut + drift naik tenang", 180, "jakarta-sans"),
        MotionPreset("amber-hymnal", "Amber Hymnal", MotionCategory.WORSHIP, 1050, "Serif hangat keemasan + reveal lambat", 220, "classic-hymn"),
        MotionPreset("editorial-quote", "Editorial Quote", MotionCategory.WORSHIP, 920, "Garis samping elegan + fade geser halus", 200, "serif-editorial"),
        MotionPreset("aurora-drift", "Aurora Drift", MotionCategory.WORSHIP, 1100, "Tracking lebar + pendar aura kebiruan halus", 190, "dm-sans"),

        // === KINETIC MOTION BARU ===
        MotionPreset("curtain-wipe-center", "Center Wipe", MotionCategory.WORSHIP, 850, "Terbuka simetris dari tengah ke samping", 160),
        MotionPreset("letter-breathe", "Letter Breathe", MotionCategory.WORSHIP, 1150, "Jarak huruf merapat perlahan ke fokus", 180),
        MotionPreset("dusk-descent", "Dusk Descent", MotionCategory.WORSHIP, 950, "Turun halus bagai cahaya senja", 200),
        MotionPreset("floating-horizon", "Floating Horizon", MotionCategory.WORSHIP, 1050, "Mengapung ringan dari kanan ke kiri", 210),
        MotionPreset("soft-tilt-rise", "Soft Tilt Rise", MotionCategory.WORSHIP, 900, "Miring sangat halus sambil terangkat", 190),
        MotionPreset("halo-reveal", "Halo Reveal", MotionCategory.WORSHIP, 1000, "Muncul dengan zoom mikro & pendar lembut", 170),

        // === PRESET WORSHIP LAMA (Tetap dipertahankan) ===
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