package com.simpleworship.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.local.SetlistItemEntity
import com.simpleworship.app.data.local.SlideCodec
import com.simpleworship.app.data.local.SongEntity
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.ui.components.MediaBackgroundLayer
import com.simpleworship.app.ui.theme.AccentPurple
import com.simpleworship.app.ui.theme.AccentPurpleGlow
import com.simpleworship.app.ui.theme.BorderActive
import com.simpleworship.app.ui.theme.BorderSubtle
import com.simpleworship.app.ui.theme.FreezeOrange
import com.simpleworship.app.ui.theme.LiveRed
import com.simpleworship.app.ui.theme.SurfaceCard
import com.simpleworship.app.ui.theme.SurfaceElevated
import com.simpleworship.app.ui.theme.SurfaceGlass
import com.simpleworship.app.ui.theme.TextMuted
import com.simpleworship.app.ui.theme.TextPrimary
import com.simpleworship.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScreen(
    liveState: LivePresentationState,
    setlist: List<SetlistItemEntity>,
    allSongs: List<SongEntity>,
    mediaItems: List<MediaItemEntity>,
    onSelectSlide: (Int) -> Unit,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onSelectSetlistItem: (Int) -> Unit,
    onMoveSetlistUp: (Int) -> Unit,
    onMoveSetlistDown: (Int) -> Unit,
    onRemoveSetlistItem: (SetlistItemEntity) -> Unit,
    onAddSongToSetlist: (SongEntity) -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onShowAlert: (String) -> Unit,
    onDismissAlert: () -> Unit,
    onSelectBackground: (MediaItemEntity) -> Unit,
    onUpdateCurrentSlides: (String, List<String>) -> Unit,
    onRenameSetlist: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var setlistExpanded by rememberSaveable { mutableStateOf(false) }
    var showAddToSetlistSheet by remember { mutableStateOf(false) }
    var showBackgroundSheet by remember { mutableStateOf(false) }
    var showEditSlidesDialog by remember { mutableStateOf(false) }
    var showCreateSetlistDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Auto-scroll ke slide yang sedang aktif setiap kali index atau lagu berubah
    LaunchedEffect(liveState.currentSlideIndex, liveState.currentSongTitle) {
        val targetIndex = liveState.currentSlideIndex
        if (targetIndex in liveState.slides.indices) {
            listState.animateScrollToItem(
                index = targetIndex,
                scrollOffset = -12
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .padding(top = 8.dp)
        ) {
            // 1. Setlist Header (Clickable + Divider Lagu & Ayat)
            val songCount = remember(setlist) {
                setlist.count { it.type.equals("SONG", ignoreCase = true) }
            }
            val bibleCount = remember(setlist) {
                setlist.count {
                    it.type.equals("BIBLE", ignoreCase = true) ||
                            it.type.equals("VERSE", ignoreCase = true)
                }
            }
            val currentSetlistName = liveState.displaySettings.setlistTitle.trim()
            val isSetlistEmpty = setlist.isEmpty()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showCreateSetlistDialog = true }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isSetlistEmpty) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Buat Setlist Baru",
                            tint = AccentPurpleGlow,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Buat Setlist Baru",
                            color = AccentPurpleGlow,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.1).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = currentSetlistName.ifBlank { "Setlist Aktif" },
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.1).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Ubah nama setlist",
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    // Divider vertikal tipis
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(12.dp)
                            .background(BorderSubtle)
                    )

                    Text(
                        text = "$songCount Lagu",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(12.dp)
                            .background(BorderSubtle)
                    )

                    Text(
                        text = "$bibleCount Ayat",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val currentDisplayIndex =
                    if (setlist.isEmpty()) 0 else liveState.currentSetlistItemIndex + 1
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceElevated)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$currentDisplayIndex/${setlist.size}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Setlist Selector & Add Button (tinggi standar 44.dp, radius 14.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeTitle = liveState.currentSongTitle.ifBlank { "Pilih Lagu / Ayat" }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .border(
                            1.dp,
                            if (setlistExpanded) BorderActive else BorderSubtle,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { setlistExpanded = !setlistExpanded }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeTitle,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (setlistExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Toggle Setlist",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Button(
                    onClick = { showAddToSetlistSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Expandable Setlist Order Panel
            AnimatedVisibility(visible = setlistExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 195.dp)
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (setlist.isEmpty()) {
                        Text(
                            text = "Setlist masih kosong. Tekan + Add untuk menambahkan lagu.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    } else {
                        setlist.forEachIndexed { idx, item ->
                            val isSelected = idx == liveState.currentSetlistItemIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) AccentPurple.copy(alpha = 0.16f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        onSelectSetlistItem(idx)
                                        setlistExpanded = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    color = if (isSelected) AccentPurpleGlow else TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    modifier = Modifier.width(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.subtitle,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveSetlistUp(idx) },
                                    enabled = idx > 0,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = "Naik",
                                        tint = if (idx > 0) TextSecondary else TextMuted.copy(alpha = 0.3f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveSetlistDown(idx) },
                                    enabled = idx < setlist.lastIndex,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDownward,
                                        contentDescription = "Turun",
                                        tint = if (idx < setlist.lastIndex) TextSecondary else TextMuted.copy(
                                            alpha = 0.3f
                                        ),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveSetlistItem(item) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus",
                                        tint = LiveRed.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Slide counter header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val totalSlides = liveState.slides.size
                val slidePos = if (totalSlides == 0) 0 else liveState.currentSlideIndex + 1
                Text(
                    text = "Slide $slidePos / $totalSlides",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                if (liveState.isFrozen) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(FreezeOrange.copy(alpha = 0.16f))
                            .border(1.dp, FreezeOrange.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "FREEZE AKTIF",
                            color = FreezeOrange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Slide Lyrics List
            if (liveState.slides.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = 160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Belum ada slide yang dipilih",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Tambahkan lagu ke setlist atau pilih ayat dari tab Bible.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 160.dp)
                ) {
                    itemsIndexed(liveState.slides) { index, slideText ->
                        val isLive = index == liveState.currentSlideIndex
                        SlideItemCard(
                            index = index + 1,
                            text = slideText,
                            isLive = isLive,
                            onClick = { onSelectSlide(index) }
                        )
                    }
                }
            }
        }

        // 3. Floating Control Bar above Bottom Nav
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp)
                .padding(bottom = 86.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceGlass)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingBarActionButton(
                icon = Icons.Rounded.Image,
                label = "BG",
                highlighted = false,
                onClick = { showBackgroundSheet = true },
                modifier = Modifier.weight(0.9f)
            )
            FloatingBarActionButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                label = "Prev",
                highlighted = false,
                onClick = onPrevSlide,
                modifier = Modifier.weight(1f)
            )
            FloatingBarActionButton(
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                label = "Next Slide",
                highlighted = true,
                onClick = onNextSlide,
                modifier = Modifier.weight(1.3f)
            )
            FloatingBarActionButton(
                icon = Icons.Rounded.Edit,
                label = "Edit",
                highlighted = false,
                onClick = {
                    if (liveState.slides.isNotEmpty()) {
                        showEditSlidesDialog = true
                    }
                },
                modifier = Modifier.weight(0.9f)
            )
        }
    }

    // Sheets & Dialogs
    if (showAddToSetlistSheet) {
        var songSearchQuery by remember { mutableStateOf("") }
        val filteredSongs = remember(allSongs, songSearchQuery) {
            val q = songSearchQuery.trim().lowercase()
            if (q.isEmpty()) allSongs
            else allSongs.filter { song ->
                song.title.lowercase().contains(q) ||
                        song.artist.lowercase().contains(q) ||
                        SlideCodec.decode(song.slidesJson).any { it.lowercase().contains(q) }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showAddToSetlistSheet = false },
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tambahkan Lagu ke Setlist",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${filteredSongs.size} Lagu",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar Library Lagu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceElevated)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (songSearchQuery.isEmpty()) {
                            Text(
                                text = "Cari judul, artis, atau lirik...",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = songSearchQuery,
                            onValueChange = { songSearchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                            cursorBrush = SolidColor(AccentPurpleGlow),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (songSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { songSearchQuery = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus pencarian",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredSongs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lagu tidak ditemukan di Library.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(filteredSongs, key = { _, song -> song.id }) { _, song ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceElevated)
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onAddSongToSetlist(song)
                                        showAddToSetlistSheet = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${song.artist} • ${SlideCodec.decode(song.slidesJson).size} Slides",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Tambah",
                                    tint = AccentPurpleGlow
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBackgroundSheet) {
        val visualMedia = remember(mediaItems) {
            mediaItems.filter { it.type == "IMAGE" || it.type == "VIDEO" }
        }
        ModalBottomSheet(
            onDismissRequest = { showBackgroundSheet = false },
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Pilih Background Aktif",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (visualMedia.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada background media. Tambahkan di tab Media.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(260.dp)
                    ) {
                        items(visualMedia) { item ->
                            val isActive = item.id == liveState.displaySettings.activeBackgroundId
                            Box(
                                modifier = Modifier
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (isActive) 2.dp else 1.dp,
                                        color = if (isActive) AccentPurpleGlow else BorderSubtle,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        onSelectBackground(item)
                                        showBackgroundSheet = false
                                    }
                            ) {
                                MediaBackgroundLayer(
                                    uri = item.uri,
                                    mediaType = if (item.type == "VIDEO") MediaCategory.VIDEO else MediaCategory.IMAGE,
                                    enableVideoPlayback = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditSlidesDialog) {
        QuickEditSlidesDialog(
            title = liveState.currentSongTitle,
            slides = liveState.slides,
            onSave = { newTitle, newSlides ->
                onUpdateCurrentSlides(newTitle, newSlides)
                showEditSlidesDialog = false
            },
            onDismiss = { showEditSlidesDialog = false }
        )
    }

    if (showCreateSetlistDialog) {
        CreateOrRenameSetlistDialog(
            initialName = if (setlist.isEmpty()) "" else liveState.displaySettings.setlistTitle,
            isNew = setlist.isEmpty(),
            onSave = { newName ->
                onRenameSetlist(newName)
                showCreateSetlistDialog = false
            },
            onDismiss = { showCreateSetlistDialog = false }
        )
    }
}

@Composable
private fun SlideItemCard(
    index: Int,
    text: String,
    isLive: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isLive) {
        Brush.horizontalGradient(
            colors = listOf(
                AccentPurple.copy(alpha = 0.18f),
                SurfaceCard
            )
        )
    } else {
        Brush.horizontalGradient(listOf(SurfaceCard, SurfaceCard))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(
                width = 1.dp,
                color = if (isLive) BorderActive else BorderSubtle,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = String.format("%02d", index),
            color = if (isLive) AccentPurpleGlow else TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            text = text,
            color = if (isLive) TextPrimary else TextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = if (isLive) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (isLive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(LiveRed)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "LIVE",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

@Composable
private fun FloatingBarActionButton(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (highlighted) AccentPurple else SurfaceElevated
            )
            .border(
                width = 1.dp,
                color = if (highlighted) AccentPurpleGlow.copy(alpha = 0.4f) else BorderSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickEditSlidesDialog(
    title: String,
    slides: List<String>,
    onSave: (String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var editedTitle by remember { mutableStateOf(title) }
    var rawLyrics by remember { mutableStateOf(slides.joinToString("\n\n")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = "Edit Slide Lirik",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { editedTitle = it },
                    label = { Text("Judul") },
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
                    value = rawLyrics,
                    onValueChange = { rawLyrics = it },
                    label = { Text("Lirik (pisahkan bait dengan baris kosong)") },
                    minLines = 6,
                    maxLines = 10,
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
                    val split = SlideCodec.autoSplitLyrics(rawLyrics)
                    if (split.isNotEmpty()) {
                        onSave(editedTitle, split)
                    }
                },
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
private fun CreateOrRenameSetlistDialog(
    initialName: String,
    isNew: Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var setlistName by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text(
                text = if (isNew) "Buat Setlist Baru" else "Ubah Nama Setlist",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = setlistName,
                onValueChange = { setlistName = it },
                label = { Text("Nama Setlist") },
                placeholder = { Text("Contoh: Ibadah Pagi") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPurpleGlow,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = setlistName.trim()
                    if (trimmed.isNotEmpty()) {
                        onSave(trimmed)
                    }
                },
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