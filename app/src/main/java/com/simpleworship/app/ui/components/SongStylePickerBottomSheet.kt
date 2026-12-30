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
    val onPrimary = Color(0xFF141D0B)         // on-primary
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
                    Text("Simpan", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }

            // Hero Preview Card (rounded xl = 28dp / inner md = 16dp)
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
                        motion = draft.motion.copy(category = MotionCategory.NONE, presetId = "none")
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

            // Grid Motion Preset (rounded md = 16dp)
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
                                draft = draft.copy(
                                    motion = draft.motion.copy(
                                        category = preset.category,
                                        presetId = preset.id
                                    )
                                )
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

            // Font Style Selector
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