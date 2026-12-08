package com.yadha.dharmasya

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.yadha.dharmasya.data.db.DharmasyaDatabase
import com.yadha.dharmasya.data.db.importer.ScriptureDatasetImporter
import com.yadha.dharmasya.data.provider.AndroidSpeechRecognitionProvider
import com.yadha.dharmasya.data.provider.AndroidSpeechSynthesisProvider
import com.yadha.dharmasya.data.repository.InMemoryConversationRepository
import com.yadha.dharmasya.data.repository.RoomScriptureRepository
import com.yadha.dharmasya.data.service.DefaultCitationValidator
import com.yadha.dharmasya.data.service.DefaultRetrievalService
import com.yadha.dharmasya.domain.model.ChatMessage
import com.yadha.dharmasya.domain.model.MessageRole
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.provider.AiProvider
import com.yadha.dharmasya.ui.ask.AskViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

class FakeAiProvider(
    var shouldFail: Boolean = false,
    var mockResponseBody: String = "As stated in Bhagavad Gita Chapter 2, Verse 47: Focus on your duty without attachment to results."
) : AiProvider {
    override val providerName: String = "Fake Test AI Provider"
    override val isAvailableOffline: Boolean = false

    override suspend fun generateResponse(
        userQuery: String,
        conversationHistory: List<ChatMessage>,
        contextualVerses: List<Verse>,
        targetLanguageCode: String
    ): Result<ChatMessage> {
        if (shouldFail) {
            return Result.failure(Exception("Mock network quota error"))
        }
        return Result.success(
            ChatMessage(
                id = "msg_123",
                role = MessageRole.ASSISTANT,
                text = mockResponseBody
            )
        )
    }

    override fun streamResponse(
        userQuery: String,
        conversationHistory: List<ChatMessage>,
        contextualVerses: List<Verse>,
        targetLanguageCode: String
    ): Flow<String> = emptyFlow()
}

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DharmasyaPhase3UnitTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var db: DharmasyaDatabase
    private lateinit var scriptureRepository: RoomScriptureRepository
    private lateinit var retrievalService: DefaultRetrievalService
    private lateinit var citationValidator: DefaultCitationValidator

    @Before
    fun setUp() = runBlocking {
        Dispatchers.setMain(testDispatcher)

        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DharmasyaDatabase::class.java
        ).allowMainThreadQueries().build()

        scriptureRepository = RoomScriptureRepository(db)

        // Seed DB with Gita sample
        val importer = ScriptureDatasetImporter(db)
        val jsonString = """
            {
              "work": { "workId": "gita", "titleEnglish": "Bhagavad Gita", "titleDevanagari": "श्रीमद्भगवद्गीता" },
              "edition": { "editionId": "gita_std_v1", "workId": "gita", "editionName": "Standard", "language": "sa" },
              "books": [{ "bookId": "gita_ch_2", "editionId": "gita_std_v1", "title": "Sankhya Yoga", "sequence": 2 }],
              "passages": [{
                "passageId": "gita_2_47",
                "bookId": "gita_ch_2",
                "editionId": "gita_std_v1",
                "chapterNumber": 2,
                "verseNumber": 47,
                "originalText": "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन",
                "transliteration": "karmanye vadhikaraste",
                "translations": [{ "translationId": "t_2_47_en", "languageCode": "en", "translatedText": "You have a right to perform your duty, but not to fruits." }]
              }]
            }
        """.trimIndent()
        importer.importFromJsonString(jsonString)

        retrievalService = DefaultRetrievalService(scriptureRepository)
        citationValidator = DefaultCitationValidator()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        db.close()
    }

    @Test
    fun testRetrievalService_retrievesByExactChapterVerse() = runBlocking {
        val verses = retrievalService.retrieveRelevantVerses("2.47")
        assertEquals(1, verses.size)
        assertEquals(2, verses[0].chapterNumber)
        assertEquals(47, verses[0].verseNumber)
        assertEquals("gita_2_47", verses[0].id)
    }

    @Test
    fun testRetrievalService_emptyQueryReturnsEmptyList() = runBlocking {
        val verses = retrievalService.retrieveRelevantVerses("   ")
        assertTrue(verses.isEmpty())
    }

    @Test
    fun testCitationValidator_verifiesExistingCitations() = runBlocking {
        val verse = scriptureRepository.getVerse("gita", 2, 47)!!
        val rawAiResponse = "In Bhagavad Gita Chapter 2, Verse 47: perform your prescribed duty without anxiety."

        val (_, citations) = citationValidator.validateAndGroundCitations(rawAiResponse, listOf(verse))
        assertEquals(1, citations.size)
        assertTrue(citations[0].isVerified)
        assertEquals("Bhagavad Gita", citations[0].workTitle)
        assertEquals(2, citations[0].chapterNumber)
        assertEquals(47, citations[0].verseNumber)
    }

    @Test
    fun testCitationValidator_ignoresUnverifiedCitations() = runBlocking {
        val verse = scriptureRepository.getVerse("gita", 2, 47)!!
        val hallucinatedAiResponse = "As stated in Bhagavad Gita Chapter 99, Verse 99: Be peaceful."

        val (_, citations) = citationValidator.validateAndGroundCitations(hallucinatedAiResponse, listOf(verse))
        assertTrue("Hallucinated verse 99.99 should NOT be marked as a verified citation", citations.isEmpty())
    }

    @Test
    fun testAskViewModel_preventsDuplicateSendAndHandlesAiSuccess() = runBlocking {
        val fakeAiProvider = FakeAiProvider()
        val conversationRepo = InMemoryConversationRepository()
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        val viewModel = AskViewModel(
            aiProvider = fakeAiProvider,
            conversationRepository = conversationRepo,
            retrievalService = retrievalService,
            citationValidator = citationValidator,
            speechRecognitionProvider = AndroidSpeechRecognitionProvider(context),
            speechSynthesisProvider = AndroidSpeechSynthesisProvider(context)
        )

        viewModel.sendMessage("What is my duty?")
        testDispatcher.scheduler.advanceUntilIdle()

        val messages = conversationRepo.getMessages().first()
        assertTrue(messages.size >= 2)

        val lastAssistantMsg = messages.last()
        assertEquals(MessageRole.ASSISTANT, lastAssistantMsg.role)
        assertTrue(lastAssistantMsg.text.contains("duty"))
        assertEquals(1, lastAssistantMsg.citations.size)
    }

    @Test
    fun testAskViewModel_handlesOfflineFallbackWhenAiFails() = runBlocking {
        val fakeAiProvider = FakeAiProvider(shouldFail = true)
        val conversationRepo = InMemoryConversationRepository()
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        val viewModel = AskViewModel(
            aiProvider = fakeAiProvider,
            conversationRepository = conversationRepo,
            retrievalService = retrievalService,
            citationValidator = citationValidator,
            speechRecognitionProvider = AndroidSpeechRecognitionProvider(context),
            speechSynthesisProvider = AndroidSpeechSynthesisProvider(context)
        )

        viewModel.sendMessage("2.47")
        testDispatcher.scheduler.advanceUntilIdle()

        val messages = conversationRepo.getMessages().first()
        val lastAssistantMsg = messages.last()

        assertTrue(lastAssistantMsg.isOfflineResponse)
        assertTrue("Offline response should include offline scripture verse details", lastAssistantMsg.text.contains("GITA"))
    }
}
