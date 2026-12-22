package com.simpleworship.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.R
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.model.DisplaySettings
import com.simpleworship.app.data.model.FontStyleOption
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.data.model.OutputResolution
import com.simpleworship.app.data.model.TextPosition
import com.simpleworship.app.ui.components.MediaBackgroundLayer
import com.simpleworship.app.ui.theme.DmSansFontFamily
import com.simpleworship.app.ui.theme.JetBrainsMonoFontFamily
import com.simpleworship.app.ui.theme.LiveRedBadge
import com.simpleworship.app.ui.theme.OliveBgDark
import com.simpleworship.app.ui.theme.OliveLimeOnPrimary
import com.simpleworship.app.ui.theme.OliveLimePrimary
import com.simpleworship.app.ui.theme.OliveOutlineVariant
import com.simpleworship.app.ui.theme.OliveSurfaceContainer
import com.simpleworship.app.ui.theme.OliveSurfaceHigh
import com.simpleworship.app.ui.theme.OliveTextMuted
import com.simpleworship.app.ui.theme.OliveTextPrimary
import com.simpleworship.app.ui.theme.OliveTextSecondary
import com.simpleworship.app.ui.theme.PlusJakartaFontFamily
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
    modifier: Modifier = Modifier,
    liveState: LivePresentationState = LivePresentationState(),
    onPrevSlide: () -> Unit = {},
    onNextSlide: () -> Unit = {},
    onToggleClearText: () -> Unit = {},
    onToggleBlackScreen: () -> Unit = {},
    onToggleFreeze: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(MediaLibraryTab.BACKGROUND) }
    var showAddAlertDialog by remember { mutableStateOf(false) }
    var showColorPickerDialog by remember { mutableStateOf(false) }

    fun handleImportedUri(uri: Uri?, type: String, persistPermission: Boolean) {
        if (uri == null) return
        if (persistPermission) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Beberapa provider tidak mendukung persistable permission; tetap lanjutkan import
            } catch (_: IllegalArgumentException) {
                // Abaikan jika flag tidak tersedia
            }
        }
        onImportMediaUri(uri, type)
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        handleImportedUri(uri, "IMAGE", persistPermission = false)
    }

    val videoFallbackPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            handleImportedUri(uri, "VIDEO", persistPermission = false)
        } else {
            Toast.makeText(context, "Tidak ada video yang dipilih", Toast.LENGTH_SHORT).show()
        }
    }

    val videoDocumentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        handleImportedUri(uri, "VIDEO", persistPermission = true)
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleImportedUri(uri, "VIDEO", persistPermission = false)
        } else {
            // Fallback untuk tablet/ROM yang tidak mengembalikan URI dari Photo Picker video
            try {
                videoDocumentPicker.launch(arrayOf("video/*"))
            } catch (_: Exception) {
                videoFallbackPicker.launch("video/*")
            }
        }
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            onImportCustomFont(uri)
        }
    }

    fun launchImportForCurrentTab() {
        when (selectedTab) {
            MediaLibraryTab.BACKGROUND -> {
                try {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                } catch (_: Exception) {
                    Toast.makeText(context, "Gagal membuka pemilih gambar", Toast.LENGTH_SHORT).show()
                }
            }
            MediaLibraryTab.VIDEO -> {
                try {
                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                } catch (_: Exception) {
                    try {
                        videoDocumentPicker.launch(arrayOf("video/*"))
                    } catch (_: Exception) {
                        videoFallbackPicker.launch("video/*")
                    }
                }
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

    val effectiveAlertActive = isAlertActive || liveState.isAlertActive
    val effectiveAlertText = activeAlertText.ifBlank { liveState.alertText }
    val isTablet = LocalConfiguration.current.screenWidthDp.dp >= 600.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OliveBgDark)
    ) {
        if (isTablet) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MediaLibrarySectionCard(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it },
                        filteredMedia = filteredMedia,
                        activeBackgroundId = settings.activeBackgroundId,
                        isAlertActive = effectiveAlertActive,
                        activeAlertText = effectiveAlertText,
                        onLaunchImport = { launchImportForCurrentTab() },
                        onOpenAddAlert = { showAddAlertDialog = true },
                        onSelectBackground = onSelectBackground,
                        onTriggerAlert = onTriggerAlert,
                        onDismissAlert = onDismissAlert,
                        onDeleteMedia = onDeleteMedia
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DisplaySettingsSectionCard(
                        settings = settings,
                        sampleText = liveState.currentText,
                        onUpdateTextColor = onUpdateTextColor,
                        onOpenColorPicker = { showColorPickerDialog = true },
                        onUpdateFontSize = onUpdateFontSize,
                        onUpdateFontStyle = onUpdateFontStyle,
                        onLaunchFontPicker = {
                            fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "*/*"))
                        },
                        onUpdateTextPosition = onUpdateTextPosition,
                        onUpdateDropShadow = onUpdateDropShadow,
                        onUpdateBlackOutline = onUpdateBlackOutline
                    )

                    OutputSettingsSectionCard(
                        settings = settings,
                        onUpdateOutputResolution = onUpdateOutputResolution,
                        onUpdateBackgroundDimmer = onUpdateBackgroundDimmer,
                        onUpdateAutoScaleText = onUpdateAutoScaleText,
                        onUpdateTransitionDuration = onUpdateTransitionDuration
                    )

                    AboutAppSectionCard()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MediaLibrarySectionCard(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    filteredMedia = filteredMedia,
                    activeBackgroundId = settings.activeBackgroundId,
                    isAlertActive = effectiveAlertActive,
                    activeAlertText = effectiveAlertText,
                    onLaunchImport = { launchImportForCurrentTab() },
                    onOpenAddAlert = { showAddAlertDialog = true },
                    onSelectBackground = onSelectBackground,
                    onTriggerAlert = onTriggerAlert,
                    onDismissAlert = onDismissAlert,
                    onDeleteMedia = onDeleteMedia
                )

                DisplaySettingsSectionCard(
                    settings = settings,
                    sampleText = liveState.currentText,
                    onUpdateTextColor = onUpdateTextColor,
                    onOpenColorPicker = { showColorPickerDialog = true },
                    onUpdateFontSize = onUpdateFontSize,
                    onUpdateFontStyle = onUpdateFontStyle,
                    onLaunchFontPicker = {
                        fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "*/*"))
                    },
                    onUpdateTextPosition = onUpdateTextPosition,
                    onUpdateDropShadow = onUpdateDropShadow,
                    onUpdateBlackOutline = onUpdateBlackOutline
                )

                OutputSettingsSectionCard(
                    settings = settings,
                    onUpdateOutputResolution = onUpdateOutputResolution,
                    onUpdateBackgroundDimmer = onUpdateBackgroundDimmer,
                    onUpdateAutoScaleText = onUpdateAutoScaleText,
                    onUpdateTransitionDuration = onUpdateTransitionDuration
                )

                AboutAppSectionCard()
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

    if (showColorPickerDialog) {
        FullColorPickerDialog(
            initialHex = settings.textColorHex,
            onSelectColor = {
                onUpdateTextColor(it)
                showColorPickerDialog = false
            },
            onDismiss = { showColorPickerDialog = false }
        )
    }
}

