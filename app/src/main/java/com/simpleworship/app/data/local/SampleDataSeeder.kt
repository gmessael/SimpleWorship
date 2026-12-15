package com.simpleworship.app.data.local

object SampleDataSeeder {

    suspend fun seedIfEmpty(db: AppDatabase) {
        val songDao = db.songDao()
        val setlistDao = db.setlistDao()
        val mediaDao = db.mediaDao()
        val bibleDao = db.bibleDao()

        if (songDao.count() == 0) {
            val songs = defaultSongs()
            // Hanya insert lagu & buat setlist awal jika list songs tidak kosong
            if (songs.isNotEmpty()) {
                songDao.insertAll(songs)

                if (setlistDao.count() == 0) {
                    val initialSetlist = songs.take(4).mapIndexed { index, song ->
                        SetlistItemEntity(
                            orderIndex = index,
                            type = "SONG",
                            refId = (index + 1).toLong(),
                            title = song.title,
                            subtitle = song.artist,
                            slidesJson = song.slidesJson
                        )
                    }
                    setlistDao.insertAll(initialSetlist)
                }
            }
        }

        if (mediaDao.count() == 0) {
            val media = defaultMediaItems()
            if (media.isNotEmpty()) {
                mediaDao.insertAll(media)
            }
        }

        if (bibleDao.count() == 0) {
            val verses = defaultBibleVerses()
            if (verses.isNotEmpty()) {
                bibleDao.insertAll(verses)
            }
        }
    }

    private fun defaultSongs(): List<SongEntity> {
        // Kosongkan dulu untuk tes empty state.
        // Nanti kalau mau pakai dummy lagi, tinggal isi ulang list ini.
        return emptyList()
    }

    private fun defaultMediaItems(): List<MediaItemEntity> {
        return listOf(
            MediaItemEntity(
                id = 1L,
                name = "Sunset Worship",
                uri = "builtin://sunset_hands",
                type = "IMAGE",
                durationLabel = "Static",
                isBuiltIn = true
            ),
            MediaItemEntity(
                id = 2L,
                name = "Blue Motion",
                uri = "builtin://blue_motion",
                type = "IMAGE",
                durationLabel = "Static",
                isBuiltIn = true
            ),
            MediaItemEntity(
                id = 3L,
                name = "Purple Ambient",
                uri = "builtin://purple_ambient",
                type = "IMAGE",
                durationLabel = "Static",
                isBuiltIn = true
            ),
            MediaItemEntity(
                id = 4L,
                name = "Cross Nature",
                uri = "builtin://cross_nature",
                type = "IMAGE",
                durationLabel = "Static",
                isBuiltIn = true
            ),
            MediaItemEntity(
                id = 5L,
                name = "Mohon Hening & Silent HP",
                uri = "Mohon menonaktifkan nada dering ponsel selama ibadah berlangsung.",
                type = "ALERT",
                durationLabel = "Template",
                isBuiltIn = true
            ),
            MediaItemEntity(
                id = 6L,
                name = "Selamat Datang Jemaat",
                uri = "Selamat Datang di Ibadah Raya Minggu — Tuhan Yesus Memberkati.",
                type = "ALERT",
                durationLabel = "Template",
                isBuiltIn = true
            ),
            MediaItemEntity(
                id = 7L,
                name = "Info Konseling & Doa",
                uri = "Bagi jemaat yang rindu didoakan, silakan menuju ruang doa setelah ibadah.",
                type = "ALERT",
                durationLabel = "Template",
                isBuiltIn = true
            )
        )
    }

    private fun defaultBibleVerses(): List<BibleVerseEntity> {
        // Kosongkan dulu untuk tes empty state.
        return emptyList()
    }
}