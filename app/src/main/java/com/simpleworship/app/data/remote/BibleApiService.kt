package com.simpleworship.app.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class BibleBookInfo(
    val id: String,          // Kode singkat untuk API / UI
    val apiName: String,     // Nama kitab untuk request ke API
    val displayName: String, // Nama tampilan di aplikasi
    val totalChapters: Int,
    val testament: String    // "PL" atau "PB"
)

data class BibleVerseData(
    val verseNumber: Int,
    val text: String
)

object BibleApiService {

    private const val BASE_URL = "https://beeble.vercel.app/api/v1/passage"

    /**
     * Daftar lengkap 66 kitab Alkitab (39 PL + 27 PB) - Terjemahan Baru (TB)
     */
    val allBooks: List<BibleBookInfo> = listOf(
        // === PERJANJIAN LAMA (39 Kitab) ===
        BibleBookInfo("kej", "kej", "Kejadian", 50, "PL"),
        BibleBookInfo("kel", "kel", "Keluaran", 40, "PL"),
        BibleBookInfo("ima", "ima", "Imamat", 27, "PL"),
        BibleBookInfo("bil", "bil", "Bilangan", 36, "PL"),
        BibleBookInfo("ula", "ula", "Ulangan", 34, "PL"),
        BibleBookInfo("yos", "yos", "Yosua", 24, "PL"),
        BibleBookInfo("hak", "hak", "Hakim-hakim", 21, "PL"),
        BibleBookInfo("rut", "rut", "Rut", 4, "PL"),
        BibleBookInfo("1sam", "1sam", "1 Samuel", 31, "PL"),
        BibleBookInfo("2sam", "2sam", "2 Samuel", 24, "PL"),
        BibleBookInfo("1raj", "1raj", "1 Raja-raja", 22, "PL"),
        BibleBookInfo("2raj", "2raj", "2 Raja-raja", 25, "PL"),
        BibleBookInfo("1taw", "1taw", "1 Tawarikh", 29, "PL"),
        BibleBookInfo("2taw", "2taw", "2 Tawarikh", 36, "PL"),
        BibleBookInfo("ezr", "ezr", "Ezra", 10, "PL"),
        BibleBookInfo("neh", "neh", "Nehemia", 13, "PL"),
        BibleBookInfo("est", "est", "Ester", 10, "PL"),
        BibleBookInfo("ayb", "ayb", "Ayub", 42, "PL"),
        BibleBookInfo("mzm", "mzm", "Mazmur", 150, "PL"),
        BibleBookInfo("ams", "ams", "Amsal", 31, "PL"),
        BibleBookInfo("pkh", "pkh", "Pengkhotbah", 12, "PL"),
        BibleBookInfo("kid", "kid", "Kidung Agung", 8, "PL"),
        BibleBookInfo("yes", "yes", "Yesaya", 66, "PL"),
        BibleBookInfo("yer", "yer", "Yeremia", 52, "PL"),
        BibleBookInfo("rat", "rat", "Ratapan", 5, "PL"),
        BibleBookInfo("yeh", "yeh", "Yehezkiel", 48, "PL"),
        BibleBookInfo("dan", "dan", "Daniel", 12, "PL"),
        BibleBookInfo("hos", "hos", "Hosea", 14, "PL"),
        BibleBookInfo("yoe", "yoe", "Yoel", 3, "PL"),
        BibleBookInfo("amo", "amo", "Amos", 9, "PL"),
        BibleBookInfo("oba", "oba", "Obaja", 1, "PL"),
        BibleBookInfo("yun", "yun", "Yunus", 4, "PL"),
        BibleBookInfo("mik", "mik", "Mikha", 7, "PL"),
        BibleBookInfo("nah", "nah", "Nahum", 3, "PL"),
        BibleBookInfo("hab", "hab", "Habakuk", 3, "PL"),
        BibleBookInfo("zef", "zef", "Zefanya", 3, "PL"),
        BibleBookInfo("hag", "hag", "Hagai", 2, "PL"),
        BibleBookInfo("zak", "zak", "Zakharia", 14, "PL"),
        BibleBookInfo("mal", "mal", "Maleakhi", 4, "PL"),

        // === PERJANJIAN BARU (27 Kitab) ===
        BibleBookInfo("mat", "mat", "Matius", 28, "PB"),
        BibleBookInfo("mrk", "mrk", "Markus", 16, "PB"),
        BibleBookInfo("luk", "luk", "Lukas", 24, "PB"),
        BibleBookInfo("yoh", "yoh", "Yohanes", 21, "PB"),
        BibleBookInfo("kis", "kis", "Kisah Para Rasul", 28, "PB"),
        BibleBookInfo("rm", "rm", "Roma", 16, "PB"),
        BibleBookInfo("1kor", "1kor", "1 Korintus", 16, "PB"),
        BibleBookInfo("2kor", "2kor", "2 Korintus", 13, "PB"),
        BibleBookInfo("gal", "gal", "Galatia", 6, "PB"),
        BibleBookInfo("ef", "ef", "Efesus", 6, "PB"),
        BibleBookInfo("flp", "flp", "Filipi", 4, "PB"),
        BibleBookInfo("kol", "kol", "Kolose", 4, "PB"),
        BibleBookInfo("1tes", "1tes", "1 Tesalonika", 5, "PB"),
        BibleBookInfo("2tes", "2tes", "2 Tesalonika", 3, "PB"),
        BibleBookInfo("1tim", "1tim", "1 Timotius", 6, "PB"),
        BibleBookInfo("2tim", "2tim", "2 Timotius", 4, "PB"),
        BibleBookInfo("tit", "tit", "Titus", 3, "PB"),
        BibleBookInfo("flm", "flm", "Filemon", 1, "PB"),
        BibleBookInfo("ibr", "ibr", "Ibrani", 13, "PB"),
        BibleBookInfo("yak", "yak", "Yakobus", 5, "PB"),
        BibleBookInfo("1ptr", "1ptr", "1 Petrus", 5, "PB"),
        BibleBookInfo("2ptr", "2ptr", "2 Petrus", 3, "PB"),
        BibleBookInfo("1yoh", "1yoh", "1 Yohanes", 5, "PB"),
        BibleBookInfo("2yoh", "2yoh", "2 Yohanes", 1, "PB"),
        BibleBookInfo("3yoh", "3yoh", "3 Yohanes", 1, "PB"),
        BibleBookInfo("yud", "yud", "Yudas", 1, "PB"),
        BibleBookInfo("why", "why", "Wahyu", 22, "PB")
    )