@Composable
private fun MediaLibrarySectionCard(
    selectedTab: MediaLibraryTab,
    onSelectTab: (MediaLibraryTab) -> Unit,
    filteredMedia: List<MediaItemEntity>,
    activeBackgroundId: Long?,
    isAlertActive: Boolean,
    activeAlertText: String,
    onLaunchImport: () -> Unit,
    onOpenAddAlert: () -> Unit,
    onSelectBackground: (MediaItemEntity) -> Unit,
    onTriggerAlert: (String) -> Unit,
    onDismissAlert: () -> Unit,
    onDeleteMedia: (MediaItemEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MEDIA LIBRARY",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
            Button(
                onClick = onLaunchImport,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Import",
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(OliveSurfaceHigh)
                .border(1.dp, OliveOutlineVariant, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MediaLibraryTab.entries.forEach { tab ->
                val active = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (active) OliveLimePrimary else Color.Transparent)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        color = if (active) OliveLimeOnPrimary else OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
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
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isCurrentlyShowing) OliveLimePrimary.copy(alpha = 0.16f)
                                else OliveSurfaceHigh
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCurrentlyShowing) OliveLimePrimary else OliveOutlineVariant,
                                shape = RoundedCornerShape(16.dp)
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
                            tint = if (isCurrentlyShowing) OliveLimePrimary else OliveTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                color = OliveTextPrimary,
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.uri,
                                color = OliveTextSecondary,
                                fontFamily = DmSansFontFamily,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isCurrentlyShowing) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(LiveRedBadge)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    color = Color.White,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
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
                                    tint = LiveRedBadge,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                DashedAddCard(
                    label = "+ Tambah Template Alert",
                    onClick = onOpenAddAlert,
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
                                    onClick = onLaunchImport,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(16f / 9f)
                                )
                            } else {
                                val isActive = item.id == activeBackgroundId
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DisplaySettingsSectionCard(
    settings: DisplaySettings,
    sampleText: String,
    onUpdateTextColor: (Long) -> Unit,
    onOpenColorPicker: () -> Unit,
    onUpdateFontSize: (Int) -> Unit,
    onUpdateFontStyle: (FontStyleOption) -> Unit,
    onLaunchFontPicker: () -> Unit,
    onUpdateTextPosition: (TextPosition) -> Unit,
    onUpdateDropShadow: (Boolean) -> Unit,
    onUpdateBlackOutline: (Boolean) -> Unit
) {
    SettingsSectionCard(title = "Pengaturan Tampilan") {
        Text(
            text = "Warna Teks",
            color = OliveTextSecondary,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val swatches = listOf(
                0xFFFFFFFFL,
                0xFFFACC15L,
                0xFF38BDF8L
            )
            swatches.forEach { hex ->
                val selected = settings.textColorHex == hex
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(hex.toInt()))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) OliveLimePrimary else OliveOutlineVariant,
                            shape = CircleShape
                        )
                        .clickable { onUpdateTextColor(hex) }
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(OliveLimePrimary)
                    .clickable(onClick = onOpenColorPicker)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(settings.textColorHex.toInt()))
                        .border(1.dp, OliveLimeOnPrimary, CircleShape)
                )
                Icon(
                    imageVector = Icons.Rounded.ColorLens,
                    contentDescription = null,
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Color Picker",
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ukuran Font",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${settings.fontSizeSp} sp",
                color = OliveTextPrimary,
                fontFamily = JetBrainsMonoFontFamily,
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
                onClick = { onUpdateFontSize((settings.fontSizeSp - 2).coerceIn(18, 64)) }
            )
            PipeGradientSlider(
                value = settings.fontSizeSp.toFloat(),
                onValueChange = { onUpdateFontSize(it.roundToInt()) },
                valueRange = 18f..64f,
                modifier = Modifier.weight(1f)
            )
            SmallStepButton(
                icon = Icons.Rounded.Add,
                onClick = { onUpdateFontSize((settings.fontSizeSp + 2).coerceIn(18, 64)) }
            )
        }

        FontLivePreviewBox(
            settings = settings,
            sampleText = sampleText
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Bentuk Font",
            color = OliveTextSecondary,
            fontFamily = DmSansFontFamily,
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
                    .clip(CircleShape)
                    .background(if (customSelected) OliveLimePrimary else OliveSurfaceHigh)
                    .border(
                        1.dp,
                        if (customSelected) OliveLimePrimary else OliveOutlineVariant,
                        CircleShape
                    )
                    .clickable(onClick = onLaunchFontPicker)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FontDownload,
                    contentDescription = null,
                    tint = if (customSelected) OliveLimeOnPrimary else OliveTextPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (customSelected && !settings.customFontName.isNullOrBlank()) {
                        settings.customFontName
                    } else {
                        "+ Import TTF/OTF"
                    },
                    color = if (customSelected) OliveLimeOnPrimary else OliveTextPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (customSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Posisi Teks",
            color = OliveTextSecondary,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(OliveSurfaceHigh)
                .border(1.dp, OliveOutlineVariant, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextPosition.entries.forEach { pos ->
                val selected = settings.textPosition == pos
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (selected) OliveLimePrimary else Color.Transparent)
                        .clickable { onUpdateTextPosition(pos) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pos.label,
                        color = if (selected) OliveLimeOnPrimary else OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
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
                    checkedColor = OliveLimePrimary,
                    uncheckedColor = OliveTextSecondary,
                    checkmarkColor = OliveLimeOnPrimary
                )
            )
            Text(
                text = "Bayangan Teks (Drop Shadow)",
                color = OliveTextPrimary,
                fontFamily = DmSansFontFamily,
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
                    checkedColor = OliveLimePrimary,
                    uncheckedColor = OliveTextSecondary,
                    checkmarkColor = OliveLimeOnPrimary
                )
            )
            Text(
                text = "Outline Hitam",
                color = OliveTextPrimary,
                fontFamily = DmSansFontFamily,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun FontLivePreviewBox(
    settings: DisplaySettings,
    sampleText: String
) {
    val previewFamily = remember(settings.fontStyle) {
        when (settings.fontStyle) {
            FontStyleOption.SANS_SERIF_BOLD -> PlusJakartaFontFamily
            FontStyleOption.SERIF_CLASSIC -> FontFamily.Serif
            FontStyleOption.CONDENSED -> JetBrainsMonoFontFamily
            FontStyleOption.CUSTOM_TTF -> DmSansFontFamily
        }
    }
    val previewWeight = remember(settings.fontStyle) {
        when (settings.fontStyle) {
            FontStyleOption.SANS_SERIF_BOLD -> FontWeight.Bold
            FontStyleOption.CONDENSED -> FontWeight.SemiBold
            else -> FontWeight.Medium
        }
    }
    val previewTextColor = remember(settings.textColorHex) {
        Color(settings.textColorHex.toInt())
    }
    val previewShadow = remember(settings.dropShadow, settings.blackOutline) {
        when {
            settings.dropShadow -> Shadow(
                color = Color.Black.copy(alpha = 0.85f),
                offset = Offset(2f, 4f),
                blurRadius = 8f
            )
            settings.blackOutline -> Shadow(
                color = Color.Black,
                offset = Offset(1.5f, 1.5f),
                blurRadius = 1.5f
            )
            else -> null
        }
    }
    val displayedSample = remember(sampleText) {
        sampleText.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.take(60)
            ?.takeIf { it.isNotBlank() }
            ?: "Kasih Setia-Mu Abadi"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(OliveBgDark)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PREVIEW FONT",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
            Text(
                text = "${settings.fontSizeSp} sp • ${settings.fontStyle.label}",
                color = OliveLimePrimary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayedSample,
                color = previewTextColor,
                fontFamily = previewFamily,
                fontWeight = previewWeight,
                fontSize = settings.fontSizeSp.sp,
                lineHeight = (settings.fontSizeSp * 1.2f).sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = previewShadow)
            )
        }
    }
}

