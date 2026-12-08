package com.yadha.dharmasya

import com.yadha.dharmasya.data.repository.InMemoryConversationRepository
import com.yadha.dharmasya.data.repository.InMemoryScriptureRepository
import com.yadha.dharmasya.data.service.DefaultCitationValidator
import com.yadha.dharmasya.data.service.DefaultRetrievalService
import com.yadha.dharmasya.domain.model.ChatMessage
import com.yadha.dharmasya.domain.model.MessageRole
import com.yadha.dharmasya.domain.model.ScriptureWork
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DharmasyaPhase1UnitTest {

    @Test
    fun testScriptureRepository_returnsChaptersAndVerses() = runBlocking {
        val repo = InMemoryScriptureRepository()
        val chapters = repo.getChapters(ScriptureWork.BHAGAVAD_GITA).first()
        assertTrue("Chapters list should not be empty", chapters.isNotEmpty())

        val verse = repo.getVerse("gita", 2, 47)
        assertNotNull("BG 2.47 should exist in offline dataset", verse)
        assertEquals(47, verse?.verseNumber)
        assertTrue(verse?.sanskritText?.contains("कर्मण्येवाधिकारस्ते") == true)
    }

    @Test
    fun testRetrievalService_findsRelevantVerses() = runBlocking {
        val repo = InMemoryScriptureRepository()
        val retrievalService = DefaultRetrievalService(repo)

        val results = retrievalService.retrieveRelevantVerses("duty")
        assertTrue("Retrieval for 'duty' should return BG 2.47", results.any { it.chapterNumber == 2 && it.verseNumber == 47 })
    }

    @Test
    fun testCitationValidator_groundsVerses() = runBlocking {
        val repo = InMemoryScriptureRepository()
        val verse = repo.getVerse("gita", 2, 47)!!
        val validator = DefaultCitationValidator()

        val sampleAiOutput = "As taught in Bhagavad Gita Chapter 2, Verse 47: karma is your duty without attachment to outcomes."
        val (text, citations) = validator.validateAndGroundCitations(sampleAiOutput, listOf(verse))

        assertEquals(sampleAiOutput, text)
        assertEquals(1, citations.size)
        assertEquals("Bhagavad Gita", citations[0].workTitle)
        assertEquals(2, citations[0].chapterNumber)
        assertEquals(47, citations[0].verseNumber)
        assertTrue(citations[0].isVerified)
    }

    @Test
    fun testConversationRepository_savesAndClearsMessages() = runBlocking {
        val repo = InMemoryConversationRepository()
        val initialCount = repo.getMessages().first().size

        repo.saveMessage(
            ChatMessage(
                id = "test_1",
                role = MessageRole.USER,
                text = "Hello Dharmasya"
            )
        )

        val updatedCount = repo.getMessages().first().size
        assertEquals(initialCount + 1, updatedCount)

        repo.clearHistory()
        val resetCount = repo.getMessages().first().size
        assertEquals(initialCount, resetCount)
    }
}
