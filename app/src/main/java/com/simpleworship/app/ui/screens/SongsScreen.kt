package com.simpleworship.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.local.SetlistItemEntity
import com.simpleworship.app.data.local.SlideCodec
import com.simpleworship.app.data.local.SongEntity
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.data.repository.OnlineSongResult
import com.simpleworship.app.ui.components.MediaBackgroundLayer
import com.simpleworship.app.ui.theme.DmSansFontFamily
import com.simpleworship.app.ui.theme.JetBrainsMonoFontFamily
import com.simpleworship.app.ui.theme.LiveRed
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
fun SongsScreen(
    songs: List<SongEntity>,
    onAddToSetlist: (SongEntity) -> Unit,
    onSaveSong: (Long, String, String, List<String>) -> Unit,
    onDeleteSong: (SongEntity) -> Unit,
    modifier: Modifier = Modifier,
    onlineResults: List<OnlineSongResult> = emptyList(),
    isSearchingOnline: Boolean = false,
    onlineSearchError: String? = null,
    onSearchOnline: (String) -> Unit = {},
    onImportOnlineSong: (OnlineSongResult) -> Unit = {},
    setlist: List<SetlistItemEntity> = emptyList(),
    liveState: LivePresentationState? = null,
    mediaItems: List<MediaItemEntity> = emptyList(),
    onPrevSlide: () -> Unit = {},
    onNextSlide: () -> Unit = {},
    onToggleClearText: () -> Unit = {},
    onToggleBlackScreen: () -> Unit = {},
    onToggleFreeze: () -> Unit = {},
    onShowAlert: (String) -> Unit = {},
    onDismissAlert: () -> Unit = {},
    onSelectBackground: (MediaItemEntity) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var editingSong by remember { mutableStateOf<SongEntity?>(null) }
    var showSongForm by remember { mutableStateOf(false) }
    var showBackgroundSheet by remember { mutableStateOf(false) }
    var showAlertDialog by remember { mutableStateOf(false) }

    var dismissedOnlineKeys by remember { mutableStateOf(setOf<String>()) }
    var clearOnlineList by remember { mutableStateOf(false) }

    var sessionAddedIds by remember { mutableStateOf(setOf<Long>()) }
    val inSetlistSongIds = remember(setlist, sessionAddedIds) {
        val dbSongIds = setlist
            .filter { it.type.equals("SONG", ignoreCase = true) }
            .map { it.refId }
            .toSet()
        dbSongIds + sessionAddedIds
    }
    val inSetlistTitles = remember(setlist) {
        setlist
            .filter { it.type.equals("SONG", ignoreCase = true) }
            .map { it.title.trim().lowercase() }
            .toSet()
    }

    val filteredSongs = remember(songs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) songs
        else songs.filter { song ->
            song.title.lowercase().contains(q) ||
                    song.artist.lowercase().contains(q) ||
                    SlideCodec.decode(song.slidesJson).any { it.lowercase().contains(q) }
        }
    }

    val visibleOnlineResults = remember(onlineResults, dismissedOnlineKeys, clearOnlineList) {
        if (clearOnlineList) emptyList()
        else onlineResults.filter { item ->
            "${item.id}|${item.title.trim().lowercase()}" !in dismissedOnlineKeys
        }
    }

    val triggerOnlineSearch: (String) -> Unit = { rawQuery ->
        val trimmed = rawQuery.trim()
        if (trimmed.isNotEmpty() && !isSearchingOnline) {
            dismissedOnlineKeys = emptySet()
            clearOnlineList = false
            onSearchOnline(trimmed)
        }
    }

    val handleImportOnlineSong: (OnlineSongResult) -> Unit = { item ->
        dismissedOnlineKeys = dismissedOnlineKeys + "${item.id}|${item.title.trim().lowercase()}"
        clearOnlineList = true
        onImportOnlineSong(item)
    }

    val isTablet = LocalConfiguration.current.screenWidthDp.dp >= 600.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OliveBgDark)
    ) {
        if (isTablet) {
            SongsTabletLayout(
                songs = songs,
                filteredSongs = filteredSongs,
                onlineResults = visibleOnlineResults,
                isSearchingOnline = isSearchingOnline,
                onlineSearchError = if (clearOnlineList) null else onlineSearchError,
                setlist = setlist,
                inSetlistSongIds = inSetlistSongIds,
                inSetlistTitles = inSetlistTitles,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onSearchOnline = triggerOnlineSearch,
                onImportOnlineSong = handleImportOnlineSong,
                onOpenNewSong = {
                    editingSong = null
                    showSongForm = true
                },
                onAddToSetlist = { song ->
                    sessionAddedIds = sessionAddedIds + song.id
                    onAddToSetlist(song)
                },
                onEditSong = { song ->
                    editingSong = song
                    showSongForm = true
                },
                onDeleteSong = onDeleteSong,
                liveState = liveState,
                onPrevSlide = onPrevSlide,
                onNextSlide = onNextSlide,
                onToggleClearText = onToggleClearText,
                onToggleBlackScreen = onToggleBlackScreen,
                onToggleFreeze = onToggleFreeze,
                onAlertClick = {
                    if (liveState?.isAlertActive == true) onDismissAlert()
                    else showAlertDialog = true
                },
                onOpenBackground = { showBackgroundSheet = true }
            )
        } else {
            SongsMobileLayout(
                filteredSongs = filteredSongs,
                onlineResults = visibleOnlineResults,
                isSearchingOnline = isSearchingOnline,
                onlineSearchError = if (clearOnlineList) null else onlineSearchError,
                inSetlistSongIds = inSetlistSongIds,
                inSetlistTitles = inSetlistTitles,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onSearchOnline = triggerOnlineSearch,
                onImportOnlineSong = handleImportOnlineSong,
                onOpenNewSong = {
                    editingSong = null
                    showSongForm = true
                },
                onAddToSetlist = { song ->
                    sessionAddedIds = sessionAddedIds + song.id
                    onAddToSetlist(song)
                },
                onEditSong = { song ->
                    editingSong = song
                    showSongForm = true
                },
                onDeleteSong = onDeleteSong,
                activeLiveSongTitle = liveState?.currentSongTitle.orEmpty()
            )
        }
    }

    if (showSongForm) {
        OliveSongFormDialog(
            initialSong = editingSong,
            onSave = { id, title, artist, slides ->
                onSaveSong(id, title, artist, slides)
                showSongForm = false
            },
            onDismiss = { showSongForm = false }
        )
    }

    if (showBackgroundSheet && liveState != null) {
        SongsBackgroundBottomSheet(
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
        SongsQuickAlertDialog(
            initialText = liveState?.alertText.orEmpty(),
            onSendAlert = { msg ->
                onShowAlert(msg)
                showAlertDialog = false
            },
            onDismiss = { showAlertDialog = false }
        )
    }
}

