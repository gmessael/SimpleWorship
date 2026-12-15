package com.simpleworship.app

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.HideImage
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.ui.MainTab
import com.simpleworship.app.ui.MainViewModel
import com.simpleworship.app.ui.components.FloatingPillBottomNav
import com.simpleworship.app.ui.components.QrServerDialog
import com.simpleworship.app.ui.components.SimpleWorshipTopBar
import com.simpleworship.app.ui.components.SlideOutputCanvas
import com.simpleworship.app.ui.screens.BibleScreen
import com.simpleworship.app.ui.screens.LiveScreen
import com.simpleworship.app.ui.screens.MediaScreen
import com.simpleworship.app.ui.screens.SongsScreen
import com.simpleworship.app.ui.screens.SplashScreen
import com.simpleworship.app.ui.theme.AccentCyan
import com.simpleworship.app.ui.theme.AccentPurple
import com.simpleworship.app.ui.theme.AccentPurpleGlow
import com.simpleworship.app.ui.theme.AmbientBackgroundBrush
import com.simpleworship.app.ui.theme.BgPrimary
import com.simpleworship.app.ui.theme.BorderSubtle
import com.simpleworship.app.ui.theme.FreezeOrange
import com.simpleworship.app.ui.theme.LiveRed
import com.simpleworship.app.ui.theme.SimpleWorshipTheme
import com.simpleworship.app.ui.theme.SurfaceCard
import com.simpleworship.app.ui.theme.SurfaceElevated
import com.simpleworship.app.ui.theme.TextPrimary
import com.simpleworship.app.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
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

@Composable
private fun SimpleWorshipMainRoot(viewModel: MainViewModel) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.LIVE) }
    var showQrDialog by remember { mutableStateOf(false) }
    var isPreviewExpanded by rememberSaveable { mutableStateOf(true) }
    var showAlertDialog by remember { mutableStateOf(false) }
    var alertDraftText by remember { mutableStateOf("") }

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

    val isServerRunning by viewModel.isServerRunning.collectAsStateWithLifecycle()
    val serverUrl by viewModel.serverUrl.collectAsStateWithLifecycle()
    val connectedClients by viewModel.connectedWebClients.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val availableBibleVersions by viewModel.availableBibleVersions.collectAsState()
    val activeBibleVersion by viewModel.activeBibleVersion.collectAsState()
    val downloadedBibleVersions by viewModel.downloadedBibleVersions.collectAsState()
    val downloadingVersionCode by viewModel.downloadingVersionCode.collectAsState()
    val bibleDownloadProgress by viewModel.bibleDownloadProgress.collectAsState()
    val bibleDownloadStatus by viewModel.bibleDownloadStatus.collectAsState()
    val onlineSearchResults by viewModel.onlineSearchResults.collectAsStateWithLifecycle()
    val isSearchingOnline by viewModel.isSearchingOnline.collectAsStateWithLifecycle()
    val onlineSearchError by viewModel.onlineSearchError.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AmbientBackgroundBrush)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SimpleWorshipTopBar(
                    isConnected = liveState.isConnectedExternalDisplay,
                    deviceName = liveState.externalDisplayName,
                    isServerRunning = isServerRunning,
                    onQrClick = {
                        viewModel.refreshServerUrl()
                        showQrDialog = true
                    }
                )

                // Persistent Live Output Preview + Master Controls di semua tab
                PersistentLiveOutputPreview(
                    state = liveState,
                    expanded = isPreviewExpanded,
                    onToggleExpand = { isPreviewExpanded = !isPreviewExpanded },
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
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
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


                            }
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
                            onImportOnlineSong = viewModel::importOnlineSong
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
                            onSelectOrDownloadVersion = viewModel::selectOrDownloadBibleVersion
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
            }

            // Floating Pill Bottom Navigation Bar (4 Tabs Only)
            FloatingPillBottomNav(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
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

    if (showAlertDialog) {
        AlertDialog(
            onDismissRequest = { showAlertDialog = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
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
                        if (alertDraftText.isNotBlank()) {
                            viewModel.showAlert(alertDraftText.trim())
                        }
                        showAlertDialog = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
                ) {
                    Text("Tampilkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAlertDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PersistentLiveOutputPreview(
    state: LivePresentationState,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            // UBAH DARI SurfaceCard KE semi-transparan agar gradient belakang seamless
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
    ) {
        // Header mini yang bisa diklik untuk expand/collapse
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.isFrozen) FreezeOrange else LiveRed
                        )
                )
                Text(
                    text = if (state.isFrozen) "FROZEN" else "LIVE OUTPUT",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                if (!expanded && state.currentText.isNotBlank()) {
                    Text(
                        text = "• ${state.currentText.replace("\n", " ")}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Kecilkan Preview" else "Perbesar Preview",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        // Layar preview 16:9 yang bisa di-collapse
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(200)),
            exit = shrinkVertically(tween(200))
        ) {
            SlideOutputCanvas(
                state = state,
                previewScaleFactor = 0.42f,
                enableVideoPlayback = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            )
        }

        // Baris 4 Tombol Kontrol Master — tetap stay meskipun preview di-collapse
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MasterControlChip(
                icon = Icons.Rounded.LayersClear,
                label = "Clear Text",
                isActive = state.isClearText,
                activeColor = AccentCyan,
                onClick = onToggleClearText,
                modifier = Modifier.weight(1f)
            )
            MasterControlChip(
                icon = Icons.Rounded.HideImage,
                label = "Black",
                isActive = state.isBlackScreen,
                activeColor = LiveRed,
                onClick = onToggleBlackScreen,
                modifier = Modifier.weight(1f)
            )
            MasterControlChip(
                icon = Icons.Rounded.AcUnit,
                label = "Freeze",
                isActive = state.isFrozen,
                activeColor = FreezeOrange,
                onClick = onToggleFreeze,
                modifier = Modifier.weight(1f)
            )
            MasterControlChip(
                icon = Icons.Rounded.NotificationsActive,
                label = "Alert",
                isActive = state.isAlertActive,
                activeColor = AccentPurpleGlow,
                onClick = onAlertClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MasterControlChip(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) activeColor.copy(alpha = 0.16f) else SurfaceElevated,
        label = "master_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) activeColor.copy(alpha = 0.85f) else BorderSubtle,
        label = "master_border"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isActive) activeColor else TextSecondary,
        label = "master_fg"
    )

    Column(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            color = if (isActive) contentColor else TextPrimary,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}