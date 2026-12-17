package com.simpleworship.app.data.local

import org.json.JSONArray
import org.json.JSONObject

object BibleJsonImporter {

    private val canonicalBookOrder: Map<String, Int> = mapOf(
        "kejadian" to 1, "keluaran" to 2, "imamat" to 3, "bilangan" to 4, "ulangan" to 5,
        "yosua" to 6, "hakim-hakim" to 7, "rut" to 8, "1 samuel" to 9, "2 samuel" to 10,
        "1 raja-raja" to 11, "2 raja-raja" to 12, "1 tawarikh" to 13, "2 tawarikh" to 14,
        "ezra" to 15, "nehemia" to 16, "ester" to 17, "ayub" to 18, "mazmur" to 19,
        "amsal" to 20, "pengkhotbah" to 21, "kidung agung" to 22, "yesaya" to 23,
        "yeremia" to 24, "ratapan" to 25, "yehezkiel" to 26, "daniel" to 27,
        "hosea" to 28, "yoel" to 29, "amos" to 30, "obaja" to 31, "yunus" to 32,
        "mikha" to 33, "nahum" to 34, "habakuk" to 35, "zefanya" to 36, "hagai" to 37,
        "zakharia" to 38, "maleakhi" to 39,
        "matius" to 40, "markus" to 41, "lukas" to 42, "yohanes" to 43,
        "kisah para rasul" to 44, "roma" to 45, "1 korintus" to 46, "2 korintus" to 47,
        "galatia" to 48, "efesus" to 49, "filipi" to 50, "kolose" to 51,
        "1 tesalonika" to 52, "2 tesalonika" to 53, "1 timotius" to 54, "2 timotius" to 55,
        "titus" to 56, "filemon" to 57, "ibrani" to 58, "yakobus" to 59,
        "1 petrus" to 60, "2 petrus" to 61, "1 yohanes" to 62, "2 yohanes" to 63,
        "3 yohanes" to 64, "yudas" to 65, "wahyu" to 66
    )

    fun parseJson(rawJson: String): List<BibleVerseEntity> {
        val trimmed = rawJson.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) return emptyList()

