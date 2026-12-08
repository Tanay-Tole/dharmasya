package com.yadha.dharmasya.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.yadha.dharmasya.data.db.entities.BookmarkEntity
import com.yadha.dharmasya.data.db.relations.PassageWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE passageId = :passageId")
    suspend fun deleteBookmark(passageId: String): Int

    @Query("UPDATE bookmarks SET personalNote = :note WHERE passageId = :passageId")
    suspend fun updatePersonalNote(passageId: String, note: String?): Int

    @Transaction
    @Query("""
        SELECT * FROM scripture_passages 
        WHERE passageId IN (SELECT passageId FROM bookmarks)
        ORDER BY passageId ASC
    """)
    fun getBookmarkedPassages(): Flow<List<PassageWithDetails>>

    @Query("SELECT * FROM bookmarks WHERE passageId = :passageId LIMIT 1")
    suspend fun getBookmarkForPassage(passageId: String): BookmarkEntity?
}
