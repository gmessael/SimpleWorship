package com.simpleworship.app.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object SlideCodec {
    private val gson = Gson()
    private val listType = object : TypeToken<List<String>>() {}.type

    fun encode(slides: List<String>): String = gson.toJson(slides)

    fun decode(json: String): List<String> {
        return try {
            gson.fromJson<List<String>>(json, listType).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Auto-splits raw lyrics text into slides by blank lines.
     */
    fun autoSplitLyrics(rawText: String): List<String> {
        val normalized = rawText
            .replace("\r\n", "\n")
            .trim()
        if (normalized.isEmpty()) return emptyList()
        return normalized
            .split(Regex("\\n\\s*\\n+"))
            .map { block ->
                block.lines()
                    .map { it.trimEnd() }
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
            }
            .filter { it.isNotBlank() }
    }
}

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = SlideCodec.encode(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = SlideCodec.decode(value)
}