        return when {
            trimmed.startsWith("[") -> parseArray(JSONArray(trimmed))
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                when {
                    root.has("verses") && root.get("verses") is JSONArray -> {
                        parseArray(root.getJSONArray("verses"))
                    }
                    root.has("books") && root.get("books") is JSONArray -> {
                        parseBooksArray(root.getJSONArray("books"))
                    }
                    root.has("data") && root.get("data") is JSONArray -> {
                        parseArray(root.getJSONArray("data"))
                    }
                    else -> parseBookMapObject(root)
                }
            }
            else -> emptyList()
        }
    }

    private fun parseArray(array: JSONArray): List<BibleVerseEntity> {
        if (array.length() == 0) return emptyList()
        val first = array.optJSONObject(0) ?: return emptyList()
        if (first.has("chapters") || first.has("pasal")) {
            return parseBooksArray(array)
        }

        val result = ArrayList<BibleVerseEntity>(array.length())
        val bookOrderMap = LinkedHashMap<String, Int>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val bookName = obj.optStringFirst("book_name", "bookName", "kitab", "book", "title")
                .ifBlank { "Kitab" }
            val abbrev = obj.optStringFirst("abbrev", "bookAbbrev", "book_abbrev", "singkatan", "abbr")
                .ifBlank { bookName.take(3) }
            val bookNumber = obj.optIntFirst("bookNumber", "book_number", "book_id", "bookId")
                ?: resolveBookNumber(bookName, bookOrderMap)
            val chapter = obj.optIntFirst("chapter", "pasal", "ch", "chapter_number") ?: 1
            val verse = obj.optIntFirst("verse", "ayat", "v", "verse_number") ?: 1
            val text = obj.optStringFirst("text", "teks", "isi", "content", "verse_text").trim()
            if (text.isNotEmpty()) {
                result.add(
                    BibleVerseEntity(
                        bookNumber = bookNumber,
                        bookName = bookName,
                        bookAbbrev = abbrev,
                        chapter = chapter,
                        verse = verse,
                        text = text
                    )
                )
            }
        }
        return result
    }

    private fun parseBooksArray(booksArray: JSONArray): List<BibleVerseEntity> {
        val result = ArrayList<BibleVerseEntity>(31200)
        val bookOrderMap = LinkedHashMap<String, Int>()

        for (b in 0 until booksArray.length()) {
            val bookObj = booksArray.optJSONObject(b) ?: continue
            val bookName = bookObj.optStringFirst("book_name", "bookName", "name", "book", "kitab", "title")
                .ifBlank { "Kitab ${b + 1}" }
            val abbrev = bookObj.optStringFirst("abbrev", "abbr", "singkatan", "bookAbbrev")
                .ifBlank { bookName.take(3) }
            val bookNumber = bookObj.optIntFirst("number", "bookNumber", "book_number", "id")
                ?: resolveBookNumber(bookName, bookOrderMap)

            val chapters = bookObj.optJSONArray("chapters") ?: bookObj.optJSONArray("pasal")
            if (chapters != null) {
                for (c in 0 until chapters.length()) {
                    when (val chapterAny = chapters.opt(c)) {
                        is JSONObject -> {
                            val chapterNum = chapterAny.optIntFirst("chapter", "pasal", "number", "id") ?: (c + 1)
                            val versesArr = chapterAny.optJSONArray("verses") ?: chapterAny.optJSONArray("ayat")
                            if (versesArr != null) {
                                appendVersesFromArray(result, bookNumber, bookName, abbrev, chapterNum, versesArr)
                            } else {
                                val versesObj = chapterAny.optJSONObject("verses") ?: chapterAny.optJSONObject("ayat")
                                if (versesObj != null) {
                                    appendVersesFromMap(result, bookNumber, bookName, abbrev, chapterNum, versesObj)
                                }
                            }
                        }
                        is JSONArray -> {
                            appendVersesFromArray(result, bookNumber, bookName, abbrev, c + 1, chapterAny)
                        }
                    }
                }
            } else {
                val chaptersObj = bookObj.optJSONObject("chapters") ?: bookObj.optJSONObject("pasal")
                if (chaptersObj != null) {
                    val chKeys = chaptersObj.keys()
                    while (chKeys.hasNext()) {
                        val chKey = chKeys.next()
                        val chNum = chKey.filter { it.isDigit() }.toIntOrNull() ?: continue
                        when (val chVal = chaptersObj.opt(chKey)) {
                            is JSONObject -> appendVersesFromMap(result, bookNumber, bookName, abbrev, chNum, chVal)
                            is JSONArray -> appendVersesFromArray(result, bookNumber, bookName, abbrev, chNum, chVal)
                        }
                    }
                }
            }
        }
        return result
    }

    /**
     * Menangani format JSON map bersarang:
     * { "Kejadian": { "1": { "1": "Pada mulanya...", "2": "..." } } }
     */
    private fun parseBookMapObject(root: JSONObject): List<BibleVerseEntity> {
        val result = ArrayList<BibleVerseEntity>(31200)
        val bookOrderMap = LinkedHashMap<String, Int>()
        val bookKeys = root.keys()

        while (bookKeys.hasNext()) {
            val bookName = bookKeys.next().trim()
            if (bookName.equals("version", true) || bookName.equals("metadata", true) || bookName.equals("info", true)) {
                continue
            }
            val chaptersObj = root.optJSONObject(bookName) ?: continue
            val bookNumber = resolveBookNumber(bookName, bookOrderMap)
            val abbrev = bookName.take(3)

            val chKeys = chaptersObj.keys()
            while (chKeys.hasNext()) {
                val chKey = chKeys.next()
                val chNum = chKey.filter { it.isDigit() }.toIntOrNull() ?: continue
                when (val versesAny = chaptersObj.opt(chKey)) {
                    is JSONObject -> appendVersesFromMap(result, bookNumber, bookName, abbrev, chNum, versesAny)
                    is JSONArray -> appendVersesFromArray(result, bookNumber, bookName, abbrev, chNum, versesAny)
                }
            }
        }
        return result
    }

    private fun appendVersesFromArray(
        target: MutableList<BibleVerseEntity>,
        bookNumber: Int,
        bookName: String,
        abbrev: String,
        chapterNum: Int,
        versesArr: JSONArray
    ) {
        for (v in 0 until versesArr.length()) {
            when (val vAny = versesArr.opt(v)) {
                is JSONObject -> {
                    val verseNum = vAny.optIntFirst("verse", "ayat", "number", "v") ?: (v + 1)
                    val text = vAny.optStringFirst("text", "teks", "isi", "content").trim()
                    if (text.isNotEmpty()) {
                        target.add(
                            BibleVerseEntity(
                                bookNumber = bookNumber,
                                bookName = bookName,
                                bookAbbrev = abbrev,
                                chapter = chapterNum,
                                verse = verseNum,
                                text = text
                            )
                        )
                    }
                }
                is String -> {
                    val clean = vAny.trim()
                    if (clean.isNotEmpty()) {
                        target.add(
                            BibleVerseEntity(
                                bookNumber = bookNumber,
                                bookName = bookName,
                                bookAbbrev = abbrev,
                                chapter = chapterNum,
                                verse = v + 1,
                                text = clean
                            )
                        )
                    }
                }
            }
        }
    }

    private fun appendVersesFromMap(
        target: MutableList<BibleVerseEntity>,
        bookNumber: Int,
        bookName: String,
        abbrev: String,
        chapterNum: Int,
        versesObj: JSONObject
    ) {
        val vKeys = versesObj.keys()
        while (vKeys.hasNext()) {
            val vKey = vKeys.next()
            val verseNum = vKey.filter { it.isDigit() }.toIntOrNull() ?: continue
            val text = versesObj.optString(vKey).trim()
            if (text.isNotEmpty()) {
                target.add(
                    BibleVerseEntity(
                        bookNumber = bookNumber,
                        bookName = bookName,
                        bookAbbrev = abbrev,
                        chapter = chapterNum,
                        verse = verseNum,
                        text = text
                    )
                )
            }
        }
    }

    private fun resolveBookNumber(bookName: String, fallbackMap: LinkedHashMap<String, Int>): Int {
        val normalized = bookName.trim().lowercase().replace("\\s+".toRegex(), " ")
        canonicalBookOrder[normalized]?.let { return it }
        return fallbackMap.getOrPut(normalized) { fallbackMap.size + 1 }
    }

    private fun JSONObject.optStringFirst(vararg keys: String): String {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val value = optString(key)
                if (value.isNotBlank()) return value
            }
        }
        return ""
    }

    private fun JSONObject.optIntFirst(vararg keys: String): Int? {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val raw = opt(key)
                when (raw) {
                    is Number -> if (raw.toInt() >= 0) return raw.toInt()
                    is String -> raw.trim().filter { it.isDigit() }.toIntOrNull()?.let { return it }
                }
            }
        }
        return null
    }
}