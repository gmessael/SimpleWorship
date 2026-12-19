package com.simpleworship.app.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class OnlineSongResult(
    val id: Long,
    val title: String,
    val artist: String,
    val lyrics: String
)

object OnlineSongRepository {

    private val timestampRegex = Regex("""\[?\d{1,2}:\d{2}(?:[.:]\d{1,3})?\]?\s*""")

    /**
     * Mencari lirik lagu via LRCLIB API (gratis, tanpa API key).
     * Memprioritaskan plainLyrics, lalu fallback ke syncedLyrics yang dibersihkan timestamp-nya.
     */
    suspend fun searchSongs(query: String): Result<List<OnlineSongResult>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmedQuery = query.trim()
                require(trimmedQuery.isNotEmpty()) { "Kata kunci pencarian kosong" }

                val encoded = URLEncoder.encode(trimmedQuery, "UTF-8")
                val url = URL("https://lrclib.net/api/search?q=$encoded")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12000
                    readTimeout = 12000
                    setRequestProperty("User-Agent", "SimpleWorship/1.0 (Android; +https://github.com/gmessael/SimpleWorship)")
                    setRequestProperty("Accept", "application/json")
                }

                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("Server mengembalikan kode $code")
                    }
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val array = JSONArray(body)
                    val results = mutableListOf<OnlineSongResult>()

                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        if (obj.optBoolean("instrumental", false)) continue

                        val plainLyrics = obj.optString("plainLyrics", "").trim()
                        val resolvedLyrics = if (plainLyrics.isNotBlank()) {
                            plainLyrics
                        } else {
                            stripSyncedTimestamps(obj.optString("syncedLyrics", ""))
                        }

                        if (resolvedLyrics.isBlank()) continue

                        results.add(
                            OnlineSongResult(
                                id = obj.optLong("id", i.toLong()),
                                title = obj.optString("trackName", "Tanpa Judul").trim(),
                                artist = obj.optString("artistName", "Unknown").trim(),
                                lyrics = resolvedLyrics
                            )
                        )
                    }
                    results
                } finally {
                    conn.disconnect()
                }
            }
        }

    private fun stripSyncedTimestamps(synced: String): String {
        if (synced.isBlank()) return ""
        return synced
            .replace("\r\n", "\n")
            .lines()
            .map { line -> timestampRegex.replace(line, "").trim() }
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    /**
     * Memecah lirik mentah menjadi list slide siap tampil di proyektor.
     * Jika tidak ada paragraf kosong, otomatis dipotong per 2 baris.
     */
    fun formatLyricsToSlides(rawLyrics: String, linesPerSlide: Int = 2): List<String> {
        val cleaned = rawLyrics.replace("\r\n", "\n").trim()
        if (cleaned.isBlank()) return emptyList()

        val blocks = cleaned.split(Regex("\n\\s*\n"))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val slides = mutableListOf<String>()
        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotBlank() }
            if (lines.size <= linesPerSlide) {
                slides.add(lines.joinToString("\n"))
            } else {
                lines.chunked(linesPerSlide).forEach { chunk ->
                    slides.add(chunk.joinToString("\n"))
                }
            }
        }
        return slides
    }
}