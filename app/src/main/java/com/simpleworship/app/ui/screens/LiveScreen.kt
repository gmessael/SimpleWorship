package com.simpleworship.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatClear
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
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
import com.simpleworship.app.ui.components.MediaBackgroundLayer
import com.simpleworship.app.ui.components.SlideOutputCanvas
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
import java.util.Locale

private data class SlideCardDisplayModel(
    val headerLabel: String,
    val bodyText: String,
    val isBibleVerse: Boolean
)

private fun parseSlideCardDisplay(
    rawText: String,
    slideNumber: Int,
    showSectionLabel: Boolean
): SlideCardDisplayModel {
    val trimmed = rawText.trim()
    val slashIndex = trimmed.lastIndexOf('/')

    if (slashIndex in 1 until trimmed.length - 1) {
        val candidateRef = trimmed.substring(slashIndex + 1).trim()
        val matchesBibleReference = Regex(
            """^[1-3]?\s*[A-Za-zÀ-ÿ]+(?:\s+[A-Za-zÀ-ÿ0-9]+)*\s+\d+:\d+(?:[-–]\d+)?$"""
        ).matches(candidateRef)

        if (matchesBibleReference) {
            val cleanVerseText = trimmed.substring(0, slashIndex).trim().trimEnd(',', ';')
            return SlideCardDisplayModel(
                headerLabel = candidateRef,
                bodyText = cleanVerseText,
                isBibleVerse = true
            )
        }
    }

    val lines = trimmed.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.size >= 2) {
        val lastLine = lines.last()
        val matchesBibleReference = Regex(
            """^[1-3]?\s*[A-Za-zÀ-ÿ]+(?:\s+[A-Za-zÀ-ÿ0-9]+)*\s+\d+:\d+(?:[-–]\d+)?$"""
        ).matches(lastLine)

        if (matchesBibleReference) {
            val cleanVerseText = lines.dropLast(1).joinToString("\n").trim()
            return SlideCardDisplayModel(
                headerLabel = lastLine,
                bodyText = cleanVerseText,
                isBibleVerse = true
            )
        }
    }

    val fallbackBody = if (showSectionLabel) trimmed.replace("\n", " / ") else trimmed
    return SlideCardDisplayModel(
        headerLabel = "Slide $slideNumber",
        bodyText = fallbackBody,
        isBibleVerse = false
    )
}