@Composable
private fun SongsMobileLayout(
    filteredSongs: List<SongEntity>,
    onlineResults: List<OnlineSongResult>,
    isSearchingOnline: Boolean,
    onlineSearchError: String?,
    inSetlistSongIds: Set<Long>,
    inSetlistTitles: Set<String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchOnline: (String) -> Unit,
    onImportOnlineSong: (OnlineSongResult) -> Unit,
    onOpenNewSong: () -> Unit,
    onAddToSetlist: (SongEntity) -> Unit,
    onEditSong: (SongEntity) -> Unit,
    onDeleteSong: (SongEntity) -> Unit,
    activeLiveSongTitle: String
) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SONG LIBRARY",
                        color = OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "${filteredSongs.size} Lagu Tesimpan",
                        color = OliveTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Button(
                    onClick = onOpenNewSong,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OliveLimePrimary,
                        contentColor = OliveLimeOnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = OliveLimeOnPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "New Song",
                        color = OliveLimeOnPrimary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OlivePillSearchField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                onSearchOnline = onSearchOnline,
                isSearchingOnline = isSearchingOnline,
                placeholder = "Cari judul atau lirik..."
            )


        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daftar Lagu",
                color = OliveTextPrimary,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${filteredSongs.size} Tersedia",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            if (isSearchingOnline || !onlineSearchError.isNullOrBlank() || onlineResults.isNotEmpty()) {
                item(key = "online_search_section") {
                    OnlineSongsResultsCard(
                        query = searchQuery,
                        results = onlineResults,
                        isSearching = isSearchingOnline,
                        errorMessage = onlineSearchError,
                        onImport = onImportOnlineSong
                    )
                }
            }

            if (filteredSongs.isEmpty()) {
                item(key = "empty_local_songs") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Tidak ada lagu lokal yang cocok. Ketuk Cari Online di search bar."
                            } else {
                                "Belum ada lagu di library."
                            },
                            color = OliveTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(filteredSongs, key = { it.id }) { song ->
                    val slideCount = remember(song.slidesJson) {
                        SlideCodec.decode(song.slidesJson).size
                    }
                    val isInSetlist = song.id in inSetlistSongIds ||
                            song.title.trim().lowercase() in inSetlistTitles
                    val isCurrentlyLive = activeLiveSongTitle.isNotBlank() &&
                            song.title.equals(activeLiveSongTitle, ignoreCase = true)

                    MobileOliveSongCard(
                        song = song,
                        slideCount = slideCount,
                        isInSetlist = isInSetlist,
                        isHighlighted = isCurrentlyLive || isInSetlist,
                        onAddToSetlist = { onAddToSetlist(song) },
                        onEdit = { onEditSong(song) },
                        onDelete = { onDeleteSong(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SongsTabletLayout(
    songs: List<SongEntity>,
    filteredSongs: List<SongEntity>,
    onlineResults: List<OnlineSongResult>,
    isSearchingOnline: Boolean,
    onlineSearchError: String?,
    setlist: List<SetlistItemEntity>,
    inSetlistSongIds: Set<Long>,
    inSetlistTitles: Set<String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchOnline: (String) -> Unit,
    onImportOnlineSong: (OnlineSongResult) -> Unit,
    onOpenNewSong: () -> Unit,
    onAddToSetlist: (SongEntity) -> Unit,
    onEditSong: (SongEntity) -> Unit,
    onDeleteSong: (SongEntity) -> Unit,
    liveState: LivePresentationState?,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    onOpenBackground: () -> Unit
) {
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
            if (liveState != null) {
                TabletLiveOutputCard(
                    liveState = liveState,
                    onPrevSlide = onPrevSlide,
                    onNextSlide = onNextSlide,
                    onToggleClearText = onToggleClearText,
                    onToggleBlackScreen = onToggleBlackScreen,
                    onToggleFreeze = onToggleFreeze,
                    onAlertClick = onAlertClick,
                    rightStatusText = liveState.currentSongTitle.takeIf { it.isNotBlank() },
                    onOpenBackground = onOpenBackground,
                    previewScaleFactor = 0.42f,
                    enableVideoPlayback = false
                )
            }

            TabletSongsSetlistSummaryCard(
                setlist = setlist,
                activeLiveSongTitle = liveState?.currentSongTitle.orEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Column {
                        Text(
                            text = "SONG LIBRARY",
                            color = OliveTextSecondary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "${songs.size} Lagu Tersimpan",
                            color = OliveTextPrimary,
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onOpenNewSong,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveLimePrimary,
                            contentColor = OliveLimeOnPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "New Song",
                            color = OliveLimeOnPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OlivePillSearchField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    onSearchOnline = onSearchOnline,
                    isSearchingOnline = isSearchingOnline,
                    placeholder = "Cari judul, artis, atau lirik..."
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                if (isSearchingOnline || !onlineSearchError.isNullOrBlank() || onlineResults.isNotEmpty()) {
                    item(key = "tablet_online_search_section") {
                        OnlineSongsResultsCard(
                            query = searchQuery,
                            results = onlineResults,
                            isSearching = isSearchingOnline,
                            errorMessage = onlineSearchError,
                            onImport = onImportOnlineSong
                        )
                    }
                }

                if (filteredSongs.isEmpty()) {
                    item(key = "tablet_empty_local_songs") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(OliveSurfaceContainer)
                                .border(1.dp, OliveOutlineVariant, RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "Tidak ada lagu lokal yang cocok. Ketuk Cari Online di search bar."
                                } else {
                                    "Belum ada lagu di library."
                                },
                                color = OliveTextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    items(filteredSongs, key = { it.id }) { song ->
                        val slideCount = remember(song.slidesJson) {
                            SlideCodec.decode(song.slidesJson).size
                        }
                        val isInSetlist = song.id in inSetlistSongIds ||
                                song.title.trim().lowercase() in inSetlistTitles
                        val isCurrentlyLive = liveState?.currentSongTitle?.isNotBlank() == true &&
                                song.title.equals(liveState.currentSongTitle, ignoreCase = true)

                        MobileOliveSongCard(
                            song = song,
                            slideCount = slideCount,
                            isInSetlist = isInSetlist,
                            isHighlighted = isCurrentlyLive || isInSetlist,
                            onAddToSetlist = { onAddToSetlist(song) },
                            onEdit = { onEditSong(song) },
                            onDelete = { onDeleteSong(song) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineSongsResultsCard(
    query: String,
    results: List<OnlineSongResult>,
    isSearching: Boolean,
    errorMessage: String?,
    onImport: (OnlineSongResult) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveLimePrimary.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (query.isNotBlank()) "HASIL ONLINE • \"$query\"" else "HASIL ONLINE",
                color = OliveLimePrimary,
                fontFamily = DmSansFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${results.size} Lagu",
                color = OliveTextSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (isSearching) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    color = OliveLimePrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Mencari lirik lagu secara online...",
                    color = OliveTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = LiveRed,
                fontSize = 12.sp
            )
        }

        results.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(OliveSurfaceHigh)
                    .border(1.dp, OliveOutlineVariant, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        color = OliveTextPrimary,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.artist} • ${item.lyrics} Slide",
                        color = OliveTextSecondary,
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = { onImport(item) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OliveLimePrimary,
                        contentColor = OliveLimeOnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = "Import",
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OliveLimeOnPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun OlivePillSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearchOnline: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isSearchingOnline: Boolean = false
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val trimmedQuery = value.trim()
    val hasQuery = trimmedQuery.isNotEmpty()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(OliveSurfaceHigh)
            .border(
                width = 1.dp,
                color = if (hasQuery) OliveLimePrimary else OliveOutlineVariant,
                shape = CircleShape
            )
            .padding(start = 14.dp, end = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = if (hasQuery) OliveLimePrimary else OliveTextSecondary,
            modifier = Modifier.size(17.dp)
        )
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
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (hasQuery) {
                            keyboardController?.hide()
                            onSearchOnline(trimmedQuery)
                        }
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus pencarian",
                    tint = OliveTextSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        AnimatedVisibility(
            visible = hasQuery,
            enter = fadeIn() + expandHorizontally(expandFrom = Alignment.End),
            exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.End)
        ) {
            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(OliveLimePrimary)
                    .clickable(enabled = !isSearchingOnline) {
                        keyboardController?.hide()
                        onSearchOnline(trimmedQuery)
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isSearchingOnline) {
                    CircularProgressIndicator(
                        color = OliveLimeOnPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(13.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = "Cari Online",
                        tint = OliveLimeOnPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = if (isSearchingOnline) "Mencari..." else "Cari Online",
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TabletSongsSetlistSummaryCard(
    setlist: List<SetlistItemEntity>,
    activeLiveSongTitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ANTREAN SETLIST",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(OliveSurfaceHigh)
                    .border(1.dp, OliveOutlineVariant, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${setlist.size} Item",
                    color = OliveLimePrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        if (setlist.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Setlist kosong. Ketuk + Setlist pada lagu di kanan.",
                    color = OliveTextSecondary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(setlist, key = { _, item -> item.id }) { index, item ->
                    val isLiveItem = activeLiveSongTitle.isNotBlank() &&
                            item.title.equals(activeLiveSongTitle, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isLiveItem) OliveLimePrimary.copy(alpha = 0.16f)
                                else OliveSurfaceHigh
                            )
                            .border(
                                width = 1.dp,
                                color = if (isLiveItem) OliveLimePrimary else OliveOutlineVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${index + 1}.",
                            color = if (isLiveItem) OliveLimePrimary else OliveTextMuted,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.title,
                            color = OliveTextPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (isLiveItem) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileOliveSongCard(
    song: SongEntity,
    slideCount: Int,
    isInSetlist: Boolean,
    isHighlighted: Boolean,
    onAddToSetlist: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val cardBg = if (isHighlighted) OliveLimePrimary else OliveSurfaceContainer
    val borderColor = if (isHighlighted) OliveLimePrimary else OliveOutlineVariant
    val titleColor = if (isHighlighted) OliveLimeOnPrimary else OliveTextPrimary
    val subtitleColor = if (isHighlighted) OliveLimeOnPrimary.copy(alpha = 0.78f) else OliveTextSecondary
    val iconCircleBg = if (isHighlighted) OliveLimeOnPrimary else OliveSurfaceHigh
    val iconTint = if (isHighlighted) OliveLimePrimary else OliveWhiteSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardBg)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onEdit)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconCircleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = titleColor,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${song.artist} | $slideCount Slides",
                color = subtitleColor,
                fontFamily = DmSansFontFamily,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        SetlistStatePillButton(
            isInSetlist = isInSetlist,
            onClick = onAddToSetlist
        )

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Opsi Lagu",
                    tint = subtitleColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = OliveSurfaceHigh
            ) {
                DropdownMenuItem(
                    text = { Text("Edit Lagu", color = OliveTextPrimary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = OliveLimePrimary)
                    },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Hapus Lagu", color = LiveRed) },
                    leadingIcon = {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = LiveRed)
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}

@Composable
private fun SetlistStatePillButton(
    isInSetlist: Boolean,
    onClick: () -> Unit,
    fullWidth: Boolean = false
) {
    val bgColor = if (isInSetlist) OliveLimeOnPrimary else OliveWhiteSecondary
    val textColor = if (isInSetlist) OliveWhiteSecondary else OliveLimeOnPrimary

    Row(
        modifier = Modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .height(34.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isInSetlist) "In Setlist" else "+ Setlist",
            color = textColor,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        if (isInSetlist) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = OliveLimePrimary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun OliveSongFormDialog(
    initialSong: SongEntity?,
    onSave: (Long, String, String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initialSong?.title.orEmpty()) }
    var artist by remember { mutableStateOf(initialSong?.artist.orEmpty()) }
    var rawLyrics by remember {
        mutableStateOf(
            initialSong?.let { SlideCodec.decode(it.slidesJson).joinToString("\n\n") }.orEmpty()
        )
    }

    val splitPreview = remember(rawLyrics) { SlideCodec.autoSplitLyrics(rawLyrics) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer,
        title = {
            Text(
                text = if (initialSong == null) "Tambah Lagu Baru" else "Edit Lagu",
                color = OliveTextPrimary,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Lagu") },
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
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artis / Penyanyi") },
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
                    value = rawLyrics,
                    onValueChange = { rawLyrics = it },
                    label = { Text("Lirik Lagu (pisahkan bait dengan baris kosong)") },
                    minLines = 6,
                    maxLines = 9,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OliveLimePrimary,
                        unfocusedBorderColor = OliveOutlineVariant,
                        focusedTextColor = OliveTextPrimary,
                        unfocusedTextColor = OliveTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            val normalized = SlideCodec.autoSplitLyrics(rawLyrics).joinToString("\n\n")
                            rawLyrics = normalized
                        },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = OliveLimePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Auto-Split per Bait",
                            color = OliveTextPrimary,
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "${splitPreview.size} Slides",
                        color = OliveLimePrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val slides = SlideCodec.autoSplitLyrics(rawLyrics)
                    if (title.isNotBlank() && slides.isNotEmpty()) {
                        onSave(initialSong?.id ?: 0L, title, artist, slides)
                    }
                },
                enabled = title.isNotBlank() && splitPreview.isNotEmpty(),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SongsBackgroundBottomSheet(
    mediaItems: List<MediaItemEntity>,
    activeBackgroundId: Long,
    onSelect: (MediaItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val visualMedia = remember(mediaItems) {
        mediaItems.filter { it.type == "IMAGE" || it.type == "VIDEO" }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Pilih Background Aktif",
                color = OliveTextPrimary,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (visualMedia.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada background media. Tambahkan di tab Media.",
                        color = OliveTextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(240.dp)
                ) {
                    items(visualMedia) { item ->
                        val isActive = item.id == activeBackgroundId
                        Box(
                            modifier = Modifier
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) OliveLimePrimary else OliveOutlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelect(item) }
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
                                    .background(Color.Black.copy(alpha = 0.65f))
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

@Composable
private fun SongsQuickAlertDialog(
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