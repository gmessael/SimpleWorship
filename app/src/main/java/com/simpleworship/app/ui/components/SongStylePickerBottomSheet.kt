package com.simpleworship.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.data.model.*
import com.simpleworship.app.ui.theme.FontRegistry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongStylePickerBottomSheet(
    sampleLyric: String,
    initialStyle: SongVisualStyle,
    onDismiss: () -> Unit,
    onApply: (SongVisualStyle) -> Unit
) {
    var draft by remember(initialStyle) { mutableStateOf(initialStyle) }
    var activeTab by remember {
        mutableStateOf(
            if (initialStyle.motion.category == MotionCategory.WORSHIP) MotionCategory.WORSHIP
            else MotionCategory.PRAISE
        )
    }
    var replayTick by remember { mutableIntStateOf(0) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Token warna dari design.md (SimpleWorship Olive Lime Stage - Dark)
    val bgCanvas = Color(0xFF141D0B)          // background / surface
    val surfaceContainer = Color(0xFF222B18)  // surface-container
    val surfaceHigh = Color(0xFF2B351F)       // surface-container-high
    val outlineVariant = Color(0xFF364228)    // outline-variant
    val primaryLime = Color(0xFFB9E816)       // primary
    val onPrimary = Color(0xFF141D0B)         // on-primary (hitam olive)
    val onSurface = Color(0xFFFFFFFF)         // on-surface
    val onSurfaceVariant = Color(0xFFA8B39F)  // on-surface-variant

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = bgCanvas,
        contentColor = onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Motion & Font Style",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurface
                    )
                    Text(
                        text = "Tap preview untuk putar ulang animasi",
                        fontSize = 12.sp,
                        color = onSurfaceVariant
                    )
                }
                Button(
                    onClick = { onApply(draft) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryLime,
                        contentColor = onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Simpan",
                        color = onPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            // Hero Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(surfaceContainer)
                    .border(1.dp, outlineVariant, RoundedCornerShape(20.dp))
                    .clickable { replayTick++ }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedLyricStage(
                    text = sampleLyric.ifBlank { "Bapa, Engkau mengenalku\nLebih dari siapa pun" },
                    slideKey = replayTick,
                    style = draft,
                    fontFamily = FontRegistry.byId(draft.font.fontId).fontFamily,
                    fontSize = 20.sp,
                    textColor = onSurface
                )
            }

            // Category Pills: None | Praise | Worship
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StylePill(
                    label = "None",
                    selected = draft.motion.presetId == "none",
                    primaryLime = primaryLime,
                    onPrimary = onPrimary,
                    surfaceHigh = surfaceHigh,
                    outlineVariant = outlineVariant,
                    onSurface = onSurface
                ) {
                    draft = draft.copy(
                        motion = draft.motion.copy(
                            category = MotionCategory.NONE,
                            presetId = "none",
                            lineStaggerMs = 0
                        ),
                        font = draft.font.copy(
                            isAllCaps = false,
                            isItalic = false,
                            boxPreset = TextBoxPreset.NONE,
                            skewTiltDeg = 0f,
                            shadowPreset = ShadowPreset.SOFT
                        )
                    )
                    replayTick++
                }
                StylePill(
                    label = "Praise (${MotionRegistry.PRAISE_PRESETS.size})",
                    selected = activeTab == MotionCategory.PRAISE && draft.motion.presetId != "none",
                    primaryLime = primaryLime,
                    onPrimary = onPrimary,
                    surfaceHigh = surfaceHigh,
                    outlineVariant = outlineVariant,
                    onSurface = onSurface
                ) {
                    activeTab = MotionCategory.PRAISE
                }
                StylePill(
                    label = "Worship (${MotionRegistry.WORSHIP_PRESETS.size})",
                    selected = activeTab == MotionCategory.WORSHIP && draft.motion.presetId != "none",
                    primaryLime = primaryLime,
                    onPrimary = onPrimary,
                    surfaceHigh = surfaceHigh,
                    outlineVariant = outlineVariant,
                    onSurface = onSurface
                ) {
                    activeTab = MotionCategory.WORSHIP
                }
            }

            // Grid Motion Preset (1 tap = auto set motion + font + atribut CapCut)
            val presets = MotionRegistry.byCategory(activeTab)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(presets, key = { it.id }) { preset ->
                    val isSelected = draft.motion.presetId == preset.id
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) primaryLime else surfaceContainer)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primaryLime else outlineVariant,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                draft = applyPresetBundle(draft, preset)
                                replayTick++
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = preset.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) onPrimary else onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = preset.description,
                            fontSize = 11.sp,
                            color = if (isSelected) onPrimary.copy(alpha = 0.72f) else onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Font Style Selector (override manual jika ingin ganti font saja)
            Text(
                text = "Font Style",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = onSurface
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FontRegistry.PRESETS, key = { it.id }) { font ->
                    val selected = draft.font.fontId == font.id
                    StylePill(
                        label = font.label,
                        selected = selected,
                        primaryLime = primaryLime,
                        onPrimary = onPrimary,
                        surfaceHigh = surfaceHigh,
                        outlineVariant = outlineVariant,
                        onSurface = onSurface
                    ) {
                        draft = draft.copy(font = draft.font.copy(fontId = font.id))
                        replayTick++
                    }
                }
            }

            // Speed Slider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Speed",
                    fontSize = 12.sp,
                    color = onSurfaceVariant,
                    modifier = Modifier.width(56.dp)
                )
                Slider(
                    value = draft.motion.speed,
                    onValueChange = { draft = draft.copy(motion = draft.motion.copy(speed = it)) },
                    onValueChangeFinished = { replayTick++ },
                    valueRange = 0.7f..1.4f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = primaryLime,
                        activeTrackColor = primaryLime,
                        inactiveTrackColor = surfaceHigh
                    )
                )
                Text(
                    text = String.format("%.1fx", draft.motion.speed),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = onSurface
                )
            }
        }
    }
}