@Composable
private fun OutputSettingsSectionCard(
    settings: DisplaySettings,
    onUpdateOutputResolution: (OutputResolution) -> Unit,
    onUpdateBackgroundDimmer: (Float) -> Unit,
    onUpdateAutoScaleText: (Boolean) -> Unit,
    onUpdateTransitionDuration: (Int) -> Unit
) {
    SettingsSectionCard(title = "Pengaturan Output") {
        SettingDropdownRow(
            label = "Resolusi Output",
            selectedText = settings.outputResolution.label,
            options = OutputResolution.entries.map { it.label to it },
            onSelect = onUpdateOutputResolution
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kecerahan / Dimmer Background",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${(settings.backgroundDimmer * 100).roundToInt()}%",
                color = OliveTextPrimary,
                fontFamily = JetBrainsMonoFontFamily,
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
                    color = OliveTextPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Menyesuaikan ukuran huruf otomatis untuk lirik panjang",
                    color = OliveTextSecondary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 11.sp
                )
            }
            Switch(
                checked = settings.autoScaleText,
                onCheckedChange = onUpdateAutoScaleText,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OliveLimeOnPrimary,
                    checkedTrackColor = OliveLimePrimary,
                    uncheckedThumbColor = OliveTextMuted,
                    uncheckedTrackColor = OliveSurfaceHigh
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
}

@Composable
private fun AboutAppSectionCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(OliveSurfaceHigh)
                .border(1.dp, OliveOutlineVariant, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.sw2_logo),
                contentDescription = "SW1",
                contentScale = ContentScale.Fit
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "SimpleWorship",
                color = OliveTextPrimary,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Versi 1.0.2",
                color = OliveLimePrimary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Text(
                text = "Aplikasi presentasi lirik lagu & ayat Alkitab dual-display 100% offline untuk pelayanan ibadah gereja.",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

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
            thumbColor = OliveLimePrimary,
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .shadow(4.dp, CircleShape)
                    .background(OliveLimePrimary, CircleShape)
                    .border(2.dp, OliveBgDark, CircleShape)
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

                drawRoundRect(
                    color = OliveSurfaceHigh,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = corner
                )

                val activeWidth = size.width * fraction
                if (activeWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                OliveLimePrimary.copy(alpha = 0.75f),
                                OliveLimePrimary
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
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) OliveLimePrimary else OliveOutlineVariant,
                shape = RoundedCornerShape(12.dp)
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
                    .clip(CircleShape)
                    .background(OliveLimePrimary)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "ACTIVE",
                    color = OliveLimeOnPrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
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
                    tint = LiveRedBadge,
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
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = OliveOutlineVariant,
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
        }
        Text(
            text = label,
            color = OliveTextSecondary,
            fontFamily = DmSansFontFamily,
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
            .clip(RoundedCornerShape(24.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            color = OliveTextPrimary,
            fontFamily = PlusJakartaFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun SmallStepButton(
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(OliveSurfaceHigh)
            .border(1.dp, OliveOutlineVariant, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OliveTextPrimary,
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
            .clip(CircleShape)
            .background(if (selected) OliveLimePrimary else OliveSurfaceHigh)
            .border(
                1.dp,
                if (selected) OliveLimePrimary else OliveOutlineVariant,
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) OliveLimeOnPrimary else OliveTextSecondary,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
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
            color = OliveTextSecondary,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(OliveSurfaceHigh)
                    .border(1.dp, OliveOutlineVariant, CircleShape)
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedText,
                    color = OliveTextPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = OliveTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = OliveSurfaceHigh
            ) {
                options.forEach { (optLabel, optValue) ->
                    DropdownMenuItem(
                        text = { Text(optLabel, color = OliveTextPrimary, fontSize = 13.sp) },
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
        containerColor = OliveSurfaceContainer,
        title = {
            Text(
                text = "Tambah Template Alert",
                color = OliveTextPrimary,
                fontFamily = PlusJakartaFontFamily,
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
                        focusedBorderColor = OliveLimePrimary,
                        unfocusedBorderColor = OliveOutlineVariant,
                        focusedTextColor = OliveTextPrimary,
                        unfocusedTextColor = OliveTextPrimary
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
                        focusedBorderColor = OliveLimePrimary,
                        unfocusedBorderColor = OliveOutlineVariant,
                        focusedTextColor = OliveTextPrimary,
                        unfocusedTextColor = OliveTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, message) },
                enabled = message.isNotBlank(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                )
            ) {
                Text(
                    text = "Simpan",
                    color = OliveLimeOnPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = OliveTextSecondary)
            }
        }
    )
}

@Composable
private fun FullColorPickerDialog(
    initialHex: Long,
    onSelectColor: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val hsvInit = remember(initialHex) {
        val androidColor = android.graphics.Color.argb(
            255,
            ((initialHex shr 16) and 0xFF).toInt(),
            ((initialHex shr 8) and 0xFF).toInt(),
            (initialHex and 0xFF).toInt()
        )
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(androidColor, hsv)
        hsv
    }

    var hue by remember { mutableFloatStateOf(hsvInit[0]) }
    var saturation by remember { mutableFloatStateOf(hsvInit[1].coerceIn(0f, 1f)) }
    var value by remember { mutableFloatStateOf(hsvInit[2].coerceIn(0f, 1f)) }

    val pickedColorInt = remember(hue, saturation, value) {
        android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
    }
    val pickedComposeColor = remember(pickedColorInt) { Color(pickedColorInt) }

    var hexInput by remember {
        mutableStateOf(String.format("#%06X", pickedColorInt and 0xFFFFFF))
    }

    LaunchedEffect(pickedColorInt) {
        hexInput = String.format("#%06X", pickedColorInt and 0xFFFFFF)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Color Picker Teks",
                    color = OliveTextPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(pickedComposeColor)
                        .border(1.5.dp, OliveOutlineVariant, CircleShape)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val pureHueColor = remember(hue) {
                    Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, OliveOutlineVariant, RoundedCornerShape(14.dp))
                        .pointerInput(hue) {
                            detectTapGestures { offset ->
                                saturation = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                value = (1f - (offset.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(hue) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                saturation = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                value = (1f - (change.position.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.White, pureHueColor)
                            )
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black)
                            )
                        )
                        val thumbX = saturation * size.width
                        val thumbY = (1f - value) * size.height
                        drawCircle(
                            color = Color.Black,
                            radius = 9.dp.toPx(),
                            center = Offset(thumbX, thumbY),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 7.5.dp.toPx(),
                            center = Offset(thumbX, thumbY),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Hue (${hue.roundToInt()}°)",
                        color = OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(CircleShape)
                            .border(1.dp, OliveOutlineVariant, CircleShape)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    hue = ((offset.x / size.width.coerceAtLeast(1)) * 360f).coerceIn(0f, 360f)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    hue = ((change.position.x / size.width.coerceAtLeast(1)) * 360f).coerceIn(0f, 360f)
                                }
                            }
                    ) {
                        val spectrum = remember {
                            (0..360 step 30).map { deg ->
                                Color(android.graphics.Color.HSVToColor(floatArrayOf(deg.toFloat(), 1f, 1f)))
                            }
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(brush = Brush.horizontalGradient(colors = spectrum))
                            val hx = (hue / 360f) * size.width
                            drawCircle(
                                color = Color.White,
                                radius = 9.dp.toPx(),
                                center = Offset(hx, size.height / 2f),
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw
                        val cleaned = raw.trim().removePrefix("#")
                        if (cleaned.length == 6) {
                            cleaned.toLongOrNull(16)?.let { rgb ->
                                val c = android.graphics.Color.argb(
                                    255,
                                    ((rgb shr 16) and 0xFF).toInt(),
                                    ((rgb shr 8) and 0xFF).toInt(),
                                    (rgb and 0xFF).toInt()
                                )
                                val hsv = FloatArray(3)
                                android.graphics.Color.colorToHSV(c, hsv)
                                hue = hsv[0]
                                saturation = hsv[1].coerceIn(0f, 1f)
                                value = hsv[2].coerceIn(0f, 1f)
                            }
                        }
                    },
                    label = { Text("Kode Hex (#RRGGBB)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OliveLimePrimary,
                        unfocusedBorderColor = OliveOutlineVariant,
                        focusedTextColor = OliveTextPrimary,
                        unfocusedTextColor = OliveTextPrimary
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
                    val finalHex = if (parsed != null) {
                        if (cleaned.length <= 6) (0xFF000000L or parsed) else parsed
                    } else {
                        (0xFF000000L or (pickedColorInt.toLong() and 0xFFFFFFL))
                    }
                    onSelectColor(finalHex)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                )
            ) {
                Text(
                    text = "Terapkan",
                    color = OliveLimeOnPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = OliveTextSecondary)
            }
        }
    )
}