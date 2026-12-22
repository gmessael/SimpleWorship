package com.simpleworship.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.data.local.BibleVerseEntity
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.remote.BibleVersionInfo
import com.simpleworship.app.ui.components.BackgroundPickerBottomSheet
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
import com.simpleworship.app.ui.theme.OliveWhiteSecondary
import com.simpleworship.app.ui.theme.PlusJakartaFontFamily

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
    mediaItems: List<MediaItemEntity> = emptyList(),
    onQuickSearch: (String) -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerse: (Int) -> Unit,
    onAddToSetlist: () -> Unit,
    onShowLive: () -> Unit,
    onSelectOrDownloadVersion: (String) -> Unit = {},
    onImportBibleJson: () -> Unit = {},
    onSelectBackground: (MediaItemEntity) -> Unit = {},
    modifier: Modifier = Modifier,
    onPrevSlide: () -> Unit = {},
    onNextSlide: () -> Unit = {},
    onToggleClearText: () -> Unit = {},
    onToggleBlackScreen: () -> Unit = {},
    onToggleFreeze: () -> Unit = {},
    onShowAlert: (String) -> Unit = {},
    onDismissAlert: () -> Unit = {}
) {
    var quickQuery by remember { mutableStateOf("") }
    var showVersionDialog by remember { mutableStateOf(false) }
    var showAlertDialog by remember { mutableStateOf(false) }
    var showBackgroundSheet by remember { mutableStateOf(false) }
    val activeVersionInfo = remember(availableVersions, activeVersionCode) {
        availableVersions.find { it.code.equals(activeVersionCode, ignoreCase = true) }
    }

    val isTablet = LocalConfiguration.current.screenWidthDp.dp >= 600.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OliveBgDark)
    ) {
        if (isTablet) {
            BibleTabletLayout(
                books = books,
                selectedBook = selectedBook,
                chapters = chapters,
                selectedChapter = selectedChapter,
                verses = verses,
                selectedVerseNum = selectedVerseNum,
                liveState = liveState,
                activeVersionCode = activeVersionCode,
                activeVersionInfo = activeVersionInfo,
                quickQuery = quickQuery,
                onQuickQueryChange = { quickQuery = it },
                onQuickSearch = onQuickSearch,
                onOpenVersionDialog = { showVersionDialog = true },
                onSelectBook = onSelectBook,
                onSelectChapter = onSelectChapter,
                onSelectVerse = onSelectVerse,
                onAddToSetlist = onAddToSetlist,
                onShowLive = onShowLive,
                onPrevSlide = onPrevSlide,
                onNextSlide = onNextSlide,
                onToggleClearText = onToggleClearText,
                onToggleBlackScreen = onToggleBlackScreen,
                onToggleFreeze = onToggleFreeze,
                onAlertClick = {
                    if (liveState.isAlertActive) onDismissAlert()
                    else showAlertDialog = true
                },
                onOpenBackground = { showBackgroundSheet = true }
            )
        } else {
            BibleMobileLayout(
                books = books,
                selectedBook = selectedBook,
                chapters = chapters,
                selectedChapter = selectedChapter,
                verses = verses,
                selectedVerseNum = selectedVerseNum,
                liveState = liveState,
                activeVersionCode = activeVersionCode,
                activeVersionInfo = activeVersionInfo,
                quickQuery = quickQuery,
                onQuickQueryChange = { quickQuery = it },
                onQuickSearch = onQuickSearch,
                onOpenVersionDialog = { showVersionDialog = true },
                onSelectBook = onSelectBook,
                onSelectChapter = onSelectChapter,
                onSelectVerse = onSelectVerse,
                onAddToSetlist = onAddToSetlist,
                onShowLive = onShowLive
            )
        }
    }

    if (showVersionDialog) {
        BibleVersionPickerDialog(
            activeVersionCode = activeVersionCode,
            availableVersions = availableVersions,
            downloadedVersions = downloadedVersions,
            downloadingVersionCode = downloadingVersionCode,
            downloadProgress = downloadProgress,
            downloadStatusText = downloadStatusText,
            onSelectOrDownloadVersion = onSelectOrDownloadVersion,
            onImportBibleJson = onImportBibleJson,
            onDismiss = { showVersionDialog = false }
        )
    }

    if (showBackgroundSheet) {
        BackgroundPickerBottomSheet(
            mediaItems = mediaItems,
            activeBackgroundId = liveState.displaySettings.activeBackgroundId,
            onSelect = { item ->
                onSelectBackground(item)
                showBackgroundSheet = false
            },
            onDismiss = { showBackgroundSheet = false }
        )
    }

    if (showAlertDialog) {
        BibleQuickAlertDialog(
            initialText = liveState.alertText,
            onSendAlert = { msg ->
                onShowAlert(msg)
                showAlertDialog = false
            },
            onDismiss = { showAlertDialog = false }
        )
    }
}