private fun applyPresetBundle(
    current: SongVisualStyle,
    preset: MotionPreset
): SongVisualStyle {
    val updatedMotion = current.motion.copy(
        category = preset.category,
        presetId = preset.id,
        lineStaggerMs = preset.defaultLineStaggerMs
    )

    val updatedFont = when (preset.id) {
        "pop-sticker" -> current.font.copy(
            fontId = "condensed-impact",
            weight = 800,
            trackingEm = 0.02f,
            shadowPreset = ShadowPreset.HARD_OFFSET,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            accentColorHex = "#FFE047",
            boxPreset = TextBoxPreset.PILL_SOLID,
            skewTiltDeg = -1.5f
        )
        "street-italic" -> current.font.copy(
            fontId = "montserrat-italic",
            weight = 900,
            trackingEm = -0.02f,
            shadowPreset = ShadowPreset.STRONG,
            isAllCaps = true,
            isItalic = true,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "youth-playful" -> current.font.copy(
            fontId = "fredoka-bold",
            weight = 700,
            trackingEm = 0.03f,
            shadowPreset = ShadowPreset.HARD_OFFSET,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = -1.8f
        )
        "chunky-3d" -> current.font.copy(
            fontId = "anton-display",
            weight = 900,
            trackingEm = 0.02f,
            shadowPreset = ShadowPreset.HARD_OFFSET,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            accentColorHex = "#FFE047",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "neon-night" -> current.font.copy(
            fontId = "montserrat-italic",
            weight = 800,
            trackingEm = 0.07f,
            shadowPreset = ShadowPreset.STRONG,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "modern-glow" -> current.font.copy(
            fontId = "jakarta-sans",
            weight = 700,
            trackingEm = 0.08f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "silk-serif" -> current.font.copy(
            fontId = "serif-editorial",
            weight = 500,
            trackingEm = 0.14f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFF9F2",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "bilingual-clean" -> current.font.copy(
            fontId = "condensed-impact",
            weight = 700,
            trackingEm = 0.06f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            accentColorHex = "#E6B86A",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "typewriter-clip" -> current.font.copy(
            fontId = "mono-stage",
            weight = 700,
            trackingEm = 0.04f,
            shadowPreset = ShadowPreset.NONE,
            isAllCaps = false,
            isItalic = false,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.TAPE_DARK,
            skewTiltDeg = 0f
        )
        "minimal-cinema" -> current.font.copy(
            fontId = "dm-sans",
            weight = 300,
            trackingEm = 0.22f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "gold-luxury" -> current.font.copy(
            fontId = "classic-hymn",
            weight = 700,
            trackingEm = 0.09f,
            shadowPreset = ShadowPreset.STRONG,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFE082",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "retro-vhs" -> current.font.copy(
            fontId = "mono-stage",
            weight = 700,
            trackingEm = 0.06f,
            shadowPreset = ShadowPreset.STRONG,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            accentColorHex = "#80F5FF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "comic-boom" -> current.font.copy(
            fontId = "anton-display",
            weight = 900,
            trackingEm = 0.03f,
            shadowPreset = ShadowPreset.HARD_OFFSET,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            accentColorHex = "#FFE047",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = -2.2f
        )
        "banner-ribbon" -> current.font.copy(
            fontId = "condensed-impact",
            weight = 800,
            trackingEm = 0.05f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = true,
            isItalic = true,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = -1.2f
        )
        "spotlight-strobe" -> current.font.copy(
            fontId = "montserrat-italic",
            weight = 900,
            trackingEm = 0.04f,
            shadowPreset = ShadowPreset.STRONG,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "glass-pill" -> current.font.copy(
            fontId = "jakarta-sans",
            weight = 600,
            trackingEm = 0.04f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = false,
            isItalic = false,
            textColorHex = "#FFFFFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "amber-hymnal" -> current.font.copy(
            fontId = "classic-hymn",
            weight = 600,
            trackingEm = 0.08f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#FFD59E",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "editorial-quote" -> current.font.copy(
            fontId = "serif-editorial",
            weight = 500,
            trackingEm = 0.06f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = false,
            isItalic = false,
            textColorHex = "#FFFFFF",
            accentColorHex = "#E6B86A",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        "aurora-drift" -> current.font.copy(
            fontId = "dm-sans",
            weight = 500,
            trackingEm = 0.12f,
            shadowPreset = ShadowPreset.SOFT,
            isAllCaps = true,
            isItalic = false,
            textColorHex = "#E8FBFF",
            boxPreset = TextBoxPreset.NONE,
            skewTiltDeg = 0f
        )
        else -> {
            // Preset lama & kinetic baru: hanya ganti font jika ada recommendedFontId, reset box/tilt/italic
            current.font.copy(
                fontId = preset.recommendedFontId ?: current.font.fontId,
                isItalic = false,
                boxPreset = TextBoxPreset.NONE,
                skewTiltDeg = 0f
            )
        }
    }

    return current.copy(
        motion = updatedMotion,
        font = updatedFont
    )
}

@Composable
private fun StylePill(
    label: String,
    selected: Boolean,
    primaryLime: Color,
    onPrimary: Color,
    surfaceHigh: Color,
    outlineVariant: Color,
    onSurface: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) primaryLime else surfaceHigh)
            .border(1.dp, if (selected) primaryLime else outlineVariant, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) onPrimary else onSurface
        )
    }
}