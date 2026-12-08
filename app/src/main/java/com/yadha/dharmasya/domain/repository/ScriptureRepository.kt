package com.yadha.dharmasya.domain.repository

import com.yadha.dharmasya.domain.model.Chapter
import com.yadha.dharmasya.domain.model.ScriptureWork
import com.yadha.dharmasya.domain.model.Verse
import kotlinx.coroutines.flow.Flow

interface ScriptureRepository {
    fun getChapters(work: ScriptureWork): Flow<List<Chapter>>
    fun getVersesForChapter(workId: String, chapterNumber: Int): Flow<List<Verse>>
    suspend fun getVerse(workId: String, chapterNumber: Int, verseNumber: Int): Verse?
    fun searchLocalScriptures(query: String): Flow<List<Verse>>
    fun getBookmarkedVerses(): Flow<List<Verse>>
    suspend fun setVerseBookmark(verseId: String, isBookmarked: Boolean, note: String? = null)
    suspend fun updateBookmarkNote(verseId: String, note: String?)
    suspend fun getDailyVerse(): Verse?
}
