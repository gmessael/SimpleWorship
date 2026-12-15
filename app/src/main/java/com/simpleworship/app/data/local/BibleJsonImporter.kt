package com.simpleworship.app.data.local

import org.json.JSONArray
import org.json.JSONObject

object BibleJsonImporter {

    fun parseJson(rawJson: String): List<BibleVerseEntity> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return emptyList()

        return if (trimmed.startsWith("[")) {
            parseArray(JSONArray(trimmed))
        } else if (trimmed.startsWith("{")) {
            val root = JSONObject(trimmed)
            when {
                root.has("verses") && root.get("verses") is JSONArray -> {
                    parseArray(root.getJSONArray("verses"))
                }
                root.has("books") && root.get("books") is JSONArray -> {
                    parseBooksArray(root.getJSONArray("books"))
                }
                else -> emptyList()
            }
        } else {
            emptyList()
        }
    }

    private fun parseArray(array: JSONArray): List<BibleVerseEntity> {
        if (array.length() == 0) return emptyList()
        val first = array.optJSONObject(0) ?: return emptyList()
        if (first.has("chapters")) {
            return parseBooksArray(array)
        }

        val result = ArrayList<BibleVerseEntity>(array.length())
        val bookOrderMap = LinkedHashMap<String, Int>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val bookName = obj.optStringFirst("book_name", "kitab", "book")
                .ifBlank { "Kitab" }
            val abbrev = obj.optStringFirst("abbrev", "bookAbbrev", "singkatan", "abbr")
                .ifBlank { bookName.take(3) }
            val bookNumber = obj.optIntFirst("bookNumber", "book_number", "book_id")
                ?: bookOrderMap.getOrPut(bookName) { bookOrderMap.size + 1 }
            val chapter = obj.optIntFirst("chapter", "pasal", "ch") ?: 1
            val verse = obj.optIntFirst("verse", "ayat", "v") ?: 1
            val text = obj.optStringFirst("text", "teks", "isi", "content").trim()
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
        val result = mutableListOf<BibleVerseEntity>()
        for (b in 0 until booksArray.length()) {
            val bookObj = booksArray.optJSONObject(b) ?: continue
            val bookName = bookObj.optStringFirst(" book_name","name", "book", "kitab")
                .ifBlank { "Kitab ${b + 1}" }
            val abbrev = bookObj.optStringFirst("abbrev", "abbr", "singkatan")
                .ifBlank { bookName.take(3) }
            val bookNumber = bookObj.optIntFirst("number", "bookNumber", "id") ?: (b + 1)
            val chapters = bookObj.optJSONArray("chapters") ?: continue

            for (c in 0 until chapters.length()) {
                val chapterAny = chapters.opt(c)
                when (chapterAny) {
                    is JSONObject -> {
                        val chapterNum = chapterAny.optIntFirst("chapter", "pasal", "number") ?: (c + 1)
                        val versesArr = chapterAny.optJSONArray("verses") ?: continue
                        for (v in 0 until versesArr.length()) {
                            when (val vAny = versesArr.opt(v)) {
                                is JSONObject -> {
                                    val verseNum = vAny.optIntFirst("verse", "ayat", "number") ?: (v + 1)
                                    val text = vAny.optStringFirst("text", "teks", "isi").trim()
                                    if (text.isNotEmpty()) {
                                        result.add(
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
                                    if (vAny.isNotBlank()) {
                                        result.add(
                                            BibleVerseEntity(
                                                bookNumber = bookNumber,
                                                bookName = bookName,
                                                bookAbbrev = abbrev,
                                                chapter = chapterNum,
                                                verse = v + 1,
                                                text = vAny.trim()
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is JSONArray -> {
                        val chapterNum = c + 1
                        for (v in 0 until chapterAny.length()) {
                            val text = chapterAny.optString(v).trim()
                            if (text.isNotEmpty()) {
                                result.add(
                                    BibleVerseEntity(
                                        bookNumber = bookNumber,
                                        bookName = bookName,
                                        bookAbbrev = abbrev,
                                        chapter = chapterNum,
                                        verse = v + 1,
                                        text = text
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        return result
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
                val value = optInt(key, -1)
                if (value >= 0) return value
            }
        }
        return null
    }
}
