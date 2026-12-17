package com.simpleworship.app

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.FormatClear
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.ui.MainTab
import com.simpleworship.app.ui.MainViewModel
import com.simpleworship.app.ui.components.MediaBackgroundLayer
import com.simpleworship.app.ui.components.QrServerDialog
import com.simpleworship.app.ui.components.SlideOutputCanvas
import com.simpleworship.app.ui.screens.BibleScreen
import com.simpleworship.app.ui.screens.LiveScreen
import com.simpleworship.app.ui.screens.MediaScreen
import com.simpleworship.app.ui.screens.SongsScreen
import com.simpleworship.app.ui.screens.SplashScreen
import com.simpleworship.app.ui.theme.DmSansFontFamily
import com.simpleworship.app.ui.theme.FreezeOrange
import com.simpleworship.app.ui.theme.JetBrainsMonoFontFamily
import com.simpleworship.app.ui.theme.LiveRed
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
import com.simpleworship.app.ui.theme.SimpleWorshipTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val app = application as SimpleWorshipApp
        app.externalDisplayManager.startListening()

        setContent {
            SimpleWorshipTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(400),
                    label = "splash_transition"
                ) { splashActive ->
                    if (splashActive) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        SimpleWorshipMainRoot(viewModel = viewModel)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (application as SimpleWorshipApp).externalDisplayManager.refreshExternalDisplay()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            val app = application as SimpleWorshipApp
            app.externalDisplayManager.stopListening()
            app.localWebServer.stop()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleWorshipMainRoot(viewModel: MainViewModel) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.LIVE) }
    var showQrDialog by remember { mutableStateOf(false) }
    var isPreviewExpanded by rememberSaveable { mutableStateOf(true) }
    var showAlertDialog by remember { mutableStateOf(false) }
    var alertDraftText by remember { mutableStateOf("") }
    var showBackgroundSheet by remember { mutableStateOf(false) }

    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val mediaItems by viewModel.mediaItems.collectAsStateWithLifecycle()
    val isServerRunning by viewModel.isServerRunning.collectAsStateWithLifecycle()
    val serverUrl by viewModel.serverUrl.collectAsStateWithLifecycle()
    val connectedClients by viewModel.connectedWebClients.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    Scaffold(
        containerColor = OliveBgDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp)
            )
        }
    ) { innerPadding ->
        val isTablet = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp >= 600.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OliveBgDark)
                .padding(innerPadding)
        ) {
            if (isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    TabletOliveNavigationRail(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it },
                        isConnectedDisplay = liveState.isConnectedExternalDisplay,
                        deviceName = liveState.externalDisplayName,
                        isServerRunning = isServerRunning,
                        serverUrl = serverUrl,
                        onQrClick = {
                            viewModel.refreshServerUrl()
                            showQrDialog = true
                        }
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        RenderSelectedTabContent(
                            selectedTab = selectedTab,
                            viewModel = viewModel
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        OliveMobileTopBar(
                            isConnected = liveState.isConnectedExternalDisplay,
                            deviceName = liveState.externalDisplayName,
                            isServerRunning = isServerRunning,
                            onQrClick = {
                                viewModel.refreshServerUrl()
                                showQrDialog = true
                            }
                        )

                        PersistentStitchLiveConsole(
                            state = liveState,
                            expanded = isPreviewExpanded,
                            onToggleExpand = { isPreviewExpanded = !isPreviewExpanded },
                            onPrevSlide = viewModel::prevSlide,
                            onNextSlide = viewModel::nextSlide,
                            onOpenBackground = { showBackgroundSheet = true },
                            onToggleClearText = viewModel::toggleClearText,
                            onToggleBlackScreen = viewModel::toggleBlackScreen,
                            onToggleFreeze = viewModel::toggleFreeze,
                            onAlertClick = {
                                if (liveState.isAlertActive) {
                                    viewModel.dismissAlert()
                                } else {
                                    alertDraftText = liveState.alertText
                                    showAlertDialog = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            RenderSelectedTabContent(
                                selectedTab = selectedTab,
                                viewModel = viewModel
                            )
                        }
                    }

                    OliveFloatingPillBottomNav(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    if (showQrDialog) {
        QrServerDialog(
            isRunning = isServerRunning,
            serverUrl = serverUrl,
            connectedClients = connectedClients,
            onToggleServer = viewModel::toggleWebServer,
            onDismiss = { showQrDialog = false }
        )
    }

    if (showBackgroundSheet) {
        val visualMedia = remember(mediaItems) {
            mediaItems.filter { it.type == "IMAGE" || it.type == "VIDEO" }
        }
        ModalBottomSheet(
            onDismissRequest = { showBackgroundSheet = false },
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
                            val isActive = item.id == liveState.displaySettings.activeBackgroundId
                            Box(
                                modifier = Modifier
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isActive) 2.dp else 1.dp,
                                        color = if (isActive) OliveLimePrimary else OliveOutlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.selectActiveBackground(item)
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

    if (showAlertDialog) {
        AlertDialog(
            onDismissRequest = { showAlertDialog = false },
            containerColor = OliveSurfaceContainer,
            titleContentColor = OliveTextPrimary,
            textContentColor = OliveTextSecondary,
            title = {
                Text(
                    text = "Tampilkan Alert / Pengumuman",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                OutlinedTextField(
                    value = alertDraftText,
                    onValueChange = { alertDraftText = it },
                    placeholder = { Text("Contoh: Parkir motor harap dirapikan...") },
                    singleLine = false,
                    maxLines = 3,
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
                        if (alertDraftText.isNotBlank()) {
                            viewModel.showAlert(alertDraftText.trim())
                        }
                        showAlertDialog = false
                    },
                    shape = CircleShape,
                ) {
                    Text("Tampilkan", fontWeight = FontWeight.Bold,color = OliveLimeOnPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAlertDialog = false }) {
                    Text("Batal", color = OliveTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun RenderSelectedTabContent(
    selectedTab: MainTab,
    viewModel: MainViewModel
) {
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val setlist by viewModel.setlist.collectAsStateWithLifecycle()
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val mediaItems by viewModel.mediaItems.collectAsStateWithLifecycle()
    val bibleBooks by viewModel.bibleBooks.collectAsStateWithLifecycle()
    val selectedBook by viewModel.selectedBook.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val selectedChapter by viewModel.selectedChapter.collectAsStateWithLifecycle()
    val verses by viewModel.verses.collectAsStateWithLifecycle()
    val selectedVerseNum by viewModel.selectedVerseNum.collectAsStateWithLifecycle()
    val displaySettings by viewModel.displaySettings.collectAsStateWithLifecycle()

    val availableBibleVersions by viewModel.availableBibleVersions.collectAsState()
    val activeBibleVersion by viewModel.activeBibleVersion.collectAsState()
    val downloadedBibleVersions by viewModel.downloadedBibleVersions.collectAsState()
    val downloadingVersionCode by viewModel.downloadingVersionCode.collectAsState()
    val bibleDownloadProgress by viewModel.bibleDownloadProgress.collectAsState()
    val bibleDownloadStatus by viewModel.bibleDownloadStatus.collectAsState()
    val onlineSearchResults by viewModel.onlineSearchResults.collectAsStateWithLifecycle()
    val isSearchingOnline by viewModel.isSearchingOnline.collectAsStateWithLifecycle()
    val onlineSearchError by viewModel.onlineSearchError.collectAsStateWithLifecycle()

    // File picker dokumen JSON Alkitab manual
    val importBibleJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBibleJsonFromUri(uri)
        }
    }

    when (selectedTab) {
        MainTab.LIVE -> LiveScreen(
            liveState = liveState,
            setlist = setlist,
            allSongs = songs,
            mediaItems = mediaItems,
            onSelectSlide = viewModel::selectSlide,
            onPrevSlide = viewModel::prevSlide,
            onNextSlide = viewModel::nextSlide,
            onSelectSetlistItem = viewModel::selectSetlistItem,
            onMoveSetlistUp = viewModel::moveSetlistItemUp,
            onMoveSetlistDown = viewModel::moveSetlistItemDown,
            onRemoveSetlistItem = viewModel::removeSetlistItem,
            onAddSongToSetlist = viewModel::addSongToSetlist,
            onToggleClearText = viewModel::toggleClearText,
            onToggleBlackScreen = viewModel::toggleBlackScreen,
            onToggleFreeze = viewModel::toggleFreeze,
            onShowAlert = viewModel::showAlert,
            onDismissAlert = viewModel::dismissAlert,
            onSelectBackground = viewModel::selectActiveBackground,
            onUpdateCurrentSlides = { newTitle, slides ->
                viewModel.updateCurrentItemSlides(newTitle, slides)
            },
            onRenameSetlist = { newTitle ->
                viewModel.updateSetlistTitle(newTitle)
            },
            showEmbeddedMobileConsole = false
        )

        MainTab.SONGS -> SongsScreen(
            songs = songs,
            onAddToSetlist = viewModel::addSongToSetlist,
            onSaveSong = viewModel::saveSong,
            onDeleteSong = viewModel::deleteSong,
            onlineResults = onlineSearchResults,
            isSearchingOnline = isSearchingOnline,
            onlineSearchError = onlineSearchError,
            onSearchOnline = viewModel::searchSongsOnline,
            onImportOnlineSong = viewModel::importOnlineSong,
            setlist = setlist,
            liveState = liveState,
            mediaItems = mediaItems,
            onPrevSlide = viewModel::prevSlide,
            onNextSlide = viewModel::nextSlide,
            onToggleClearText = viewModel::toggleClearText,
            onToggleBlackScreen = viewModel::toggleBlackScreen,
            onToggleFreeze = viewModel::toggleFreeze,
            onShowAlert = viewModel::showAlert,
            onDismissAlert = viewModel::dismissAlert,
            onSelectBackground = viewModel::selectActiveBackground
        )

        MainTab.BIBLE -> BibleScreen(
            books = bibleBooks,
            selectedBook = selectedBook,
            chapters = chapters,
            selectedChapter = selectedChapter,
            verses = verses,
            selectedVerseNum = selectedVerseNum,
            liveState = liveState,
            activeVersionCode = activeBibleVersion,
            availableVersions = availableBibleVersions,
            downloadedVersions = downloadedBibleVersions,
            downloadingVersionCode = downloadingVersionCode,
            downloadProgress = bibleDownloadProgress,
            downloadStatusText = bibleDownloadStatus,
            onQuickSearch = viewModel::quickSearchBible,
            onSelectBook = viewModel::selectBibleBook,
            onSelectChapter = viewModel::selectBibleChapter,
            onSelectVerse = viewModel::selectBibleVerse,
            onAddToSetlist = viewModel::addCurrentBibleToSetlist,
            onShowLive = viewModel::showCurrentBibleLive,
            onSelectOrDownloadVersion = viewModel::selectOrDownloadBibleVersion,
            onImportBibleJson = {
                importBibleJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onPrevSlide = viewModel::prevSlide,
            onNextSlide = viewModel::nextSlide,
            onToggleClearText = viewModel::toggleClearText,
            onToggleBlackScreen = viewModel::toggleBlackScreen,
            onToggleFreeze = viewModel::toggleFreeze,
            onShowAlert = viewModel::showAlert,
            onDismissAlert = viewModel::dismissAlert
        )

        MainTab.MEDIA -> MediaScreen(
            mediaItems = mediaItems,
            settings = displaySettings,
            isAlertActive = liveState.isAlertActive,
            activeAlertText = liveState.alertText,
            onSelectBackground = viewModel::selectActiveBackground,
            onImportMediaUri = viewModel::importMediaFromUri,
            onAddAlertTemplate = viewModel::addAlertTemplate,
            onTriggerAlert = viewModel::showAlert,
            onDismissAlert = viewModel::dismissAlert,
            onDeleteMedia = viewModel::deleteMediaItem,
            onUpdateTextColor = viewModel::updateTextColor,
            onUpdateFontSize = viewModel::updateFontSize,
            onUpdateFontStyle = viewModel::updateFontStyle,
            onImportCustomFont = viewModel::importCustomFontFromUri,
            onUpdateTextPosition = viewModel::updateTextPosition,
            onUpdateDropShadow = viewModel::updateDropShadow,
            onUpdateBlackOutline = viewModel::updateBlackOutline,
            onUpdateOutputResolution = viewModel::updateOutputResolution,
            onUpdateBackgroundDimmer = viewModel::updateBackgroundDimmer,
            onUpdateAutoScaleText = viewModel::updateAutoScaleText,
            onUpdateTransitionDuration = viewModel::updateTransitionDuration
        )
    }
}

@Composable
private fun OliveMobileTopBar(
    isConnected: Boolean,
    deviceName: String,
    isServerRunning: Boolean,
    onQrClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(OliveLimePrimary),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sw2_logo),
                    contentDescription = "SW1",
                    contentScale = ContentScale.Fit
                )
            }

            Column {
                Text(
                    text = "SimpleWorship",
                    color = OliveTextPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                val statusText = when {
                    isConnected && deviceName.isNotBlank() -> "Connected • $deviceName"
                    isConnected -> "Connected • External Display"
                    isServerRunning -> "Web Stage Active • No HDMI"
                    else -> "Disconnected • No Display"
                }
                Text(
                    text = statusText,
                    color = if (isConnected || isServerRunning) OliveLimePrimary else OliveTextSecondary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(OliveWhiteSecondary)
                .clickable(onClick = onQrClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.QrCode2,
                contentDescription = "Local Stage QR",
                tint = OliveLimeOnPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PersistentStitchLiveConsole(
    state: LivePresentationState,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onOpenBackground: () -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(28.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (state.isFrozen) FreezeOrange else LiveRedBadge)
                )
                Text(
                    text = if (state.isFrozen) "FROZEN" else "LIVE OUTPUT",
                    color = OliveTextPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp
                )
                if (!expanded && state.currentText.isNotBlank()) {
                    Text(
                        text = "• ${state.currentText.replace("\n", " ")}",
                        color = OliveTextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val totalSlides = state.slides.size
            val slidePos = if (totalSlides == 0) 0 else state.currentSlideIndex + 1
            Text(
                text = "Slide $slidePos / $totalSlides",
                color = OliveTextSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(240, easing = FastOutSlowInEasing)),
            exit = shrinkVertically(tween(160, easing = FastOutSlowInEasing))
        ) {
            SlideOutputCanvas(
                state = state,
                previewScaleFactor = 0.42f,
                enableVideoPlayback = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OliveOutlineVariant, RoundedCornerShape(16.dp))
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StitchMasterPad(
                icon = Icons.Rounded.FormatClear,
                label = "Clear",
                isActive = state.isClearText,
                activeColor = OliveLimePrimary,
                activeContentColor = OliveLimeOnPrimary,
                onClick = onToggleClearText,
                modifier = Modifier.weight(1f)
            )
            StitchMasterPad(
                icon = Icons.Rounded.VisibilityOff,
                label = "Black",
                isActive = state.isBlackScreen,
                activeColor = LiveRedBadge,
                activeContentColor = Color.White,
                onClick = onToggleBlackScreen,
                modifier = Modifier.weight(1f)
            )
            StitchMasterPad(
                icon = Icons.Rounded.AcUnit,
                label = "Freeze",
                isActive = state.isFrozen,
                activeColor = FreezeOrange,
                activeContentColor = OliveLimeOnPrimary,
                onClick = onToggleFreeze,
                modifier = Modifier.weight(1f)
            )
            StitchMasterPad(
                icon = Icons.Rounded.NotificationsActive,
                label = "Alert",
                isActive = state.isAlertActive,
                activeColor = OliveLimePrimary,
                activeContentColor = OliveLimeOnPrimary,
                onClick = onAlertClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(OliveWhiteSecondary)
                    .clickable(onClick = onPrevSlide)
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Prev Slide",
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Prev Slide",
                    color = OliveLimeOnPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(OliveWhiteSecondary)
                    .clickable(onClick = onToggleExpand),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
                    contentDescription = "Collapse Preview",
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(OliveWhiteSecondary)
                    .clickable(onClick = onOpenBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = "Background",
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1.05f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(OliveLimePrimary)
                    .clickable(onClick = onNextSlide)
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Next Slide",
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Next Slide",
                    color = OliveLimeOnPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }

    }
}

@Composable
private fun StitchMasterPad(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    activeContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isActive) activeColor else OliveSurfaceHigh
    val contentColor = if (isActive) activeContentColor else OliveTextPrimary

    Column(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isActive) activeColor else OliveOutlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = contentColor,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun OliveFloatingPillBottomNav(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple(MainTab.LIVE, Icons.Rounded.Sensors, "Live"),
        Triple(MainTab.SONGS, Icons.Rounded.LibraryMusic, "Songs"),
        Triple(MainTab.BIBLE, Icons.Rounded.AutoStories, "Bible"),
        Triple(MainTab.MEDIA, Icons.Rounded.PermMedia, "Media")
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(CircleShape)
            .background(OliveWhiteSecondary)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (tab, icon, label) ->
            val isSelected = tab == selectedTab
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) OliveLimeOnPrimary else Color.Transparent)
                    .clickable { onSelectTab(tab) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isSelected) OliveWhiteSecondary else OliveTextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun TabletOliveNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    isConnectedDisplay: Boolean,
    deviceName: String,
    isServerRunning: Boolean,
    serverUrl: String,
    onQrClick: () -> Unit
) {
    val navItems = listOf(
        Triple(MainTab.LIVE, Icons.Rounded.Sensors, "Live"),
        Triple(MainTab.SONGS, Icons.Rounded.LibraryMusic, "Songs"),
        Triple(MainTab.BIBLE, Icons.Rounded.AutoStories, "Bible"),
        Triple(MainTab.MEDIA, Icons.Rounded.PermMedia, "Media")
    )

    Column(
        modifier = Modifier
            .width(196.dp)
            .fillMaxHeight()
            .background(OliveBgDark)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(OliveLimePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sw2_logo), // Pastikan sudah memakai file SW1_2.png
                        contentDescription = "Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Column {
                    Text(
                        text = "SimpleWorship",
                        color = OliveTextPrimary,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = if (isConnectedDisplay) deviceName.ifBlank { "Display Active" } else "No External Display",
                        color = OliveTextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(OliveWhiteSecondary)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                navItems.forEach { (tab, icon, label) ->
                    val isSelected = tab == selectedTab
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) OliveLimeOnPrimary else Color.Transparent)
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) OliveWhiteSecondary else OliveTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = label,
                            color = if (isSelected) OliveWhiteSecondary else OliveTextMuted,
                            fontFamily = DmSansFontFamily,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(OliveSurfaceContainer)
                .border(1.dp, OliveOutlineVariant, RoundedCornerShape(20.dp))
                .clickable(onClick = onQrClick)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OliveWhiteSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "Local Stage QR",
                        tint = OliveLimeOnPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isServerRunning) OliveLimePrimary.copy(alpha = 0.2f)
                            else LiveRedBadge.copy(alpha = 0.2f)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isServerRunning) "Online" else "Offline",
                        color = if (isServerRunning) OliveLimePrimary else LiveRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column {
                Text(
                    text = "Local Stage QR",
                    color = OliveTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = serverUrl.removePrefix("http://").ifBlank { "Tap to start server" },
                    color = OliveTextPrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}