    /**
     * Mengambil semua ayat dalam 1 pasal dari API.
     * Contoh: fetchChapter("yoh", 3) -> Yohanes 3 (Terjemahan Baru)
     */
    suspend fun fetchChapter(
        bookApiName: String,
        chapter: Int,
        version: String = "tb"
    ): Result<List<BibleVerseData>> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("$BASE_URL/$bookApiName/$chapter?ver=$version")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
            }

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                return@withContext Result.failure(
                    Exception("Gagal memuat pasal (HTTP $responseCode)")
                )
            }

            val responseText = BufferedReader(InputStreamReader(connection.inputStream)).use {
                it.readText()
            }

            val root = JSONObject(responseText)
            val data = root.optJSONObject("data")
                ?: return@withContext Result.failure(Exception("Format respons API tidak valid"))

            val versesArray = data.optJSONArray("verses")
                ?: return@withContext Result.failure(Exception("Data ayat tidak ditemukan"))

            val resultList = mutableListOf<BibleVerseData>()
            for (i in 0 until versesArray.length()) {
                val obj = versesArray.getJSONObject(i)
                val type = obj.optString("type", "content")
                // Lewati sub-judul perikop (title), ambil isi ayat saja
                if (type == "content") {
                    val verseNum = obj.optInt("verse", 0)
                    val content = obj.optString("content", "").trim()
                    if (verseNum > 0 && content.isNotBlank()) {
                        resultList.add(BibleVerseData(verseNumber = verseNum, text = content))
                    }
                }
            }

            Result.success(resultList)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}