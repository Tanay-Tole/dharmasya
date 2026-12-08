package com.yadha.dharmasya.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.yadha.dharmasya.data.db.entities.ScriptureBookEntity
import com.yadha.dharmasya.data.db.entities.ScriptureCommentaryEntity
import com.yadha.dharmasya.data.db.entities.ScriptureEditionEntity
import com.yadha.dharmasya.data.db.entities.ScripturePassageEntity
import com.yadha.dharmasya.data.db.entities.ScriptureTranslationEntity
import com.yadha.dharmasya.data.db.entities.ScriptureWorkEntity
import com.yadha.dharmasya.data.db.relations.PassageWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ScriptureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWork(work: ScriptureWorkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEdition(edition: ScriptureEditionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<ScriptureBookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPassages(passages: List<ScripturePassageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslations(translations: List<ScriptureTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommentaries(commentaries: List<ScriptureCommentaryEntity>)

    @Query("SELECT * FROM scripture_works")
    fun getAllWorks(): Flow<List<ScriptureWorkEntity>>

    @Query("SELECT * FROM scripture_editions WHERE workId = :workId")
    fun getEditionsForWork(workId: String): Flow<List<ScriptureEditionEntity>>

    @Query("SELECT * FROM scripture_books WHERE editionId = :editionId ORDER BY sequence ASC")
    fun getBooksForEdition(editionId: String): Flow<List<ScriptureBookEntity>>

    @Query("""
        SELECT * FROM scripture_books 
        WHERE editionId IN (SELECT editionId FROM scripture_editions WHERE workId = :workId)
        ORDER BY sequence ASC
    """)
    fun getBooksForWork(workId: String): Flow<List<ScriptureBookEntity>>

    @Transaction
    @Query("SELECT * FROM scripture_passages WHERE bookId = :bookId ORDER BY chapterNumber ASC, verseNumber ASC")
    fun getPassagesForBook(bookId: String): Flow<List<PassageWithDetails>>

    @Transaction
    @Query("""
        SELECT * FROM scripture_passages 
        WHERE editionId IN (SELECT editionId FROM scripture_editions WHERE workId = :workId)
        AND chapterNumber = :chapterNumber
        ORDER BY verseNumber ASC
    """)
    fun getPassagesForWorkAndChapter(workId: String, chapterNumber: Int): Flow<List<PassageWithDetails>>

    @Transaction
    @Query("""
        SELECT * FROM scripture_passages 
        WHERE editionId IN (SELECT editionId FROM scripture_editions WHERE workId = :workId)
        AND chapterNumber = :chapterNumber AND verseNumber = :verseNumber
    """)
    fun getPassagesByWorkChapterVerse(workId: String, chapterNumber: Int, verseNumber: Int): Flow<List<PassageWithDetails>>

    @Transaction
    @Query("""
        SELECT DISTINCT p.* FROM scripture_passages p
        LEFT JOIN scripture_translations t ON p.passageId = t.passageId
        WHERE p.originalText LIKE '%' || :query || '%'
        OR p.transliteration LIKE '%' || :query || '%'
        OR t.translatedText LIKE '%' || :query || '%'
        ORDER BY p.chapterNumber ASC, p.verseNumber ASC
    """)
    fun searchPassages(query: String): Flow<List<PassageWithDetails>>

    @Query("SELECT COUNT(*) FROM scripture_works")
    suspend fun getWorksCount(): Int
}
