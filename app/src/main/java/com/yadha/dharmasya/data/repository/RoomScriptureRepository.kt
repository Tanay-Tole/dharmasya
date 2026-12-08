package com.yadha.dharmasya.data.repository

import com.yadha.dharmasya.data.db.DharmasyaDatabase
import com.yadha.dharmasya.data.db.entities.BookmarkEntity
import com.yadha.dharmasya.data.db.relations.PassageWithDetails
import com.yadha.dharmasya.domain.model.Chapter
import com.yadha.dharmasya.domain.model.ScriptureWork
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.repository.ScriptureRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomScriptureRepository(
    database: DharmasyaDatabase,
) : ScriptureRepository {

    private val scriptureDao = database.scriptureDao()
    private val bookmarkDao = database.bookmarkDao()

    override fun getChapters(work: ScriptureWork): Flow<List<Chapter>> {
        return scriptureDao.getBooksForWork(work.id).map { books ->
            books.map { book ->
                Chapter(
                    workId = work.id,
                    chapterNumber = book.sequence,
                    titleEnglish = book.title,
                    titleSanskrit = book.title,
                    summary = book.parentHierarchy ?: "",
                    totalVerses = 0,
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getVersesForChapter(workId: String, chapterNumber: Int): Flow<List<Verse>> {
        return scriptureDao.getPassagesForWorkAndChapter(workId, chapterNumber).map { list ->
            list.map { it.toDomainVerse(workId) }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun getVerse(workId: String, chapterNumber: Int, verseNumber: Int): Verse? = withContext(Dispatchers.IO) {
        val details = scriptureDao.getPassagesByWorkChapterVerse(workId, chapterNumber, verseNumber).first()
        details.firstOrNull()?.toDomainVerse(workId)
    }

    override fun searchLocalScriptures(query: String): Flow<List<Verse>> {
        if (query.isBlank()) {
            return scriptureDao.getPassagesForWorkAndChapter("gita", 2).map { list ->
                list.map { it.toDomainVerse("gita") }
            }.flowOn(Dispatchers.IO)
        }
        return scriptureDao.searchPassages(query).map { list ->
            list.map { it.toDomainVerse(it.edition?.workId ?: "gita") }
        }.flowOn(Dispatchers.IO)
    }

    override fun getBookmarkedVerses(): Flow<List<Verse>> {
        return bookmarkDao.getBookmarkedPassages().map { list ->
            list.map { it.toDomainVerse(it.edition?.workId ?: "gita") }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun setVerseBookmark(verseId: String, isBookmarked: Boolean, note: String?) {
        withContext(Dispatchers.IO) {
            if (isBookmarked) {
                bookmarkDao.insertOrUpdateBookmark(
                    BookmarkEntity(
                        passageId = verseId,
                        timestamp = System.currentTimeMillis(),
                        personalNote = note
                    )
                )
            } else {
                bookmarkDao.deleteBookmark(verseId)
            }
        }
    }

    override suspend fun updateBookmarkNote(verseId: String, note: String?) = withContext(Dispatchers.IO) {
        bookmarkDao.updatePersonalNote(verseId, note)
        Unit
    }

    override suspend fun getDailyVerse(): Verse? = withContext(Dispatchers.IO) {
        val details = scriptureDao.getPassagesByWorkChapterVerse("gita", 2, 47).first()
        details.firstOrNull()?.toDomainVerse("gita")
    }

    private fun PassageWithDetails.toDomainVerse(defaultWorkId: String): Verse {
        val enTrans = translations.firstOrNull { it.languageCode == "en" }?.translatedText
            ?: translations.firstOrNull()?.translatedText ?: ""
        val hiTrans = translations.firstOrNull { it.languageCode == "hi" }?.translatedText ?: ""
        val comm = commentaries.firstOrNull { it.languageCode == "en" }?.explanation
            ?: commentaries.firstOrNull()?.explanation

        val edName = edition?.editionName ?: "Standard Text"
        val edAttrib = edition?.sourceAttribution ?: "Traditional Text"

        return Verse(
            id = passage.passageId,
            workId = edition?.workId ?: defaultWorkId,
            chapterNumber = passage.chapterNumber,
            verseNumber = passage.verseNumber,
            sanskritText = passage.originalText,
            transliteration = passage.transliteration ?: "",
            translationEnglish = enTrans,
            translationHindi = hiTrans,
            commentary = comm,
            sourceAttribution = "$edName • $edAttrib",
            isBookmarked = bookmark != null,
            personalNote = bookmark?.personalNote
        )
    }
}
