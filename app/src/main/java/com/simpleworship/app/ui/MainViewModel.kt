package com.simpleworship.app.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.simpleworship.app.SimpleWorshipApp
import com.simpleworship.app.data.local.BibleVerseEntity
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.local.SetlistItemEntity
import com.simpleworship.app.data.local.SlideCodec
import com.simpleworship.app.data.local.SongEntity
import com.simpleworship.app.data.model.DisplaySettings
import com.simpleworship.app.data.model.FontStyleOption
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.data.model.OutputResolution
import com.simpleworship.app.data.model.TextPosition
import com.simpleworship.app.data.remote.BibleVersionInfo
import com.simpleworship.app.data.remote.BibleVersionManager
import com.simpleworship.app.data.repository.OnlineSongRepository
import com.simpleworship.app.data.repository.OnlineSongResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import com.simpleworship.app.data.local.SongStyleCodec
import com.simpleworship.app.data.model.SongVisualStyle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class MainTab(val label: String) {
    LIVE("Live"),
    SONGS("Songs"),
    BIBLE("Bible"),
    MEDIA("Media")
}

private data class LiveControlFlags(
    val currentSetlistIndex: Int = 0,
    val currentSlideIndex: Int = 0,
    val isClearText: Boolean = false,
    val isBlackScreen: Boolean = false,
    val isFrozen: Boolean = false,
    val alertText: String = "",
    val isAlertActive: Boolean = false,
    val overrideBibleTitle: String? = null,
    val overrideBibleSlides: List<String>? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SimpleWorshipApp
    private val repo = app.worshipRepository
    private val settingsRepo = app.settingsRepository
    private val displayManager = app.externalDisplayManager
    private val webServer = app.localWebServer

    val songs: StateFlow<List<SongEntity>> = repo.observeSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val setlist: StateFlow<List<SetlistItemEntity>> = repo.observeSetlist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mediaItems: StateFlow<List<MediaItemEntity>> = repo.observeMedia()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bibleBooks: StateFlow<List<String>> = repo.observeBibleBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val displaySettings: StateFlow<DisplaySettings> = settingsRepo.settings

    val isServerRunning: StateFlow<Boolean> = webServer.isRunning
    val serverUrl: StateFlow<String> = webServer.serverUrl
    val connectedWebClients: StateFlow<Int> = webServer.connectedClients

    private val controlFlags = MutableStateFlow(LiveControlFlags())

    private val _selectedBook = MutableStateFlow("Yohanes")
    val selectedBook: StateFlow<String> = _selectedBook.asStateFlow()

    private val _chapters = MutableStateFlow<List<Int>>(emptyList())
    val chapters: StateFlow<List<Int>> = _chapters.asStateFlow()

    private val _selectedChapter = MutableStateFlow(3)
    val selectedChapter: StateFlow<Int> = _selectedChapter.asStateFlow()

    private val _verses = MutableStateFlow<List<BibleVerseEntity>>(emptyList())
    val verses: StateFlow<List<BibleVerseEntity>> = _verses.asStateFlow()

    private val _selectedVerseNum = MutableStateFlow(16)
    val selectedVerseNum: StateFlow<Int> = _selectedVerseNum.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // Bible Version Download & Import States
    private val _availableBibleVersions = MutableStateFlow(BibleVersionManager.availableVersions)
    val availableBibleVersions: StateFlow<List<BibleVersionInfo>> = _availableBibleVersions.asStateFlow()

    private val _activeBibleVersion = MutableStateFlow("tb")
    val activeBibleVersion: StateFlow<String> = _activeBibleVersion.asStateFlow()

    private val _downloadedBibleVersions = MutableStateFlow(
        BibleVersionManager.getDownloadedVersionCodes(application)
    )
    val downloadedBibleVersions: StateFlow<Set<String>> = _downloadedBibleVersions.asStateFlow()

    private val _downloadingVersionCode = MutableStateFlow<String?>(null)
    val downloadingVersionCode: StateFlow<String?> = _downloadingVersionCode.asStateFlow()

    private val _bibleDownloadProgress = MutableStateFlow<Float?>(null)
    val bibleDownloadProgress: StateFlow<Float?> = _bibleDownloadProgress.asStateFlow()

    private val _bibleDownloadStatus = MutableStateFlow("")
    val bibleDownloadStatus: StateFlow<String> = _bibleDownloadStatus.asStateFlow()

    // Online Song Search States (LRCLIB)
    private val _onlineSearchResults = MutableStateFlow<List<OnlineSongResult>>(emptyList())
    val onlineSearchResults: StateFlow<List<OnlineSongResult>> = _onlineSearchResults.asStateFlow()

    private val _isSearchingOnline = MutableStateFlow(false)
    val isSearchingOnline: StateFlow<Boolean> = _isSearchingOnline.asStateFlow()

    private val _onlineSearchError = MutableStateFlow<String?>(null)
    val onlineSearchError: StateFlow<String?> = _onlineSearchError.asStateFlow()

    val liveState: StateFlow<LivePresentationState> = combine(
        displayManager.displayInfo,
        setlist,
        mediaItems,
        displaySettings,
        controlFlags
    ) { displayInfo, setlistItems, mediaList, settings, flags ->
        val safeItemIndex = if (setlistItems.isEmpty()) 0
        else flags.currentSetlistIndex.coerceIn(0, setlistItems.lastIndex)
        val activeItem = setlistItems.getOrNull(safeItemIndex)

        val effectiveTitle = flags.overrideBibleTitle ?: activeItem?.title.orEmpty()
        val effectiveSubtitle = if (flags.overrideBibleTitle != null) {
            "Ayat Alkitab"
        } else {
            activeItem?.subtitle.orEmpty()
        }
        val effectiveVisualStyle = if (flags.overrideBibleTitle != null) {
            settings.visualStyle
        } else {
            activeItem?.let { SongStyleCodec.decode(it.styleJson) } ?: settings.visualStyle
        }
        val effectiveSlides = flags.overrideBibleSlides
            ?: activeItem?.let { SlideCodec.decode(it.slidesJson) }
            ?: emptyList()
        val safeSlideIdx = if (effectiveSlides.isEmpty()) 0
        else flags.currentSlideIndex.coerceIn(0, effectiveSlides.lastIndex)

        val activeMedia = mediaList.firstOrNull { it.id == settings.activeBackgroundId }
            ?: mediaList.firstOrNull { it.type == "IMAGE" || it.type == "VIDEO" }
        val mediaUri = activeMedia?.uri ?: "builtin://sunset_hands"
        val mediaCat = when {
            mediaUri.startsWith("builtin://") -> MediaCategory.BUILT_IN_GRADIENT
            activeMedia?.type == "VIDEO" -> MediaCategory.VIDEO
            else -> MediaCategory.IMAGE
        }

        LivePresentationState(
            isConnectedExternalDisplay = displayInfo.isConnected,
            externalDisplayName = displayInfo.displayName,
            currentSetlistItemIndex = safeItemIndex,
            totalSetlistItems = setlistItems.size,
            currentSongTitle = effectiveTitle,
            currentSongSubtitle = effectiveSubtitle,
            slides = effectiveSlides,
            currentSlideIndex = safeSlideIdx,
            isClearText = flags.isClearText,
            isBlackScreen = flags.isBlackScreen,
            isFrozen = flags.isFrozen,
            alertText = flags.alertText,
            isAlertActive = flags.isAlertActive,
            activeMediaUri = mediaUri,
            activeMediaType = mediaCat,
            displaySettings = settings,
            visualStyle = effectiveVisualStyle
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LivePresentationState())

    private var lastEffectiveBroadcastState: LivePresentationState = LivePresentationState()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.initialize()

            // Pastikan 66 kitab lengkap ter-load dari assets/tb.json jika belum ada atau sebelumnya terpotong
            val existingBooks = repo.observeBibleBooks().first()
            if (existingBooks.size < 66) {
                loadBundledTbJson()
            }

            val updatedBooks = repo.observeBibleBooks().first()
            val defaultBook = if (updatedBooks.contains(_selectedBook.value)) {
                _selectedBook.value
            } else {
                updatedBooks.firstOrNull() ?: "Kejadian"
            }
            loadBibleChapter(defaultBook, _selectedChapter.value, _selectedVerseNum.value)
        }
        viewModelScope.launch {
            liveState.collect { state ->
                displayManager.publishState(state)
                if (!state.isFrozen) {
                    lastEffectiveBroadcastState = state
                    webServer.publishState(state)
                } else {
                    webServer.publishState(lastEffectiveBroadcastState.copy(isFrozen = true))
                }
            }
        }
        webServer.refreshNetworkUrl()
    }

    private suspend fun loadBundledTbJson() {
        runCatching {
            val rawJson = getApplication<Application>().assets
                .open("tb.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val count = repo.importBibleJson(rawJson)
            if (count > 0) {
                _activeBibleVersion.value = "tb"
                _statusBanner.value = "Alkitab TB siap ($count ayat offline)"
            }
        }.onFailure { err ->
            _statusBanner.value = "Gagal memuat tb.json: ${err.localizedMessage}"
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    // Live Presentation Controls
    fun selectSlide(index: Int) {
        controlFlags.update {
            it.copy(currentSlideIndex = index.coerceAtLeast(0))
        }
    }

    fun nextSlide() {
        val total = liveState.value.slides.size
        if (total == 0) return
        controlFlags.update {
            val next = (it.currentSlideIndex + 1).coerceAtMost(total - 1)
            it.copy(currentSlideIndex = next)
        }
    }

    fun prevSlide() {
        controlFlags.update {
            val prev = (it.currentSlideIndex - 1).coerceAtLeast(0)
            it.copy(currentSlideIndex = prev)
        }
    }

    fun selectSetlistItem(index: Int) {
        controlFlags.update {
            it.copy(
                currentSetlistIndex = index.coerceAtLeast(0),
                currentSlideIndex = 0,
                overrideBibleTitle = null,
                overrideBibleSlides = null
            )
        }
    }

    fun moveSetlistItemUp(index: Int) {
        if (index <= 0) return
        viewModelScope.launch(Dispatchers.IO) {
            repo.moveSetlistItem(index, index - 1)
            controlFlags.update { flags ->
                when (flags.currentSetlistIndex) {
                    index -> flags.copy(currentSetlistIndex = index - 1)
                    index - 1 -> flags.copy(currentSetlistIndex = index)
                    else -> flags
                }
            }
        }
    }

    fun moveSetlistItemDown(index: Int) {
        val currentList = setlist.value
        if (index < 0 || index >= currentList.lastIndex) return
        viewModelScope.launch(Dispatchers.IO) {
            repo.moveSetlistItem(index, index + 1)
            controlFlags.update { flags ->
                when (flags.currentSetlistIndex) {
                    index -> flags.copy(currentSetlistIndex = index + 1)
                    index + 1 -> flags.copy(currentSetlistIndex = index)
                    else -> flags
                }
            }
        }
    }

    fun removeSetlistItem(item: SetlistItemEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.removeSetlistItem(item)
        }
    }

    fun toggleClearText() {
        controlFlags.update { it.copy(isClearText = !it.isClearText) }
    }

    fun toggleBlackScreen() {
        controlFlags.update { it.copy(isBlackScreen = !it.isBlackScreen) }
    }

    fun toggleFreeze() {
        controlFlags.update { it.copy(isFrozen = !it.isFrozen) }
    }

    fun showAlert(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        controlFlags.update { it.copy(alertText = trimmed, isAlertActive = true) }
    }

    fun dismissAlert() {
        controlFlags.update { it.copy(isAlertActive = false) }
    }

    fun updateCurrentItemSlides(newTitle: String, slides: List<String>) {
        val activeIdx = liveState.value.currentSetlistItemIndex
        val item = setlist.value.getOrNull(activeIdx) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repo.updateSetlistItemSlides(item, newTitle.ifBlank { item.title }, slides)
            controlFlags.update {
                it.copy(
                    currentSlideIndex = it.currentSlideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0))
                )
            }
        }
    }

    // Songs CRUD
    fun saveSong(
        id: Long = 0L,
        title: String,
        artist: String,
        slides: List<String>,
        visualStyle: SongVisualStyle = SongVisualStyle()
    ) {
        if (title.isBlank() || slides.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            repo.saveSong(
                id = id,
                title = title,
                artist = artist,
                slides = slides,
                visualStyle = visualStyle
            )
            _statusBanner.value = if (id == 0L) "Lagu \"$title\" ditambahkan" else "Lagu \"$title\" diperbarui"
        }
    }

    fun deleteSong(song: SongEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteSong(song)
            _statusBanner.value = "Lagu \"${song.title}\" dihapus"
        }
    }

    fun addSongToSetlist(song: SongEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.addSongToSetlist(song)
            _statusBanner.value = "\"${song.title}\" ditambahkan ke Setlist"
        }
    }

    // Online Song
    fun searchSongsOnline(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isSearchingOnline.value = true
            _onlineSearchError.value = null
            OnlineSongRepository.searchSongs(query)
                .onSuccess { list ->
                    _onlineSearchResults.value = list
                    if (list.isEmpty()) {
                        _onlineSearchError.value = "Lirik tidak ditemukan. Coba kata kunci lain."
                    }
                }
                .onFailure { err ->
                    _onlineSearchError.value = "Gagal terhubung: ${err.localizedMessage ?: "Cek koneksi internet"}"
                }
            _isSearchingOnline.value = false
        }
    }

    fun importOnlineSong(online: OnlineSongResult) {
        val slides = OnlineSongRepository.formatLyricsToSlides(online.lyrics, linesPerSlide = 2)
        if (slides.isEmpty()) {
            _statusBanner.value = "Lirik \"${online.title}\" kosong"
            return
        }
        saveSong(
            id = 0L,
            title = online.title,
            artist = online.artist,
            slides = slides
        )
    }

    // Bible Controls
    fun selectBibleBook(bookName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val chaps = repo.getBibleChapters(bookName)
            val firstChap = chaps.firstOrNull() ?: 1
            loadBibleChapter(bookName, firstChap, 1)
        }
    }

    fun selectBibleChapter(chapter: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            loadBibleChapter(_selectedBook.value, chapter, 1)
        }
    }

    fun selectBibleVerse(verseNumber: Int) {
        _selectedVerseNum.value = verseNumber
    }

    fun quickSearchBible(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            val regex = Regex("^([1-3]?\\s*[A-Za-z-]+)\\s*(\\d+)?(?::(\\d+))?$")
            val match = regex.find(trimmed)
            if (match != null) {
                val bookQuery = match.groupValues[1].trim()
                val chapterNum = match.groupValues[2].toIntOrNull()
                val verseNum = match.groupValues[3].toIntOrNull()
                val hit = repo.findFirstBookMatch(bookQuery)
                if (hit != null) {
                    val chaps = repo.getBibleChapters(hit.bookName)
                    val targetChap = if (chapterNum != null && chaps.contains(chapterNum)) {
                        chapterNum
                    } else {
                        chaps.firstOrNull() ?: hit.chapter
                    }
                    loadBibleChapter(hit.bookName, targetChap, verseNum ?: 1)
                    return@launch
                }
            }

            val hits = repo.searchBibleText(trimmed)
            val first = hits.firstOrNull()
            if (first != null) {
                loadBibleChapter(first.bookName, first.chapter, first.verse)
            } else {
                _statusBanner.value = "Ayat atau kitab \"$trimmed\" tidak ditemukan"
            }
        }
    }

    private suspend fun loadBibleChapter(bookName: String, chapter: Int, targetVerse: Int) {
        val chaps = repo.getBibleChapters(bookName)
        val effectiveChap = if (chaps.contains(chapter)) chapter else (chaps.firstOrNull() ?: chapter)
        val verseList = repo.getBibleVerses(bookName, effectiveChap)
        val effectiveVerse = verseList.firstOrNull { it.verse == targetVerse }?.verse
            ?: verseList.firstOrNull()?.verse
            ?: 1

        _selectedBook.value = bookName
        _chapters.value = chaps
        _selectedChapter.value = effectiveChap
        _verses.value = verseList
        _selectedVerseNum.value = effectiveVerse
    }

    fun addCurrentBibleToSetlist() {
        val list = _verses.value
        val verseObj = list.firstOrNull { it.verse == _selectedVerseNum.value } ?: list.firstOrNull() ?: return
        val refTitle = "${verseObj.bookName} ${verseObj.chapter}:${verseObj.verse}"
        viewModelScope.launch(Dispatchers.IO) {
            repo.addBibleToSetlist(refTitle, listOf(verseObj))
            _statusBanner.value = "$refTitle ditambahkan ke Setlist"
        }
    }

    fun showCurrentBibleLive() {
        val list = _verses.value
        if (list.isEmpty()) return
        val selectedIdx = list.indexOfFirst { it.verse == _selectedVerseNum.value }.coerceAtLeast(0)
        val first = list[selectedIdx]
        val title = "${first.bookName} ${first.chapter}"
        val slides = list.map { "${it.text}\n${it.bookName} ${it.chapter}:${it.verse}" }
        controlFlags.update {
            it.copy(
                overrideBibleTitle = title,
                overrideBibleSlides = slides,
                currentSlideIndex = selectedIdx
            )
        }
        _statusBanner.value = "${first.bookName} ${first.chapter}:${first.verse} tampil Live"
    }

    fun importBibleJsonFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val fileName = queryFileName(uri) ?: "custom_bible.json"
                val code = fileName.substringBeforeLast('.')
                    .lowercase()
                    .replace("[^a-z0-9_-]".toRegex(), "_")
                    .ifBlank { "custom" }

                val rawJson = app.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    ?: error("Tidak dapat membaca file JSON")

                val count = repo.importBibleJson(rawJson)
                if (count > 0) {
                    val savedFile = BibleVersionManager.getLocalJsonFile(app, code)
                    savedFile.writeText(rawJson, Charsets.UTF_8)
                    _downloadedBibleVersions.value = BibleVersionManager.getDownloadedVersionCodes(app)
                    _activeBibleVersion.value = code

                    val booksAfter = repo.observeBibleBooks().first()
                    val targetBook = if (booksAfter.contains(_selectedBook.value)) {
                        _selectedBook.value
                    } else {
                        booksAfter.firstOrNull() ?: "Kejadian"
                    }
                    loadBibleChapter(targetBook, 1, 1)
                    _statusBanner.value = "Berhasil impor $fileName ($count ayat)"
                } else {
                    _statusBanner.value = "Format JSON tidak dikenali atau ayat kosong"
                }
            }.onFailure { err ->
                _statusBanner.value = "Gagal impor JSON: ${err.localizedMessage ?: "error"}"
            }
        }
    }

    fun selectOrDownloadBibleVersion(versionCode: String) {
        val code = versionCode.lowercase()
        val localFile = BibleVersionManager.getLocalJsonFile(app, code)

        viewModelScope.launch(Dispatchers.IO) {
            if (localFile.exists() && localFile.length() > 0L) {
                loadLocalBibleVersionFile(code, localFile)
                return@launch
            }

            if (code == "tb") {
                loadBundledTbJson()
                val booksAfter = repo.observeBibleBooks().first()
                val targetBook = if (booksAfter.contains(_selectedBook.value)) {
                    _selectedBook.value
                } else {
                    booksAfter.firstOrNull() ?: "Kejadian"
                }
                loadBibleChapter(targetBook, _selectedChapter.value, _selectedVerseNum.value)
                return@launch
            }

            val versionInfo = _availableBibleVersions.value.find { it.code.equals(code, ignoreCase = true) }
                ?: run {
                    _statusBanner.value = "Versi $code tidak tersedia di server"
                    return@launch
                }

            _downloadingVersionCode.value = code
            _bibleDownloadProgress.value = 0f
            _bibleDownloadStatus.value = "Menyiapkan ${versionInfo.shortName}..."

            val downloadResult = BibleVersionManager.downloadAndSaveVersion(
                context = app,
                versionCode = code,
                onProgress = { progress, status ->
                    _bibleDownloadProgress.value = progress
                    _bibleDownloadStatus.value = status
                }
            )

            _downloadingVersionCode.value = null
            _bibleDownloadProgress.value = null
            _bibleDownloadStatus.value = ""

            downloadResult.onSuccess { savedFile ->
                _downloadedBibleVersions.value = BibleVersionManager.getDownloadedVersionCodes(app)
                loadLocalBibleVersionFile(code, savedFile)
            }.onFailure { err ->
                _statusBanner.value = "Gagal mengunduh ${versionInfo.shortName}: ${err.localizedMessage ?: "cek koneksi internet"}"
            }
        }
    }

    private suspend fun loadLocalBibleVersionFile(versionCode: String, file: File) {
        runCatching {
            val rawJson = file.readText(Charsets.UTF_8)
            val count = repo.importBibleJson(rawJson)
            if (count > 0) {
                _activeBibleVersion.value = versionCode
                val chaps = repo.getBibleChapters(_selectedBook.value)
                if (chaps.isEmpty()) {
                    val firstHit = repo.searchBibleText("").firstOrNull()
                    if (firstHit != null) {
                        loadBibleChapter(firstHit.bookName, firstHit.chapter, firstHit.verse)
                    }
                } else {
                    loadBibleChapter(_selectedBook.value, _selectedChapter.value, _selectedVerseNum.value)
                }
                _statusBanner.value = "Alkitab ${versionCode.uppercase()} siap ($count ayat offline)"
            } else {
                _statusBanner.value = "File ${versionCode.uppercase()} kosong atau format tidak sesuai"
            }
        }.onFailure { err ->
            _statusBanner.value = "Gagal memuat ${versionCode.uppercase()}: ${err.localizedMessage ?: "error"}"
        }
    }

    // Media & Settings
    fun selectActiveBackground(item: MediaItemEntity) {
        settingsRepo.update { it.copy(activeBackgroundId = item.id) }
    }

    fun importMediaFromUri(uri: Uri, type: String) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                app.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = queryFileName(uri) ?: if (type == "VIDEO") "Video Baru" else "Background Baru"
            val cleanName = displayName.substringBeforeLast('.')
            val id = repo.addMedia(
                name = cleanName,
                uri = uri.toString(),
                type = type,
                durationLabel = if (type == "VIDEO") "Loop" else "Static"
            )
            settingsRepo.update { it.copy(activeBackgroundId = id) }
            _statusBanner.value = "Media \"$cleanName\" diimpor"
        }
    }

    fun addAlertTemplate(title: String, message: String) {
        if (message.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            repo.addMedia(
                name = title.ifBlank { message.take(26) },
                uri = message.trim(),
                type = "ALERT",
                durationLabel = "Template"
            )
            _statusBanner.value = "Template Alert ditambahkan"
        }
    }

    fun deleteMediaItem(item: MediaItemEntity) {
        if (item.isBuiltIn) return
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteMedia(item)
        }
    }

    fun importCustomFontFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val originalName = queryFileName(uri) ?: "custom_font.ttf"
                val fontsDir = File(app.filesDir, "fonts").apply { mkdirs() }
                val destFile = File(fontsDir, originalName)
                app.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Tidak dapat membuka file font")
                settingsRepo.update {
                    it.copy(
                        fontStyle = FontStyleOption.CUSTOM_TTF,
                        customFontPath = destFile.absolutePath,
                        customFontName = originalName.substringBeforeLast('.')
                    )
                }
                _statusBanner.value = "Font \"$originalName\" diterapkan"
            }.onFailure { err ->
                _statusBanner.value = "Gagal memuat font: ${err.localizedMessage ?: "error"}"
            }
        }
    }

    fun updateTextColor(colorHex: Long) {
        settingsRepo.update { it.copy(textColorHex = colorHex) }
    }

    fun updateFontSize(sizeSp: Int) {
        settingsRepo.update { it.copy(fontSizeSp = sizeSp.coerceIn(18, 64)) }
    }

    fun updateFontStyle(option: FontStyleOption) {
        settingsRepo.update { it.copy(fontStyle = option) }
    }

    fun updateTextPosition(position: TextPosition) {
        settingsRepo.update { it.copy(textPosition = position) }
    }

    fun updateDropShadow(enabled: Boolean) {
        settingsRepo.update { it.copy(dropShadow = enabled) }
    }

    fun updateBlackOutline(enabled: Boolean) {
        settingsRepo.update { it.copy(blackOutline = enabled) }
    }

    fun updateOutputResolution(resolution: OutputResolution) {
        settingsRepo.update { it.copy(outputResolution = resolution) }
    }

    fun updateBackgroundDimmer(dimmer: Float) {
        settingsRepo.update { it.copy(backgroundDimmer = dimmer.coerceIn(0f, 1f)) }
    }

    fun updateAutoScaleText(enabled: Boolean) {
        settingsRepo.update { it.copy(autoScaleText = enabled) }
    }

    fun updateSetlistTitle(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        settingsRepo.update { it.copy(setlistTitle = trimmed) }
        _statusBanner.value = "Setlist \"$trimmed\" disimpan"
    }

    fun updateTransitionDuration(ms: Int) {
        settingsRepo.update { it.copy(transitionDurationMs = ms) }
    }

    // Local Web Server
    fun toggleWebServer() {
        if (webServer.isRunning.value) {
            webServer.stop()
        } else {
            webServer.start()
            webServer.publishState(
                if (liveState.value.isFrozen) lastEffectiveBroadcastState.copy(isFrozen = true)
                else liveState.value
            )
        }
    }

    fun refreshServerUrl() {
        webServer.refreshNetworkUrl()
    }

    private fun queryFileName(uri: Uri): String? {
        return runCatching {
            app.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull()
    }
}