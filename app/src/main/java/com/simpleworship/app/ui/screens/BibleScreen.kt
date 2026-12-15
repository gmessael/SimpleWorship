package com.simpleworship.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.data.local.BibleVerseEntity
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.remote.BibleVersionInfo
import com.simpleworship.app.ui.theme.AccentCyan
import com.simpleworship.app.ui.theme.AccentPurple
import com.simpleworship.app.ui.theme.AccentPurpleGlow
import com.simpleworship.app.ui.theme.AmbientBackgroundBrush
import com.simpleworship.app.ui.theme.BorderActive
import com.simpleworship.app.ui.theme.BorderSubtle
import com.simpleworship.app.ui.theme.LiveRed
import com.simpleworship.app.ui.theme.SurfaceCard
import com.simpleworship.app.ui.theme.SurfaceElevated
import com.simpleworship.app.ui.theme.SurfaceGlass
import com.simpleworship.app.ui.theme.TextPrimary
import com.simpleworship.app.ui.theme.TextSecondary

@Composable
fun BibleScreen(
    books: List<String>,
    selectedBook: String,
    chapters: List<Int>,
    selectedChapter: Int,
    verses: List<BibleVerseEntity>,
    selectedVerseNum: Int,
    liveState: LivePresentationState,
    activeVersionCode: String = "tb",
    availableVersions: List<BibleVersionInfo> = emptyList(),
    downloadedVersions: Set<String> = emptySet(),
    downloadingVersionCode: String? = null,
    downloadProgress: Float? = null,
    downloadStatusText: String = "",
    onQuickSearch: (String) -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerse: (Int) -> Unit,
    onAddToSetlist: () -> Unit,
    onShowLive: () -> Unit,
    onSelectOrDownloadVersion: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var quickQuery by remember { mutableStateOf("") }
    var showVersionDialog by remember { mutableStateOf(false) }

    val activeVersionInfo = availableVersions.find { it.code.equals(activeVersionCode, ignoreCase = true) }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactSearchBar(
                    value = quickQuery,
                    onValueChange = { quickQuery = it },
                    placeholder = "Cari ayat, mis: Yoh 3:16",
                    onSearch = { onQuickSearch(quickQuery) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                )

                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceElevated)
                        .border(
                            width = 1.dp,
                            color = BorderActive,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { showVersionDialog = true }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = "Versi Alkitab",
                        tint = AccentPurpleGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activeVersionCode.uppercase(),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BibleDropdown(
                    label = selectedBook,
                    options = books,
                    onSelect = onSelectBook,
                    modifier = Modifier.weight(1.4f)
                )
                BibleDropdown(
                    label = "Ps. $selectedChapter",
                    options = chapters.map { it.toString() },
                    onSelect = { it.toIntOrNull()?.let(onSelectChapter) },
                    modifier = Modifier.weight(0.9f)
                )
                BibleDropdown(
                    label = "Ay. $selectedVerseNum",
                    options = verses.map { it.verse.toString() },
                    onSelect = { it.toIntOrNull()?.let(onSelectVerse) },
                    modifier = Modifier.weight(0.9f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$selectedBook $selectedChapter",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = activeVersionInfo?.let { "${it.shortName} • ${it.fullName}" }
                        ?: activeVersionCode.uppercase(),
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 156.dp)
            ) {
                items(verses, key = { it.id }) { verse ->
                    val refHeader = "${verse.bookName} ${verse.chapter}:${verse.verse}"
                    val isSelected = verse.verse == selectedVerseNum
                    val isCurrentlyLive = liveState.currentText.startsWith(refHeader)

                    BibleVerseCard(
                        reference = refHeader,
                        text = verse.text,
                        isSelected = isSelected,
                        isLive = isCurrentlyLive,
                        onClick = { onSelectVerse(verse.verse) }
                    )
                }
            }
        }

        // Fixed 2 Bottom Action Buttons above Bottom Nav (44.dp, radius 14.dp)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp)
                .padding(bottom = 86.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onAddToSetlist,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceGlass,
                    contentColor = TextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = AccentPurpleGlow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ke Setlist",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onShowLive,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Slideshow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tampilkan Live",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showVersionDialog) {
        var versionSearch by remember { mutableStateOf("") }
        val filteredVersions = availableVersions.filter { v ->
            val q = versionSearch.trim()
            q.isEmpty() ||
                    v.shortName.contains(q, ignoreCase = true) ||
                    v.fullName.contains(q, ignoreCase = true) ||
                    v.language.contains(q, ignoreCase = true)
        }

        AlertDialog(
            onDismissRequest = { showVersionDialog = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            title = {
                Text(
                    text = "Pilih & Unduh Terjemahan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompactSearchBar(
                        value = versionSearch,
                        onValueChange = { versionSearch = it },
                        placeholder = "Cari versi (mis: KJV, NIV, TSI)...",
                        onSearch = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    )

                    if (filteredVersions.isEmpty()) {
                        Text(
                            text = "Versi \"$versionSearch\" tidak ditemukan.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredVersions, key = { it.code }) { version ->
                                val isDownloaded = downloadedVersions.contains(version.code.lowercase())
                                val isActive = version.code.equals(activeVersionCode, ignoreCase = true)
                                val isDownloading = downloadingVersionCode.equals(version.code, ignoreCase = true)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isActive) AccentPurple.copy(alpha = 0.16f) else SurfaceElevated
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isActive) BorderActive else BorderSubtle,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable(enabled = !isDownloading) {
                                            onSelectOrDownloadVersion(version.code)
                                            if (isDownloaded) {
                                                showVersionDialog = false
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${version.shortName} • ${version.language}",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (isDownloading && downloadStatusText.isNotBlank()) {
                                                downloadStatusText
                                            } else {
                                                version.fullName
                                            },
                                            color = if (isDownloading) AccentCyan else TextSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    when {
                                        isDownloading -> {
                                            CircularProgressIndicator(
                                                progress = { (downloadProgress ?: 0f).coerceIn(0f, 1f) },
                                                color = AccentCyan,
                                                trackColor = BorderSubtle,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        !isDownloaded -> {
                                            Icon(
                                                imageVector = Icons.Rounded.CloudDownload,
                                                contentDescription = "Download",
                                                tint = AccentPurpleGlow,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVersionDialog = false }) {
                    Text("Tutup", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CompactSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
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
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(AccentPurpleGlow),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BibleDropdown(
    label: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceElevated
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, color = TextPrimary, fontSize = 13.sp) },
                    onClick = {
                        expanded = false
                        onSelect(opt)
                    }
                )
            }
        }
    }
}

@Composable
private fun BibleVerseCard(
    reference: String,
    text: String,
    isSelected: Boolean,
    isLive: Boolean,
    onClick: () -> Unit
) {
    val highlight = isSelected || isLive
    val bgBrush = if (highlight) {
        Brush.horizontalGradient(
            colors = listOf(AccentPurple.copy(alpha = 0.16f), SurfaceCard)
        )
    } else {
        Brush.horizontalGradient(listOf(SurfaceCard, SurfaceCard))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, if (highlight) BorderActive else BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = reference,
                color = if (highlight) AccentPurpleGlow else TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum")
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
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        Text(
            text = text,
            color = if (highlight) TextPrimary else TextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}