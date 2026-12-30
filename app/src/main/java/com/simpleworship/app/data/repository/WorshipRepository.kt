package com.simpleworship.app.data.repository

import com.simpleworship.app.data.local.AppDatabase
import com.simpleworship.app.data.local.BibleJsonImporter
import com.simpleworship.app.data.local.BibleVerseEntity
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.local.SampleDataSeeder
import com.simpleworship.app.data.local.SetlistItemEntity
import com.simpleworship.app.data.local.SlideCodec
import com.simpleworship.app.data.local.SongEntity
import com.simpleworship.app.data.local.SongStyleCodec
import com.simpleworship.app.data.model.SongVisualStyle
import kotlinx.coroutines.flow.Flow

class WorshipRepository(private val db: AppDatabase) {
    private val songDao = db.songDao()
    private val setlistDao = db.setlistDao()
    private val mediaDao = db.mediaDao()
    private val bibleDao = db.bibleDao()

    suspend fun initialize() {
        SampleDataSeeder.seedIfEmpty(db)
    }

    // Songs
    fun observeSongs(): Flow<List<SongEntity>> = songDao.observeAll()

    suspend fun saveSong(
        id: Long = 0L,
        title: String,
        artist: String,
        slides: List<String>,
        visualStyle: SongVisualStyle = SongVisualStyle()
    ): Long {
        val now = System.currentTimeMillis()
        val entity = SongEntity(
            id = id,
            title = title.trim(),
            artist = artist.trim().ifBlank { "Anonim" },
            slidesJson = SlideCodec.encode(slides),
            styleJson = SongStyleCodec.encode(visualStyle),
            createdAt = now,
            updatedAt = now
        )
        return if (id == 0L) {
            songDao.insert(entity)
        } else {
            val existing = songDao.getById(id)
            songDao.update(entity.copy(createdAt = existing?.createdAt ?: now))
            id
        }
    }

    suspend fun deleteSong(song: SongEntity) {
        songDao.delete(song)
    }

    // Setlist
    fun observeSetlist(): Flow<List<SetlistItemEntity>> = setlistDao.observeAll()

    suspend fun addSongToSetlist(song: SongEntity): Long {
        val current = setlistDao.getAll()
        val nextOrder = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
        return setlistDao.insert(
            SetlistItemEntity(
                orderIndex = nextOrder,
                type = "SONG",
                refId = song.id,
                title = song.title,
                subtitle = song.artist,
                slidesJson = song.slidesJson,
                styleJson = song.styleJson
            )
        )
    }

    suspend fun addBibleToSetlist(referenceTitle: String, verses: List<BibleVerseEntity>): Long {
        val current = setlistDao.getAll()
        val nextOrder = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val slides = verses.map { "${it.bookName} ${it.chapter}:${it.verse}\n${it.text}" }
        return setlistDao.insert(
            SetlistItemEntity(
                orderIndex = nextOrder,
                type = "BIBLE",
                refId = verses.firstOrNull()?.id ?: 0L,
                title = referenceTitle,
                subtitle = "Ayat Alkitab",
                slidesJson = SlideCodec.encode(slides)
            )
        )
    }

    suspend fun moveSetlistItem(fromIndex: Int, toIndex: Int) {
        val list = setlistDao.getAll().toMutableList()
        if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        val reindexed = list.mapIndexed { idx, entry -> entry.copy(orderIndex = idx) }
        setlistDao.updateAll(reindexed)
    }

    suspend fun removeSetlistItem(item: SetlistItemEntity) {
        setlistDao.delete(item)
        val remaining = setlistDao.getAll().mapIndexed { idx, entry -> entry.copy(orderIndex = idx) }
        setlistDao.updateAll(remaining)
    }

    suspend fun updateSetlistItemSlides(
        item: SetlistItemEntity,
        newTitle: String,
        slides: List<String>,
        visualStyle: SongVisualStyle? = null
    ) {
        setlistDao.update(
            item.copy(
                title = newTitle,
                slidesJson = SlideCodec.encode(slides),
                styleJson = if (visualStyle != null) SongStyleCodec.encode(visualStyle) else item.styleJson
            )
        )
    }

    // Media
    fun observeMedia(): Flow<List<MediaItemEntity>> = mediaDao.observeAll()

    suspend fun addMedia(name: String, uri: String, type: String, durationLabel: String = ""): Long {
        return mediaDao.insert(
            MediaItemEntity(
                name = name,
                uri = uri,
                type = type,
                durationLabel = durationLabel,
                isBuiltIn = false
            )
        )
    }

    suspend fun deleteMedia(item: MediaItemEntity) {
        mediaDao.delete(item)
    }

    // Bible
    fun observeBibleBooks(): Flow<List<String>> = bibleDao.observeBooks()

    suspend fun getBibleChapters(bookName: String): List<Int> = bibleDao.getChaptersForBook(bookName)

    suspend fun getBibleVerses(bookName: String, chapter: Int): List<BibleVerseEntity> =
        bibleDao.getVerses(bookName, chapter)

    suspend fun findFirstBookMatch(query: String): BibleVerseEntity? =
        bibleDao.findFirstBookMatch(query)

    suspend fun searchBibleText(query: String): List<BibleVerseEntity> =
        bibleDao.searchVerses(query)

    suspend fun importBibleJson(rawJson: String): Int {
        val parsed = BibleJsonImporter.parseJson(rawJson)
        if (parsed.isNotEmpty()) {
            bibleDao.clearAll()
            bibleDao.insertAll(parsed)
        }
        return parsed.size
    }
}