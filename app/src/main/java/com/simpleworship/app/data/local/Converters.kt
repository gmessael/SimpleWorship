package com.simpleworship.app.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simpleworship.app.data.model.SongVisualStyle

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

object SongStyleCodec {
    private val gson = Gson()

    fun encode(style: SongVisualStyle?): String =
        gson.toJson(style ?: SongVisualStyle())

    fun decode(json: String?): SongVisualStyle {
        if (json.isNullOrBlank()) return SongVisualStyle()
        return try {
            gson.fromJson(json, SongVisualStyle::class.java) ?: SongVisualStyle()
        } catch (_: Exception) {
            SongVisualStyle()
        }
    }
}

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = SlideCodec.encode(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = SlideCodec.decode(value)

    @TypeConverter
    fun fromSongVisualStyle(value: SongVisualStyle?): String = SongStyleCodec.encode(value)

    @TypeConverter
    fun toSongVisualStyle(value: String?): SongVisualStyle = SongStyleCodec.decode(value)
}