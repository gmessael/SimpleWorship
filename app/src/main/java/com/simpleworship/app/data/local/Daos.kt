package com.simpleworship.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT * FROM songs ORDER BY title COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<SongEntity>>

    @Query("SELECT COUNT(*) FROM songs")
    suspend fun count(): Int

    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getById(id: Long): SongEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(song: SongEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(songs: List<SongEntity>)

    @Update
    suspend fun update(song: SongEntity)

    @Delete
    suspend fun delete(song: SongEntity)
}

@Dao
interface SetlistDao {
    @Query("SELECT * FROM setlist_items ORDER BY orderIndex ASC, id ASC")
    fun observeAll(): Flow<List<SetlistItemEntity>>

    @Query("SELECT * FROM setlist_items ORDER BY orderIndex ASC, id ASC")
    suspend fun getAll(): List<SetlistItemEntity>

    @Query("SELECT COUNT(*) FROM setlist_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SetlistItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SetlistItemEntity>)

    @Update
    suspend fun update(item: SetlistItemEntity)

    @Update
    suspend fun updateAll(items: List<SetlistItemEntity>)

    @Delete
    suspend fun delete(item: SetlistItemEntity)
}

@Dao
interface MediaDao {
    @Query("SELECT * FROM media_items ORDER BY isBuiltIn DESC, createdAt DESC")
    fun observeAll(): Flow<List<MediaItemEntity>>

    @Query("SELECT COUNT(*) FROM media_items")
    suspend fun count(): Int

    @Query("SELECT * FROM media_items WHERE id = :id")
    suspend fun getById(id: Long): MediaItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MediaItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MediaItemEntity>)

    @Update
    suspend fun update(item: MediaItemEntity)

    @Delete
    suspend fun delete(item: MediaItemEntity)
}

@Dao
interface BibleDao {
    @Query("SELECT COUNT(*) FROM bible_verses")
    suspend fun count(): Int

    @Query("SELECT DISTINCT bookName FROM bible_verses ORDER BY bookNumber ASC")
    fun observeBooks(): Flow<List<String>>

    @Query("SELECT DISTINCT chapter FROM bible_verses WHERE bookName = :bookName ORDER BY chapter ASC")
    suspend fun getChaptersForBook(bookName: String): List<Int>

    @Query("SELECT * FROM bible_verses WHERE bookName = :bookName AND chapter = :chapter ORDER BY verse ASC")
    suspend fun getVerses(bookName: String, chapter: Int): List<BibleVerseEntity>

    @Query(
        """
        SELECT * FROM bible_verses
        WHERE LOWER(bookName) LIKE LOWER(:query) || '%'
           OR LOWER(bookAbbrev) = LOWER(:query)
        ORDER BY bookNumber ASC, chapter ASC, verse ASC
        LIMIT 1
        """
    )
    suspend fun findFirstBookMatch(query: String): BibleVerseEntity?

    @Query(
        """
        SELECT * FROM bible_verses
        WHERE text LIKE '%' || :query || '%'
           OR bookName LIKE '%' || :query || '%'
        ORDER BY bookNumber ASC, chapter ASC, verse ASC
        LIMIT 30
        """
    )
    suspend fun searchVerses(query: String): List<BibleVerseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(verses: List<BibleVerseEntity>)

    @Query("DELETE FROM bible_verses")
    suspend fun clearAll()
}