@Composable
private fun BibleMobileLayout(
    books: List<String>,
    selectedBook: String,
    chapters: List<Int>,
    selectedChapter: Int,
    verses: List<BibleVerseEntity>,
    selectedVerseNum: Int,
    liveState: LivePresentationState,
    activeVersionCode: String,
    activeVersionInfo: BibleVersionInfo?,
    quickQuery: String,
    onQuickQueryChange: (String) -> Unit,
    onQuickSearch: (String) -> Unit,
    onOpenVersionDialog: () -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerse: (Int) -> Unit,
    onAddToSetlist: () -> Unit,
    onShowLive: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedBook, selectedChapter, selectedVerseNum, verses.size) {
        val targetIndex = verses.indexOfFirst { it.verse == selectedVerseNum }
        if (targetIndex in verses.indices) {
            listState.animateScrollToItem(index = targetIndex, scrollOffset = -12)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(OliveSurfaceContainer)
                    .border(1.dp, OliveOutlineVariant, RoundedCornerShape(28.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BIBLE READER",
                        color = OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = activeVersionInfo?.shortName ?: activeVersionCode.uppercase(),
                        color = OliveLimePrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OliveBibleSearchBar(
                        value = quickQuery,
                        onValueChange = onQuickQueryChange,
                        placeholder = "Cari ayat, mis: Yoh 3:16",
                        onSearch = { onQuickSearch(quickQuery) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    )

                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(OliveWhiteSecondary)
                            .clickable(onClick = onOpenVersionDialog)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = "Versi Alkitab",
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeVersionCode.uppercase(),
                            color = OliveLimeOnPrimary,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OliveBibleDropdown(
                        label = "Kitab $selectedBook",
                        options = books,
                        onSelect = onSelectBook,
                        modifier = Modifier.weight(1.45f)
                    )
                    OliveBibleDropdown(
                        label = "Ps. $selectedChapter",
                        options = chapters.map { it.toString() },
                        onSelect = { it.toIntOrNull()?.let(onSelectChapter) },
                        modifier = Modifier.weight(0.85f)
                    )
                    OliveBibleDropdown(
                        label = "Ay. $selectedVerseNum",
                        options = verses.map { it.verse.toString() },
                        onSelect = { it.toIntOrNull()?.let(onSelectVerse) },
                        modifier = Modifier.weight(0.85f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAddToSetlist,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveWhiteSecondary,
                            contentColor = OliveLimeOnPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ke Setlist",
                            color = OliveLimeOnPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onShowLive,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveLimePrimary,
                            contentColor = OliveLimeOnPrimary
                        ),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Slideshow,
                            contentDescription = null,
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tampilkan",
                            color = OliveLimeOnPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$selectedBook $selectedChapter",
                    color = OliveTextPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = activeVersionInfo?.fullName ?: activeVersionCode.uppercase(),
                    color = OliveTextSecondary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 160.dp)
            ) {
                items(verses, key = { it.id }) { verse ->
                    val refHeader = "${verse.bookName} ${verse.chapter}:${verse.verse}"
                    val isSelected = verse.verse == selectedVerseNum
                    val isCurrentlyLive = liveState.currentText.startsWith(refHeader)

                    OliveBibleVerseCard(
                        reference = refHeader,
                        verseNumber = verse.verse,
                        text = verse.text,
                        isSelected = isSelected,
                        isLive = isCurrentlyLive,
                        onClick = { onSelectVerse(verse.verse) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BibleTabletLayout(
    books: List<String>,
    selectedBook: String,
    chapters: List<Int>,
    selectedChapter: Int,
    verses: List<BibleVerseEntity>,
    selectedVerseNum: Int,
    liveState: LivePresentationState,
    activeVersionCode: String,
    activeVersionInfo: BibleVersionInfo?,
    quickQuery: String,
    onQuickQueryChange: (String) -> Unit,
    onQuickSearch: (String) -> Unit,
    onOpenVersionDialog: () -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerse: (Int) -> Unit,
    onAddToSetlist: () -> Unit,
    onShowLive: () -> Unit,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    onOpenBackground: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedBook, selectedChapter, selectedVerseNum, verses.size) {
        val targetIndex = verses.indexOfFirst { it.verse == selectedVerseNum }
        if (targetIndex in verses.indices) {
            listState.animateScrollToItem(index = targetIndex, scrollOffset = -12)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TabletLiveOutputCard(
                liveState = liveState,
                onPrevSlide = onPrevSlide,
                onNextSlide = onNextSlide,
                onToggleClearText = onToggleClearText,
                onToggleBlackScreen = onToggleBlackScreen,
                onToggleFreeze = onToggleFreeze,
                onAlertClick = onAlertClick,
                rightStatusText = "$selectedBook $selectedChapter:$selectedVerseNum",
                prevLabel = "Prev Verse",
                onOpenBackground = onOpenBackground,
                nextLabel = "Next Verse",
                previewScaleFactor = 0.42f,
                enableVideoPlayback = false
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(OliveSurfaceContainer)
                    .border(1.dp, OliveOutlineVariant, RoundedCornerShape(28.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BIBLE READER",
                        color = OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = activeVersionInfo?.shortName ?: activeVersionCode.uppercase(),
                        color = OliveLimePrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OliveBibleSearchBar(
                        value = quickQuery,
                        onValueChange = onQuickQueryChange,
                        placeholder = "Cari ayat, mis: Yoh 3:16",
                        onSearch = { onQuickSearch(quickQuery) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    )

                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(OliveWhiteSecondary)
                            .clickable(onClick = onOpenVersionDialog)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = "Versi Alkitab",
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeVersionCode.uppercase(),
                            color = OliveLimeOnPrimary,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OliveBibleDropdown(
                        label = "Kitab $selectedBook",
                        options = books,
                        onSelect = onSelectBook,
                        modifier = Modifier.weight(1.45f)
                    )
                    OliveBibleDropdown(
                        label = "Ps. $selectedChapter",
                        options = chapters.map { it.toString() },
                        onSelect = { it.toIntOrNull()?.let(onSelectChapter) },
                        modifier = Modifier.weight(0.85f)
                    )
                    OliveBibleDropdown(
                        label = "Ay. $selectedVerseNum",
                        options = verses.map { it.verse.toString() },
                        onSelect = { it.toIntOrNull()?.let(onSelectVerse) },
                        modifier = Modifier.weight(0.85f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAddToSetlist,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveWhiteSecondary,
                            contentColor = OliveLimeOnPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ke Setlist",
                            color = OliveLimeOnPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onShowLive,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveLimePrimary,
                            contentColor = OliveLimeOnPrimary
                        ),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Slideshow,
                            contentDescription = null,
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tampilkan",
                            color = OliveLimeOnPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$selectedBook $selectedChapter",
                    color = OliveTextPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(OliveSurfaceContainer)
                        .border(1.dp, OliveOutlineVariant, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = activeVersionInfo?.let { "${it.shortName} • ${it.fullName}" }
                            ?: activeVersionCode.uppercase(),
                        color = OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(verses, key = { it.id }) { verse ->
                    val refHeader = "${verse.bookName} ${verse.chapter}:${verse.verse}"
                    val isSelected = verse.verse == selectedVerseNum
                    val isCurrentlyLive = liveState.currentText.startsWith(refHeader)

                    OliveBibleVerseCard(
                        reference = refHeader,
                        verseNumber = verse.verse,
                        text = verse.text,
                        isSelected = isSelected,
                        isLive = isCurrentlyLive,
                        onClick = { onSelectVerse(verse.verse) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OliveBibleVerseCard(
    reference: String,
    verseNumber: Int,
    text: String,
    isSelected: Boolean,
    isLive: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isSelected) OliveLimePrimary else OliveSurfaceContainer
    val borderColor = when {
        isSelected -> OliveLimePrimary
        isLive -> LiveRedBadge
        else -> OliveOutlineVariant
    }
    val refColor = if (isSelected) OliveLimeOnPrimary else OliveLimePrimary
    val bodyColor = if (isSelected) OliveLimeOnPrimary else OliveTextSecondary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) OliveLimeOnPrimary else OliveSurfaceHigh)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = verseNumber.toString(),
                        color = if (isSelected) OliveLimePrimary else OliveTextMuted,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Text(
                    text = reference,
                    color = refColor,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            if (isLive) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(OliveLimeOnPrimary)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(LiveRedBadge)
                    )
                    Text(
                        text = "LIVE",
                        color = Color.White,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        Text(
            text = text,
            color = bodyColor,
            fontFamily = DmSansFontFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
private fun OliveBibleSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(OliveSurfaceHigh)
            .border(1.dp, OliveOutlineVariant, CircleShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = OliveTextSecondary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = OliveTextSecondary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = OliveTextPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(OliveLimePrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(22.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus pencarian",
                    tint = OliveTextSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun OliveBibleDropdown(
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
                .height(40.dp)
                .clip(CircleShape)
                .background(OliveSurfaceHigh)
                .border(
                    width = 1.dp,
                    color = if (expanded) OliveLimePrimary else OliveOutlineVariant,
                    shape = CircleShape
                )
                .clickable { expanded = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = OliveTextPrimary,
                fontFamily = DmSansFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = OliveTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = OliveSurfaceHigh
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = opt,
                            color = OliveTextPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 13.sp
                        )
                    },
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
private fun BibleVersionPickerDialog(
    activeVersionCode: String,
    availableVersions: List<BibleVersionInfo>,
    downloadedVersions: Set<String>,
    downloadingVersionCode: String?,
    downloadProgress: Float?,
    downloadStatusText: String,
    onSelectOrDownloadVersion: (String) -> Unit,
    onImportBibleJson: () -> Unit,
    onDismiss: () -> Unit
) {
    var versionSearch by remember { mutableStateOf("") }
    val filteredVersions = remember(availableVersions, versionSearch) {
        val q = versionSearch.trim()
        if (q.isEmpty()) availableVersions
        else availableVersions.filter { v ->
            v.shortName.contains(q, ignoreCase = true) ||
                    v.fullName.contains(q, ignoreCase = true) ||
                    v.language.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer,
        titleContentColor = OliveTextPrimary,
        title = {
            Text(
                text = "Pilih & Unduh Terjemahan",
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OliveBibleSearchBar(
                    value = versionSearch,
                    onValueChange = { versionSearch = it },
                    placeholder = "Cari versi (mis: KJV, NIV, TSI)...",
                    onSearch = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                )

                Button(
                    onClick = {
                        onDismiss()
                        onImportBibleJson()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OliveLimePrimary,
                        contentColor = OliveLimeOnPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.UploadFile,
                        contentDescription = null,
                        tint = OliveLimeOnPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Import File JSON Manual",
                        color = OliveLimeOnPrimary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (filteredVersions.isEmpty()) {
                    Text(
                        text = "Versi \"$versionSearch\" tidak ditemukan.",
                        color = OliveTextSecondary,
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
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isActive) OliveLimePrimary.copy(alpha = 0.16f) else OliveSurfaceHigh
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) OliveLimePrimary else OliveOutlineVariant,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable(enabled = !isDownloading) {
                                        onSelectOrDownloadVersion(version.code)
                                        if (isDownloaded) {
                                            onDismiss()
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${version.shortName} • ${version.language}",
                                        color = OliveTextPrimary,
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isDownloading && downloadStatusText.isNotBlank()) {
                                            downloadStatusText
                                        } else {
                                            version.fullName
                                        },
                                        color = if (isDownloading) OliveLimePrimary else OliveTextSecondary,
                                        fontFamily = DmSansFontFamily,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                when {
                                    isDownloading -> {
                                        CircularProgressIndicator(
                                            progress = { (downloadProgress ?: 0f).coerceIn(0f, 1f) },
                                            color = OliveLimePrimary,
                                            trackColor = OliveOutlineVariant,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    isActive -> {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Aktif",
                                            tint = OliveLimePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    !isDownloaded -> {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = "Download",
                                            tint = OliveWhiteSecondary,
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
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = OliveLimePrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun BibleQuickAlertDialog(
    initialText: String = "",
    onSendAlert: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var alertText by remember { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer,
        title = {
            Text(
                text = "Tampilkan Alert Layar",
                color = OliveTextPrimary,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = alertText,
                onValueChange = { alertText = it },
                label = { Text("Pesan pengumuman singkat") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OliveLimePrimary,
                    unfocusedBorderColor = OliveOutlineVariant,
                    focusedTextColor = OliveTextPrimary,
                    unfocusedTextColor = OliveTextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = alertText.trim()
                    if (trimmed.isNotEmpty()) onSendAlert(trimmed)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                )
            ) {
                Text(
                    text = "Tampilkan",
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