private fun isCurrentContentBible(
    liveState: LivePresentationState,
    setlist: List<SetlistItemEntity>
): Boolean {
    val activeSetlistType = setlist.getOrNull(liveState.currentSetlistItemIndex)?.type
    if (activeSetlistType.equals("BIBLE", ignoreCase = true) ||
        activeSetlistType.equals("VERSE", ignoreCase = true)
    ) {
        return true
    }
    return liveState.slides.any { raw ->
        parseSlideCardDisplay(
            rawText = raw,
            slideNumber = 1,
            showSectionLabel = false
        ).isBibleVerse
    }
}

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
    modifier: Modifier = Modifier,
    onRenameSetlist: (String) -> Unit = {},
    showEmbeddedMobileConsole: Boolean = false
) {
    var showAddToSetlistSheet by remember { mutableStateOf(false) }
    var showBackgroundSheet by remember { mutableStateOf(false) }
    var showEditSlidesDialog by remember { mutableStateOf(false) }
    var showCreateSetlistDialog by remember { mutableStateOf(false) }
    var showAlertDialog by remember { mutableStateOf(false) }

    val isBibleActive = remember(liveState, setlist) {
        isCurrentContentBible(liveState = liveState, setlist = setlist)
    }
    val canEditCurrentSlides = liveState.slides.isNotEmpty() && !isBibleActive

    val isTablet = LocalConfiguration.current.screenWidthDp.dp >= 600.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OliveBgDark)
    ) {
        if (isTablet) {
            LiveScreenTabletLayout(
                liveState = liveState,
                setlist = setlist,
                canEditSlides = canEditCurrentSlides,
                onSelectSlide = onSelectSlide,
                onPrevSlide = onPrevSlide,
                onNextSlide = onNextSlide,
                onSelectSetlistItem = onSelectSetlistItem,
                onRemoveSetlistItem = onRemoveSetlistItem,
                onToggleClearText = onToggleClearText,
                onToggleBlackScreen = onToggleBlackScreen,
                onToggleFreeze = onToggleFreeze,
                onAlertClick = {
                    if (liveState.isAlertActive) onDismissAlert()
                    else showAlertDialog = true
                },
                onOpenAddSong = { showAddToSetlistSheet = true },
                onOpenBackground = { showBackgroundSheet = true },
                onOpenEditSlides = {
                    if (canEditCurrentSlides) showEditSlidesDialog = true
                },
                onOpenRenameSetlist = { showCreateSetlistDialog = true }
            )
        } else {
            LiveScreenMobileLayout(
                liveState = liveState,
                setlist = setlist,
                showEmbeddedConsole = showEmbeddedMobileConsole,
                canEditSlides = canEditCurrentSlides,
                onSelectSlide = onSelectSlide,
                onPrevSlide = onPrevSlide,
                onNextSlide = onNextSlide,
                onSelectSetlistItem = onSelectSetlistItem,
                onMoveSetlistUp = onMoveSetlistUp,
                onMoveSetlistDown = onMoveSetlistDown,
                onRemoveSetlistItem = onRemoveSetlistItem,
                onToggleClearText = onToggleClearText,
                onToggleBlackScreen = onToggleBlackScreen,
                onToggleFreeze = onToggleFreeze,
                onAlertClick = {
                    if (liveState.isAlertActive) onDismissAlert()
                    else showAlertDialog = true
                },
                onOpenAddSong = { showAddToSetlistSheet = true },
                onOpenBackground = { showBackgroundSheet = true },
                onOpenEditSlides = {
                    if (canEditCurrentSlides) showEditSlidesDialog = true
                },
                onOpenRenameSetlist = { showCreateSetlistDialog = true }
            )
        }
    }

    if (showAddToSetlistSheet) {
        AddSongToSetlistBottomSheet(
            allSongs = allSongs,
            setlist = setlist,
            onAddSong = { song ->
                onAddSongToSetlist(song)
                showAddToSetlistSheet = false
            },
            onDismiss = { showAddToSetlistSheet = false }
        )
    }

    if (showBackgroundSheet) {
        SelectBackgroundBottomSheet(
            mediaItems = mediaItems,
            activeBackgroundId = liveState.displaySettings.activeBackgroundId,
            onSelect = { item ->
                onSelectBackground(item)
                showBackgroundSheet = false
            },
            onDismiss = { showBackgroundSheet = false }
        )
    }

    if (showEditSlidesDialog && canEditCurrentSlides) {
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

    if (showAlertDialog) {
        QuickAlertDialog(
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
fun MobileLiveOutputConsole(
    liveState: LivePresentationState,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onOpenBackground: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewExpanded by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(28.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (liveState.isFrozen) FreezeOrange else LiveRedBadge)
                )
                Text(
                    text = if (liveState.isFrozen) "FROZEN" else "LIVE OUTPUT",
                    color = OliveTextPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                )
            }

            val totalSlides = liveState.slides.size
            val slidePos = if (totalSlides == 0) 0 else liveState.currentSlideIndex + 1
            Text(
                text = "Slide $slidePos / $totalSlides",
                color = OliveTextSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        AnimatedVisibility(
            visible = previewExpanded,
            enter = expandVertically(animationSpec = tween(240, easing = FastOutSlowInEasing)),
            exit = shrinkVertically(animationSpec = tween(160, easing = FastOutSlowInEasing))
        ) {
            LiveOutputMonitorBox(
                liveState = liveState,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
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
                    .height(44.dp)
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
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Prev Slide",
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(OliveWhiteSecondary)
                    .clickable { previewExpanded = !previewExpanded },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (previewExpanded) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
                    contentDescription = "Toggle Preview",
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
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
                    .height(44.dp)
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
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Next Slide",
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        EmergencyControlRow(
            isClearText = liveState.isClearText,
            isBlackScreen = liveState.isBlackScreen,
            isFrozen = liveState.isFrozen,
            isAlertActive = liveState.isAlertActive,
            onToggleClearText = onToggleClearText,
            onToggleBlackScreen = onToggleBlackScreen,
            onToggleFreeze = onToggleFreeze,
            onAlertClick = onAlertClick
        )
    }
}

@Composable
private fun LiveScreenMobileLayout(
    liveState: LivePresentationState,
    setlist: List<SetlistItemEntity>,
    showEmbeddedConsole: Boolean,
    canEditSlides: Boolean,
    onSelectSlide: (Int) -> Unit,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onSelectSetlistItem: (Int) -> Unit,
    onMoveSetlistUp: (Int) -> Unit,
    onMoveSetlistDown: (Int) -> Unit,
    onRemoveSetlistItem: (SetlistItemEntity) -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    onOpenAddSong: () -> Unit,
    onOpenBackground: () -> Unit,
    onOpenEditSlides: () -> Unit,
    onOpenRenameSetlist: () -> Unit
) {
    var setlistExpanded by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(liveState.currentSlideIndex, liveState.currentSongTitle) {
        val targetIndex = liveState.currentSlideIndex
        if (targetIndex in liveState.slides.indices) {
            listState.animateScrollToItem(index = targetIndex, scrollOffset = -12)
        }
    }

    val songCount = remember(setlist) { setlist.count { it.type.equals("SONG", ignoreCase = true) } }
    val bibleCount = remember(setlist) {
        setlist.count { it.type.equals("BIBLE", ignoreCase = true) || it.type.equals("VERSE", ignoreCase = true) }
    }
    val currentSetlistName = liveState.displaySettings.setlistTitle.trim()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp)
    ) {
        if (showEmbeddedConsole) {
            MobileLiveOutputConsole(
                liveState = liveState,
                onPrevSlide = onPrevSlide,
                onNextSlide = onNextSlide,
                onToggleClearText = onToggleClearText,
                onToggleBlackScreen = onToggleBlackScreen,
                onToggleFreeze = onToggleFreeze,
                onAlertClick = onAlertClick,
                onOpenBackground = onOpenBackground
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenRenameSetlist)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (setlist.isEmpty()) "Setlist Ibadah" else currentSetlistName.ifBlank { "Setlist Ibadah" },
                    color = OliveTextPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(OliveOutlineVariant)
                )
                Text(
                    text = "$songCount Lagu • $bibleCount Ayat",
                    color = OliveTextSecondary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 12.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1
                )
            }

            val currentDisplayIndex = if (setlist.isEmpty()) 0 else liveState.currentSetlistItemIndex + 1
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(OliveSurfaceContainer)
                    .border(1.dp, OliveOutlineVariant, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$currentDisplayIndex / ${setlist.size}",
                    color = OliveLimePrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val activeTitle = liveState.currentSongTitle.ifBlank { "Pilih Lagu / Ayat" }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(OliveSurfaceContainer)
                    .border(
                        1.dp,
                        if (setlistExpanded) OliveLimePrimary else OliveOutlineVariant,
                        CircleShape
                    )
                    .clickable { setlistExpanded = !setlistExpanded }
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = activeTitle,
                    color = OliveTextPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (setlistExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Toggle Setlist",
                    tint = OliveTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Button(
                onClick = onOpenAddSong,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                modifier = Modifier.height(46.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Add",
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        AnimatedVisibility(visible = setlistExpanded) {
            SetlistOrderListCard(
                setlist = setlist,
                activeIndex = liveState.currentSetlistItemIndex,
                onSelect = { idx ->
                    onSelectSetlistItem(idx)
                    setlistExpanded = false
                },
                onMoveUp = onMoveSetlistUp,
                onMoveDown = onMoveSetlistDown,
                onRemove = onRemoveSetlistItem,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 185.dp)
                    .padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Slide Lyrics",
                color = OliveTextSecondary,
                fontFamily = DmSansFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            if (canEditSlides) {
                Text(
                    text = "Edit",
                    color = OliveTextSecondary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenEditSlides)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (liveState.slides.isEmpty()) {
            EmptySlidesPlaceholder(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 86.dp)
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                itemsIndexed(liveState.slides) { index, slideText ->
                    StitchSlideCard(
                        index = index + 1,
                        text = slideText,
                        isLive = index == liveState.currentSlideIndex,
                        showSectionLabel = false,
                        onClick = { onSelectSlide(index) }
                    )
                }
            }
        }
    }
}
@Composable
fun TabletLiveOutputCard(
    liveState: LivePresentationState,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    modifier: Modifier = Modifier,
    rightStatusText: String? = null,
    prevLabel: String = "Prev Slide",
    nextLabel: String = "Next Slide",
    onOpenBackground: (() -> Unit)? = null,
    previewScaleFactor: Float = 0.4f,
    enableVideoPlayback: Boolean = false
) {
    val resolvedRightText = rightStatusText ?: run {
        val totalSlides = liveState.slides.size
        val slidePos = if (totalSlides == 0) 0 else liveState.currentSlideIndex + 1
        "Slide $slidePos / $totalSlides"
    }

    Column(
        modifier = modifier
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (liveState.isFrozen) FreezeOrange else LiveRedBadge)
                )
                Text(
                    text = if (liveState.isFrozen) "FROZEN" else "LIVE OUTPUT",
                    color = OliveTextPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    maxLines = 1
                )
            }

            Text(
                text = resolvedRightText,
                color = OliveTextSecondary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        SlideOutputCanvas(
            state = liveState,
            previewScaleFactor = previewScaleFactor,
            enableVideoPlayback = enableVideoPlayback,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, OliveOutlineVariant, RoundedCornerShape(16.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabletMasterPadItem(
                icon = Icons.Rounded.FormatClear,
                label = "Clear",
                isActive = liveState.isClearText,
                activeColor = OliveLimePrimary,
                activeContentColor = OliveLimeOnPrimary,
                onClick = onToggleClearText,
                modifier = Modifier.weight(1f)
            )
            TabletMasterPadItem(
                icon = Icons.Rounded.VisibilityOff,
                label = "Black",
                isActive = liveState.isBlackScreen,
                activeColor = LiveRedBadge,
                activeContentColor = Color.White,
                onClick = onToggleBlackScreen,
                modifier = Modifier.weight(1f)
            )
            TabletMasterPadItem(
                icon = Icons.Rounded.AcUnit,
                label = "Freeze",
                isActive = liveState.isFrozen,
                activeColor = FreezeOrange,
                activeContentColor = OliveLimeOnPrimary,
                onClick = onToggleFreeze,
                modifier = Modifier.weight(1f)
            )
            TabletMasterPadItem(
                icon = Icons.Rounded.NotificationsActive,
                label = "Alert",
                isActive = liveState.isAlertActive,
                activeColor = OliveLimePrimary,
                activeContentColor = OliveLimeOnPrimary,
                onClick = onAlertClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(OliveWhiteSecondary)
                    .clickable(onClick = onPrevSlide),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = prevLabel,
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = prevLabel,
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            if (onOpenBackground != null) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(OliveWhiteSecondary)
                        .clickable(onClick = onOpenBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = "Background",
                        tint = OliveLimeOnPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(OliveLimePrimary)
                    .clickable(onClick = onNextSlide),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = nextLabel,
                    tint = OliveLimeOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = nextLabel,
                    color = OliveLimeOnPrimary,
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TabletMasterPadItem(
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
            .height(74.dp)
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
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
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
private fun LiveScreenTabletLayout(
    liveState: LivePresentationState,
    setlist: List<SetlistItemEntity>,
    canEditSlides: Boolean,
    onSelectSlide: (Int) -> Unit,
    onPrevSlide: () -> Unit,
    onNextSlide: () -> Unit,
    onSelectSetlistItem: (Int) -> Unit,
    onRemoveSetlistItem: (SetlistItemEntity) -> Unit,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit,
    onOpenAddSong: () -> Unit,
    onOpenBackground: () -> Unit,
    onOpenEditSlides: () -> Unit,
    onOpenRenameSetlist: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(liveState.currentSlideIndex, liveState.currentSongTitle) {
        val targetIndex = liveState.currentSlideIndex
        if (targetIndex in liveState.slides.indices) {
            listState.animateScrollToItem(index = targetIndex, scrollOffset = -12)
        }
    }

    val songCount = remember(setlist) { setlist.count { it.type.equals("SONG", ignoreCase = true) } }
    val bibleCount = remember(setlist) {
        setlist.count { it.type.equals("BIBLE", ignoreCase = true) || it.type.equals("VERSE", ignoreCase = true) }
    }
    val currentSetlistName = liveState.displaySettings.setlistTitle.trim()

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
                rightStatusText = "${
                    if (liveState.slides.isEmpty()) 0 else liveState.currentSlideIndex + 1
                } / ${liveState.slides.size}",
                onOpenBackground = onOpenBackground,
                previewScaleFactor = 0.42f,
                enableVideoPlayback = false
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(OliveSurfaceContainer)
                    .border(1.dp, OliveOutlineVariant, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenRenameSetlist)
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (setlist.isEmpty()) "Setlist Ibadah" else currentSetlistName.ifBlank { "Setlist Ibadah" },
                            color = OliveTextPrimary,
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(14.dp)
                                .background(OliveOutlineVariant)
                        )
                        Text(
                            text = "$songCount Lagu • $bibleCount Ayat",
                            color = OliveTextSecondary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onOpenAddSong,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveLimePrimary,
                            contentColor = OliveLimeOnPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = OliveLimeOnPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add",
                            color = OliveLimeOnPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (setlist.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Setlist kosong. Klik + Add untuk menambah lagu.",
                            color = OliveTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(setlist, key = { _, item -> item.id }) { idx, item ->
                            val isSelected = idx == liveState.currentSetlistItemIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape)
                                    .background(OliveSurfaceHigh)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) OliveLimePrimary else OliveOutlineVariant,
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectSetlistItem(idx) }
                                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%02d", idx + 1),
                                    color = if (isSelected) OliveLimePrimary else OliveTextMuted,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    modifier = Modifier.width(26.dp)
                                )
                                Text(
                                    text = item.title,
                                    color = OliveTextPrimary,
                                    fontFamily = DmSansFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.subtitle,
                                    color = if (isSelected) OliveLimePrimary else OliveTextSecondary,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                                IconButton(
                                    onClick = { onRemoveSetlistItem(item) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus dari setlist",
                                        tint = LiveRed.copy(alpha = 0.88f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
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
                val heading = if (liveState.currentSongTitle.isBlank()) {
                    "Belum Ada Slide"
                } else {
                    "${liveState.currentSongTitle} — Slides"
                }
                Text(
                    text = heading,
                    color = OliveTextPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (canEditSlides) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(OliveSurfaceHigh)
                            .border(1.dp, OliveOutlineVariant, CircleShape)
                            .clickable(onClick = onOpenEditSlides)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Edit",
                            color = OliveTextPrimary,
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (liveState.slides.isEmpty()) {
                EmptySlidesPlaceholder(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    itemsIndexed(liveState.slides) { index, slideText ->
                        StitchSlideCard(
                            index = index + 1,
                            text = slideText,
                            isLive = index == liveState.currentSlideIndex,
                            showSectionLabel = true,
                            onClick = { onSelectSlide(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveOutputMonitorBox(
    liveState: LivePresentationState,
    modifier: Modifier = Modifier
) {
    SlideOutputCanvas(
        state = liveState,
        previewScaleFactor = 0.42f,
        enableVideoPlayback = false,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(16.dp))
    )
}

@Composable
private fun EmergencyControlRow(
    isClearText: Boolean,
    isBlackScreen: Boolean,
    isFrozen: Boolean,
    isAlertActive: Boolean,
    onToggleClearText: () -> Unit,
    onToggleBlackScreen: () -> Unit,
    onToggleFreeze: () -> Unit,
    onAlertClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EmergencyPadButton(
            icon = Icons.Rounded.FormatClear,
            label = "Clear",
            isActive = isClearText,
            activeColor = OliveLimePrimary,
            activeContentColor = OliveLimeOnPrimary,
            onClick = onToggleClearText,
            modifier = Modifier.weight(1f)
        )
        EmergencyPadButton(
            icon = Icons.Rounded.VisibilityOff,
            label = "Black",
            isActive = isBlackScreen,
            activeColor = LiveRedBadge,
            activeContentColor = Color.White,
            onClick = onToggleBlackScreen,
            modifier = Modifier.weight(1f)
        )
        EmergencyPadButton(
            icon = Icons.Rounded.AcUnit,
            label = "Freeze",
            isActive = isFrozen,
            activeColor = FreezeOrange,
            activeContentColor = OliveLimeOnPrimary,
            onClick = onToggleFreeze,
            modifier = Modifier.weight(1f)
        )
        EmergencyPadButton(
            icon = Icons.Rounded.NotificationsActive,
            label = "Alert",
            isActive = isAlertActive,
            activeColor = OliveLimePrimary,
            activeContentColor = OliveLimeOnPrimary,
            onClick = onAlertClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun EmergencyPadButton(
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
            .height(78.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isActive) activeColor else OliveOutlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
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
private fun StitchSlideCard(
    index: Int,
    text: String,
    isLive: Boolean,
    showSectionLabel: Boolean,
    onClick: () -> Unit
) {
    val displayModel = remember(text, index, showSectionLabel) {
        parseSlideCardDisplay(
            rawText = text,
            slideNumber = index,
            showSectionLabel = showSectionLabel
        )
    }

    val cardBg = if (isLive) OliveLimePrimary else OliveSurfaceContainer
    val borderColor = if (isLive) OliveLimePrimary else OliveOutlineVariant
    val indexColor = if (isLive) OliveLimeOnPrimary.copy(alpha = 0.75f) else OliveTextMuted
    val headerColor = when {
        displayModel.isBibleVerse && isLive -> OliveLimeOnPrimary
        displayModel.isBibleVerse -> OliveLimePrimary
        isLive -> OliveLimeOnPrimary.copy(alpha = 0.7f)
        else -> OliveTextMuted
    }
    val lyricColor = if (isLive) OliveLimeOnPrimary else OliveTextSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = String.format(Locale.US, "%02d", index),
            color = indexColor,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.padding(top = 2.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            if (showSectionLabel || displayModel.isBibleVerse) {
                Text(
                    text = displayModel.headerLabel,
                    color = headerColor,
                    fontFamily = if (displayModel.isBibleVerse) PlusJakartaFontFamily else DmSansFontFamily,
                    fontSize = if (displayModel.isBibleVerse) 14.sp else 11.sp,
                    fontWeight = if (displayModel.isBibleVerse) FontWeight.Bold else FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Spacer(modifier = Modifier.height(if (displayModel.isBibleVerse) 4.dp else 2.dp))
            }
            Text(
                text = displayModel.bodyText,
                color = lyricColor,
                fontFamily = DmSansFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = if (isLive) FontWeight.SemiBold else FontWeight.Normal
            )
        }

        if (isLive) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(OliveLimeOnPrimary)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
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
}

@Composable
private fun SetlistOrderListCard(
    setlist: List<SetlistItemEntity>,
    activeIndex: Int,
    onSelect: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemove: (SetlistItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(OliveSurfaceContainer)
            .border(1.dp, OliveOutlineVariant, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (setlist.isEmpty()) {
            Text(
                text = "Setlist masih kosong. Tekan + Add untuk menambahkan lagu.",
                color = OliveTextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(8.dp)
            )
        } else {
            setlist.forEachIndexed { idx, item ->
                val isSelected = idx == activeIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) OliveLimePrimary.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable { onSelect(idx) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}.",
                        color = if (isSelected) OliveLimePrimary else OliveTextMuted,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.width(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            color = OliveTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.subtitle,
                            color = OliveTextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { onMoveUp(idx) },
                        enabled = idx > 0,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Naik",
                            tint = if (idx > 0) OliveTextSecondary else OliveTextMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onMoveDown(idx) },
                        enabled = idx < setlist.lastIndex,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Turun",
                            tint = if (idx < setlist.lastIndex) OliveTextSecondary else OliveTextMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onRemove(item) },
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

@Composable
private fun EmptySlidesPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Belum ada slide yang dipilih",
                color = OliveTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tambahkan lagu ke setlist atau pilih ayat dari tab Bible.",
                color = OliveTextSecondary,
                fontSize = 13.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSongToSetlistBottomSheet(
    allSongs: List<SongEntity>,
    setlist: List<SetlistItemEntity>,
    onAddSong: (SongEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var songSearchQuery by remember { mutableStateOf("") }
    val inSetlistSongIds = remember(setlist) {
        setlist
            .filter { it.type.equals("SONG", ignoreCase = true) }
            .map { it.refId }
            .toSet()
    }
    val inSetlistTitles = remember(setlist) {
        setlist
            .filter { it.type.equals("SONG", ignoreCase = true) }
            .map { it.title.trim().lowercase() }
            .toSet()
    }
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
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tambahkan Lagu ke Setlist",
                    color = OliveTextPrimary,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${filteredSongs.size} Lagu",
                    color = OliveLimePrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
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
                            color = OliveTextSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = songSearchQuery,
                        onValueChange = { songSearchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = OliveTextPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(OliveLimePrimary),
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
                            tint = OliveTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredSongs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Lagu tidak ditemukan di Library.",
                        color = OliveTextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(filteredSongs, key = { _, song -> song.id }) { _, song ->
                        val isInSetlist = song.id in inSetlistSongIds ||
                                song.title.trim().lowercase() in inSetlistTitles

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(OliveSurfaceHigh)
                                .border(1.dp, OliveOutlineVariant, RoundedCornerShape(16.dp))
                                .clickable(enabled = !isInSetlist) { onAddSong(song) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    color = OliveTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${song.artist} • ${SlideCodec.decode(song.slidesJson).size} Slides",
                                    color = OliveTextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            if (isInSetlist) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(OliveLimePrimary.copy(alpha = 0.16f))
                                        .border(1.dp, OliveLimePrimary, CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = OliveLimePrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "In Setlist",
                                        color = OliveLimePrimary,
                                        fontFamily = DmSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(OliveLimePrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Tambah",
                                        tint = OliveLimeOnPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectBackgroundBottomSheet(
    mediaItems: List<MediaItemEntity>,
    activeBackgroundId: Long,
    onSelect: (MediaItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val imageItems = remember(mediaItems) {
        mediaItems.filter { it.type == "IMAGE" }
    }
    val videoItems = remember(mediaItems) {
        mediaItems.filter { it.type == "VIDEO" }
    }

    // Default langsung ke tab yang sesuai dengan background aktif saat ini
    val initialTab = remember(mediaItems, activeBackgroundId) {
        val activeType = mediaItems.firstOrNull { it.id == activeBackgroundId }?.type
        if (activeType == "VIDEO") MediaCategory.VIDEO else MediaCategory.IMAGE
    }
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }

    val displayedItems = if (selectedTab == MediaCategory.IMAGE) imageItems else videoItems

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

            // Segmented Tab Switch: Gambar | Video
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(OliveSurfaceHigh)
                    .border(1.dp, OliveOutlineVariant, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BackgroundTabButton(
                    label = "Gambar (${imageItems.size})",
                    isSelected = selectedTab == MediaCategory.IMAGE,
                    onClick = { selectedTab = MediaCategory.IMAGE },
                    modifier = Modifier.weight(1f)
                )
                BackgroundTabButton(
                    label = "Video (${videoItems.size})",
                    isSelected = selectedTab == MediaCategory.VIDEO,
                    onClick = { selectedTab = MediaCategory.VIDEO },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (displayedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedTab == MediaCategory.IMAGE) {
                            "Belum ada background gambar. Tambahkan di tab Media."
                        } else {
                            "Belum ada background video. Tambahkan di tab Media."
                        },
                        color = OliveTextSecondary,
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
                    items(
                        items = displayedItems,
                        key = { it.id }
                    ) { item ->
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

                            // Badge kecil khusus di tab Video
                            if (item.type == "VIDEO") {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "VIDEO",
                                        color = OliveLimePrimary,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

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
private fun BackgroundTabButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(CircleShape)
            .background(if (isSelected) OliveLimePrimary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) OliveLimeOnPrimary else OliveTextSecondary,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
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
        containerColor = OliveSurfaceContainer,
        title = {
            Text(
                text = "Edit Slide Lirik",
                color = OliveTextPrimary,
                fontSize = 18.sp,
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
                    label = { Text("Lirik (pisahkan bait dengan baris kosong)") },
                    minLines = 6,
                    maxLines = 10,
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
                    val split = SlideCodec.autoSplitLyrics(rawLyrics)
                    if (split.isNotEmpty()) {
                        onSave(editedTitle, split)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                )
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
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
private fun CreateOrRenameSetlistDialog(
    initialName: String,
    isNew: Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var setlistName by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer,
        title = {
            Text(
                text = if (isNew) "Buat Setlist Baru" else "Ubah Nama Setlist",
                color = OliveTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = setlistName,
                onValueChange = { setlistName = it },
                label = { Text("Nama Setlist") },
                placeholder = { Text("Contoh: Setlist Ibadah") },
                singleLine = true,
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
                    val trimmed = setlistName.trim()
                    if (trimmed.isNotEmpty()) {
                        onSave(trimmed)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                )
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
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
private fun QuickAlertDialog(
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
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = alertText,
                onValueChange = { alertText = it },
                label = { Text("Pesan pengumuman singkat") },
                placeholder = { Text("Contoh: Pemilik kendaraan B 1234 XYZ harap ke parkir") },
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = OliveLimePrimary,
                    contentColor = OliveLimeOnPrimary
                )
            ) {
                Text("Tampilkan", color = OliveLimeOnPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = OliveTextSecondary)
            }
        }
    )
}