package com.simpleworship.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.R
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.model.DisplaySettings
import com.simpleworship.app.data.model.FontStyleOption
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.data.model.OutputResolution
import com.simpleworship.app.data.model.TextPosition
import com.simpleworship.app.ui.components.MediaBackgroundLayer
import com.simpleworship.app.ui.theme.AccentCyan
import com.simpleworship.app.ui.theme.AccentPurple
import com.simpleworship.app.ui.theme.AccentPurpleGlow
import com.simpleworship.app.ui.theme.AmbientBackgroundBrush
import com.simpleworship.app.ui.theme.BorderActive
import com.simpleworship.app.ui.theme.BorderSubtle
import com.simpleworship.app.ui.theme.LiveRed
import com.simpleworship.app.ui.theme.SurfaceCard
import com.simpleworship.app.ui.theme.SurfaceElevated
import com.simpleworship.app.ui.theme.TextPrimary
import com.simpleworship.app.ui.theme.TextSecondary
import kotlin.math.roundToInt

private enum class MediaLibraryTab(val label: String) {
    BACKGROUND("Background"),
    VIDEO("Video"),
    ALERT("Alert")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaScreen(
    mediaItems: List<MediaItemEntity>,
    settings: DisplaySettings,
    isAlertActive: Boolean,
    activeAlertText: String,
    onSelectBackground: (MediaItemEntity) -> Unit,
    onImportMediaUri: (Uri, String) -> Unit,
    onAddAlertTemplate: (String, String) -> Unit,
    onTriggerAlert: (String) -> Unit,
    onDismissAlert: () -> Unit,
    onDeleteMedia: (MediaItemEntity) -> Unit,
    onUpdateTextColor: (Long) -> Unit,
    onUpdateFontSize: (Int) -> Unit,
    onUpdateFontStyle: (FontStyleOption) -> Unit,
    onImportCustomFont: (Uri) -> Unit,
    onUpdateTextPosition: (TextPosition) -> Unit,
    onUpdateDropShadow: (Boolean) -> Unit,
    onUpdateBlackOutline: (Boolean) -> Unit,
    onUpdateOutputResolution: (OutputResolution) -> Unit,
    onUpdateBackgroundDimmer: (Float) -> Unit,
    onUpdateAutoScaleText: (Boolean) -> Unit,
    onUpdateTransitionDuration: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(MediaLibraryTab.BACKGROUND) }
    var showAddAlertDialog by remember { mutableStateOf(false) }
    var showCustomColorDialog by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportMediaUri(uri, "IMAGE")
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportMediaUri(uri, "VIDEO")
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportCustomFont(uri)
    }

    fun launchImportForCurrentTab() {
        when (selectedTab) {
            MediaLibraryTab.BACKGROUND -> {
                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            MediaLibraryTab.VIDEO -> {
                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            }
            MediaLibraryTab.ALERT -> {
                showAddAlertDialog = true
            }
        }
    }

    val filteredMedia = remember(mediaItems, selectedTab) {
        when (selectedTab) {
            MediaLibraryTab.BACKGROUND -> mediaItems.filter { it.type == "IMAGE" }
            MediaLibraryTab.VIDEO -> mediaItems.filter { it.type == "VIDEO" }
            MediaLibraryTab.ALERT -> mediaItems.filter { it.type == "ALERT" }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 14.dp)
            .padding(top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // BAGIAN 1: MEDIA LIBRARY
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Media Library",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { launchImportForCurrentTab() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Import",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Segmented Pill Tab
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MediaLibraryTab.entries.forEach { tab ->
                    val active = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) AccentPurple else Color.Transparent)
                            .clickable { selectedTab = tab }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            color = if (active) Color.White else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }

            if (selectedTab == MediaLibraryTab.ALERT) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredMedia.forEach { item ->
                        val isCurrentlyShowing = isAlertActive && activeAlertText == item.uri
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isCurrentlyShowing) AccentPurple.copy(alpha = 0.16f)
                                    else SurfaceElevated
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isCurrentlyShowing) BorderActive else BorderSubtle,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (isCurrentlyShowing) onDismissAlert() else onTriggerAlert(item.uri)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (isCurrentlyShowing) Color(0xFFFACC15) else AccentPurpleGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = item.uri,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isCurrentlyShowing) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(LiveRed)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            } else if (!item.isBuiltIn) {
                                IconButton(
                                    onClick = { onDeleteMedia(item) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus Alert",
                                        tint = LiveRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    DashedAddCard(
                        label = "+ Tambah Template Alert",
                        onClick = { showAddAlertDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    )
                }
            } else {
                val gridCells: List<MediaItemEntity?> = filteredMedia + null
                val rows = gridCells.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { item ->
                                if (item == null) {
                                    DashedAddCard(
                                        label = "+ Tambah",
                                        onClick = { launchImportForCurrentTab() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(16f / 9f)
                                    )
                                } else {
                                    val isActive = item.id == settings.activeBackgroundId
                                    MediaThumbnailTile(
                                        item = item,
                                        isActive = isActive,
                                        onClick = { onSelectBackground(item) },
                                        onDelete = { onDeleteMedia(item) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // BAGIAN 2: PENGATURAN TAMPILAN
        SettingsSectionCard(title = "Pengaturan Tampilan") {
            Text(
                text = "Warna Teks",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val swatches = listOf(
                    0xFFFFFFFFL to "Putih",
                    0xFFFACC15L to "Kuning",
                    0xFF38BDF8L to "Biru Muda"
                )
                swatches.forEach { (hex, _) ->
                    val selected = settings.textColorHex == hex
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex.toInt()))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) AccentPurpleGlow else BorderSubtle,
                                shape = CircleShape
                            )
                            .clickable { onUpdateTextColor(hex) }
                    )
                }

                val isCustomColor = swatches.none { it.first == settings.textColorHex }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isCustomColor) AccentPurple.copy(alpha = 0.2f) else SurfaceElevated)
                        .border(
                            width = 1.dp,
                            color = if (isCustomColor) BorderActive else BorderSubtle,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { showCustomColorDialog = true }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ColorLens,
                        contentDescription = null,
                        tint = if (isCustomColor) Color(settings.textColorHex.toInt()) else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Custom",
                        color = TextPrimary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Ukuran Font (Pipe-style Gradient Slider)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ukuran Font",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${settings.fontSizeSp} sp",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmallStepButton(
                    icon = Icons.Rounded.Remove,
                    onClick = { onUpdateFontSize(settings.fontSizeSp - 2) }
                )
                PipeGradientSlider(
                    value = settings.fontSizeSp.toFloat(),
                    onValueChange = { onUpdateFontSize(it.roundToInt()) },
                    valueRange = 18f..64f,
                    modifier = Modifier.weight(1f)
                )
                SmallStepButton(
                    icon = Icons.Rounded.Add,
                    onClick = { onUpdateFontSize(settings.fontSizeSp + 2) }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Bentuk Font",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    FontStyleOption.SANS_SERIF_BOLD,
                    FontStyleOption.SERIF_CLASSIC,
                    FontStyleOption.CONDENSED
                ).forEach { option ->
                    val selected = settings.fontStyle == option
                    FilterChipBox(
                        label = option.label,
                        selected = selected,
                        onClick = { onUpdateFontStyle(option) }
                    )
                }

                val customSelected = settings.fontStyle == FontStyleOption.CUSTOM_TTF
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (customSelected) AccentPurple else SurfaceElevated)
                        .border(
                            1.dp,
                            if (customSelected) BorderActive else BorderSubtle,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "*/*"))
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FontDownload,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (customSelected && !settings.customFontName.isNullOrBlank()) {
                            settings.customFontName
                        } else {
                            "+ Import TTF/OTF"
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (customSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Posisi Teks",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextPosition.entries.forEach { pos ->
                    val selected = settings.textPosition == pos
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) AccentPurple else Color.Transparent)
                            .clickable { onUpdateTextPosition(pos) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pos.label,
                            color = if (selected) Color.White else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUpdateDropShadow(!settings.dropShadow) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = settings.dropShadow,
                    onCheckedChange = onUpdateDropShadow,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AccentPurple,
                        uncheckedColor = TextSecondary
                    )
                )
                Text(
                    text = "Bayangan Teks (Drop Shadow)",
                    color = TextPrimary,
                    fontSize = 13.sp
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUpdateBlackOutline(!settings.blackOutline) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = settings.blackOutline,
                    onCheckedChange = onUpdateBlackOutline,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AccentPurple,
                        uncheckedColor = TextSecondary
                    )
                )
                Text(
                    text = "Outline Hitam",
                    color = TextPrimary,
                    fontSize = 13.sp
                )
            }
        }

        // BAGIAN 3: PENGATURAN OUTPUT
        SettingsSectionCard(title = "Pengaturan Output") {
            SettingDropdownRow(
                label = "Resolusi Output",
                selectedText = settings.outputResolution.label,
                options = OutputResolution.entries.map { it.label to it },
                onSelect = onUpdateOutputResolution
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Dimmer Background (Pipe-style Gradient Slider)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kecerahan / Dimmer Background",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${(settings.backgroundDimmer * 100).roundToInt()}%",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            PipeGradientSlider(
                value = settings.backgroundDimmer,
                onValueChange = onUpdateBackgroundDimmer,
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Auto-Scale Teks",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Menyesuaikan ukuran huruf otomatis untuk lirik panjang",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = settings.autoScaleText,
                    onCheckedChange = onUpdateAutoScaleText,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AccentPurple
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            SettingDropdownRow(
                label = "Durasi Transisi (Fade)",
                selectedText = "${settings.transitionDurationMs}ms",
                options = listOf(0, 300, 500).map { "${it}ms" to it },
                onSelect = onUpdateTransitionDuration
            )
        }

        // BAGIAN 4: TENTANG APLIKASI
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sw1_logo),
                    contentDescription = "SW1",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(width = 56.dp, height = 32.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "SimpleWorship",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Versi 1.0.0",
                    color = AccentPurpleGlow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = "Aplikasi presentasi lirik lagu & ayat Alkitab dual-display 100% offline untuk pelayanan ibadah gereja.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }

    if (showAddAlertDialog) {
        AddAlertTemplateDialog(
            onSave = { name, msg ->
                onAddAlertTemplate(name, msg)
                showAddAlertDialog = false
            },
            onDismiss = { showAddAlertDialog = false }
        )
    }

    if (showCustomColorDialog) {
        CustomColorDialog(
            initialHex = settings.textColorHex,
            onSelectColor = {
                onUpdateTextColor(it)
                showCustomColorDialog = false
            },
            onDismiss = { showCustomColorDialog = false }
        )
    }
}

/**
 * Custom Slider bergaya modern control panel (referensi Pipe):
 * Track tipis dengan gradien bersih & thumb bulat putih solid.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PipeGradientSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
        .coerceIn(0f, 1f)

    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .shadow(4.dp, CircleShape)
                    .background(Color.White, CircleShape)
                    .border(2.dp, Color(0xFF1E1B2E), CircleShape)
            )
        },
        track = {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            ) {
                val trackHeight = size.height
                val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

                // Inactive Track
                drawRoundRect(
                    color = Color(0xFF23232D),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = corner
                )

                // Active Gradient Track
                val activeWidth = size.width * fraction
                if (activeWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF4F46E5),
                                AccentPurpleGlow,
                                AccentCyan
                            ),
                            startX = 0f,
                            endX = size.width
                        ),
                        topLeft = Offset.Zero,
                        size = Size(activeWidth, trackHeight),
                        cornerRadius = corner
                    )
                }
            }
        }
    )
}

@Composable
private fun MediaThumbnailTile(
    item: MediaItemEntity,
    isActive: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) AccentPurpleGlow else BorderSubtle,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
    ) {
        MediaBackgroundLayer(
            uri = item.uri,
            mediaType = if (item.type == "VIDEO") MediaCategory.VIDEO else MediaCategory.IMAGE,
            enableVideoPlayback = false,
            modifier = Modifier.fillMaxSize()
        )

        if (item.type == "VIDEO") {
            Icon(
                imageVector = Icons.Rounded.PlayCircleOutline,
                contentDescription = "Video",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(24.dp)
            )
        }

        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(AccentPurple)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "ACTIVE",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else if (!item.isBuiltIn) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus",
                    tint = LiveRed,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(
                text = item.name,
                color = Color.White,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashedAddCard(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = BorderSubtle,
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
        }
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun SmallStepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceElevated)
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun FilterChipBox(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AccentPurple else SurfaceElevated)
            .border(
                1.dp,
                if (selected) BorderActive else BorderSubtle,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun <T> SettingDropdownRow(
    label: String,
    selectedText: String,
    options: List<Pair<String, T>>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedText,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = SurfaceElevated
            ) {
                options.forEach { (optLabel, optValue) ->
                    DropdownMenuItem(
                        text = { Text(optLabel, color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            expanded = false
                            onSelect(optValue)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddAlertTemplateDialog(
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = "Tambah Template Alert",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Template") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurpleGlow,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Isi Pengumuman") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurpleGlow,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, message) },
                enabled = message.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun CustomColorDialog(
    initialHex: Long,
    onSelectColor: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = listOf(
        0xFFFFFFFFL, 0xFFFACC15L, 0xFF38BDF8L, 0xFFFDE68AL,
        0xFFC084FCL, 0xFF4ADE80L, 0xFFFB7185L, 0xFFF97316L
    )
    var hexInput by remember {
        mutableStateOf(String.format("#%06X", initialHex and 0xFFFFFFL))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = "Pilih Warna Teks Custom",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    palette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex.toInt()))
                                .border(1.dp, BorderSubtle, CircleShape)
                                .clickable {
                                    hexInput = String.format("#%06X", hex and 0xFFFFFFL)
                                }
                        )
                    }
                }
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { hexInput = it },
                    label = { Text("Kode Hex (contoh #FFE082)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurpleGlow,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleaned = hexInput.trim().removePrefix("#")
                    val parsed = cleaned.toLongOrNull(16)
                    if (parsed != null) {
                        val fullColor = if (cleaned.length <= 6) (0xFF000000L or parsed) else parsed
                        onSelectColor(fullColor)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Text("Terapkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}