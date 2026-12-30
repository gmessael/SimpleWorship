package com.simpleworship.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.simpleworship.app.data.model.SongVisualStyle

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val artist: String,
    val slidesJson: String,
    val styleJson: String = "{}", // <-- tambahan baru
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "setlist_items")
data class SetlistItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val orderIndex: Int,
    val type: String, // "SONG" or "BIBLE"
    val refId: Long = 0L,
    val title: String,
    val subtitle: String,
    val slidesJson: String,
    val styleJson: String = "{}" // <-- tambahan baru (opsional tapi sangat disarankan)
)
@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val uri: String,
    val type: String, // "IMAGE", "VIDEO", "ALERT", "BUILT_IN_GRADIENT"
    val durationLabel: String = "",
    val isBuiltIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bible_verses")
data class BibleVerseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val bookNumber: Int,
    val bookName: String,
    val bookAbbrev: String,
    val chapter: Int,
    val verse: Int,
    val text: String
)
