package com.yadha.dharmasya

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.yadha.dharmasya.data.db.DharmasyaDatabase
import com.yadha.dharmasya.data.db.entities.BookmarkEntity
import com.yadha.dharmasya.data.db.entities.ScriptureBookEntity
import com.yadha.dharmasya.data.db.entities.ScriptureCommentaryEntity
import com.yadha.dharmasya.data.db.entities.ScriptureEditionEntity
import com.yadha.dharmasya.data.db.entities.ScripturePassageEntity
import com.yadha.dharmasya.data.db.entities.ScriptureTranslationEntity
import com.yadha.dharmasya.data.db.entities.ScriptureWorkEntity
import com.yadha.dharmasya.data.db.importer.ScriptureDatasetImporter
import com.yadha.dharmasya.data.repository.RoomScriptureRepository
import com.yadha.dharmasya.domain.model.ScriptureWork
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DharmasyaPhase2UnitTest {

    private lateinit var db: DharmasyaDatabase
    private lateinit var repository: RoomScriptureRepository

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DharmasyaDatabase::class.java
        ).allowMainThreadQueries().build()

        repository = RoomScriptureRepository(db)
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testEmptyDatabase_returnsEmptyList() = runBlocking {
        val dao = db.scriptureDao()
        assertEquals(0, dao.getWorksCount())
        val chapters = repository.getChapters(ScriptureWork.BHAGAVAD_GITA).first()
        assertTrue("Chapters list should be empty on fresh DB", chapters.isEmpty())
    }

    @Test
    fun testPassageInsertionAndRetrieval() = runBlocking {
        val dao = db.scriptureDao()

        dao.insertWork(
            ScriptureWorkEntity(
                workId = "gita",
                titleEnglish = "Bhagavad Gita",
                titleDevanagari = "श्रीमद्भगवद्गीता",
                tradition = "Vedanta",
                description = "Sacred text"
            )
        )

        dao.insertEdition(
            ScriptureEditionEntity(
                editionId = "gita_ed_1",
                workId = "gita",
                editionName = "Critical Edition",
                language = "sa",
                sourceAttribution = "BORI",
                licenseMetadata = "Public Domain"
            )
        )

        dao.insertBooks(
            listOf(
                ScriptureBookEntity(
                    bookId = "book_gita_2",
                    editionId = "gita_ed_1",
                    title = "Sankhya Yoga",
                    sequence = 2,
                    parentHierarchy = "Chapter 2"
                )
            )
        )

        dao.insertPassages(
            listOf(
                ScripturePassageEntity(
                    passageId = "gita_2_47",
                    bookId = "book_gita_2",
                    editionId = "gita_ed_1",
                    chapterNumber = 2,
                    verseNumber = 47,
                    originalText = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन",
                    transliteration = "karmanye vadhikaraste"
                )
            )
        )

        dao.insertTranslations(
            listOf(
                ScriptureTranslationEntity(
                    translationId = "trans_gita_2_47_en",
                    passageId = "gita_2_47",
                    languageCode = "en",
                    translatedText = "You have a right to work, but never to its fruits.",
                    translator = "Standard",
                    sourceMetadata = "Public Domain"
                )
            )
        )

        val verse = repository.getVerse("gita", 2, 47)
        assertNotNull("Inserted verse should be retrieved", verse)
        assertEquals("gita_2_47", verse?.id)
        assertEquals(2, verse?.chapterNumber)
        assertEquals(47, verse?.verseNumber)
        assertEquals("You have a right to work, but never to its fruits.", verse?.translationEnglish)
    }

    @Test
    fun testMissingPassage_returnsNull() = runBlocking {
        val verse = repository.getVerse("gita", 99, 99)
        assertNull("Non-existent verse should return null", verse)
    }

    @Test
    fun testTextSearch_matchesQueryCaseInsensitive() = runBlocking {
        testPassageInsertionAndRetrieval()

        val searchResults = repository.searchLocalScriptures("RIGHT").first()
        assertTrue("Case-insensitive search should match 'right'", searchResults.isNotEmpty())
        assertEquals("gita_2_47", searchResults[0].id)
    }

    @Test
    fun testBookmarkAndNoteOperations() = runBlocking {
        testPassageInsertionAndRetrieval()

        // Bookmark
        repository.setVerseBookmark("gita_2_47", true, "Note: Core Gita instruction")
        var bookmarked = repository.getBookmarkedVerses().first()
        assertEquals(1, bookmarked.size)
        assertEquals("Note: Core Gita instruction", bookmarked[0].personalNote)

        // Edit Note
        repository.updateBookmarkNote("gita_2_47", "Updated note on duty")
        bookmarked = repository.getBookmarkedVerses().first()
        assertEquals("Updated note on duty", bookmarked[0].personalNote)

        // Remove Bookmark
        repository.setVerseBookmark("gita_2_47", false)
        bookmarked = repository.getBookmarkedVerses().first()
        assertTrue("Bookmark list should be empty after removal", bookmarked.isEmpty())
    }

    @Test
    fun testDatasetImporter_parsesJsonAndSeedsDatabase() = runBlocking {
        val importer = ScriptureDatasetImporter(db)
        val jsonString = """
            {
              "work": { "workId": "gita", "titleEnglish": "Bhagavad Gita", "titleDevanagari": "श्रीमद्भगवद्गीता" },
              "edition": { "editionId": "ed_1", "workId": "gita", "editionName": "Standard" },
              "books": [{ "bookId": "ch_2", "editionId": "ed_1", "title": "Ch 2", "sequence": 2 }],
              "passages": [{
                "passageId": "gita_2_14",
                "bookId": "ch_2",
                "editionId": "ed_1",
                "chapterNumber": 2,
                "verseNumber": 14,
                "originalText": "मात्रास्पर्शास्तु कौन्तेय",
                "translations": [{ "translationId": "t1", "languageCode": "en", "translatedText": "Sensory contact brings heat and cold." }]
              }]
            }
        """.trimIndent()

        importer.importFromJsonString(jsonString)

        val verse = repository.getVerse("gita", 2, 14)
        assertNotNull("Imported passage should exist in DB", verse)
        assertEquals("Sensory contact brings heat and cold.", verse?.translationEnglish)
    }
}
