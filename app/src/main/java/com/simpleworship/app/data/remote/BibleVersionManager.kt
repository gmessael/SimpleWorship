package com.simpleworship.app.data.remote

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class BibleVersionInfo(
    val code: String,       // "tb", "tsi", "kjv", "nkjv"
    val shortName: String,  // "TB", "TSI", "KJV", "NKJV"
    val fullName: String,
    val language: String,
    val isDownloaded: Boolean = false
)

object BibleVersionManager {

    val availableVersions: List<BibleVersionInfo> = listOf(
        BibleVersionInfo("tb", "TB", "Terjemahan Baru", "Indonesia"),
        BibleVersionInfo("tsi", "TSI", "Terjemahan Sederhana Indonesia", "Indonesia"),
        BibleVersionInfo("kjv", "KJV", "King James Version", "English"),
        BibleVersionInfo("nkjv", "NKJV", "New King James Version", "English")
    )

    private fun getBibleDir(context: Context): File {
        val dir = File(context.filesDir, "bibles")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getLocalJsonFile(context: Context, versionCode: String): File {
        return File(getBibleDir(context), "${versionCode.lowercase()}.json")
    }

    fun getDownloadedVersionCodes(context: Context): Set<String> {
        val dir = getBibleDir(context)
        return dir.listFiles()
            ?.filter { it.isFile && it.extension == "json" }
            ?.map { it.nameWithoutExtension.lowercase() }
            ?.toSet()
            ?: emptySet()
    }

    /**
     * Download 1 versi Alkitab lengkap (66 kitab) lalu simpan ke JSON lokal
     * dengan format yang 100% cocok dengan BibleJsonImporter.parseJson().
     */
    suspend fun downloadAndSaveVersion(
        context: Context,
        versionCode: String,
        books: List<BibleBookInfo> = BibleApiService.allBooks,
        onProgress: (Float, String) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val totalChapters = books.sumOf { it.totalChapters }
            var processedChapters = 0

            val rootJson = JSONObject()
            rootJson.put("version", versionCode.uppercase())
            val booksArray = JSONArray()

            books.forEachIndexed { index, book ->
                val bookObj = JSONObject()
                bookObj.put("number", index + 1) // 1..66, cocok dengan BibleJsonImporter
                bookObj.put("name", book.displayName)
                bookObj.put("abbrev", book.id.replaceFirstChar { it.uppercase() })

                val chaptersArray = JSONArray()
                for (chapter in 1..book.totalChapters) {
                    processedChapters++
                    val progress = processedChapters.toFloat() / totalChapters.toFloat()
                    onProgress(progress, "Mengunduh ${book.displayName} $chapter...")

                    val result = BibleApiService.fetchChapter(
                        bookApiName = book.apiName,
                        chapter = chapter,
                        version = versionCode
                    )

                    val versesArray = JSONArray()
                    result.getOrNull()?.forEach { verse ->
                        val vObj = JSONObject()
                        vObj.put("verse", verse.verseNumber)
                        vObj.put("text", verse.text)
                        versesArray.put(vObj)
                    }

                    val chObj = JSONObject()
                    chObj.put("chapter", chapter)
                    chObj.put("verses", versesArray)
                    chaptersArray.put(chObj)
                }

                bookObj.put("chapters", chaptersArray)
                booksArray.put(bookObj)
            }

            rootJson.put("books", booksArray)

            val outFile = getLocalJsonFile(context, versionCode)
            outFile.writeText(rootJson.toString())

            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteLocalVersion(context: Context, versionCode: String): Boolean {
        val file = getLocalJsonFile(context, versionCode)
        return if (file.exists()) file.delete() else false
    }
}