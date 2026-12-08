package com.yadha.dharmasya.data.provider

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.yadha.dharmasya.domain.model.ChatMessage
import com.yadha.dharmasya.domain.model.MessageRole
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.provider.AiProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class GeminiAiProvider(
    val modelName: String = "gemini-1.5-flash"
) : AiProvider {

    override val providerName: String = "Firebase AI Logic ($modelName)"
    override val isAvailableOffline: Boolean = false

    private val generativeModel by lazy {
        Firebase.ai.generativeModel(modelName = modelName)
    }

    override suspend fun generateResponse(
        userQuery: String,
        conversationHistory: List<ChatMessage>,
        contextualVerses: List<Verse>,
        targetLanguageCode: String
    ): Result<ChatMessage> = withContext(Dispatchers.IO) {
        try {
            val promptText = buildPrompt(userQuery, conversationHistory, contextualVerses, targetLanguageCode)
            val response = generativeModel.generateContent(
                content {
                    text(promptText)
                }
            )

            val replyText = response.text ?: "I am unable to formulate a response at this time."

            Result.success(
                ChatMessage(
                    id = System.currentTimeMillis().toString(),
                    role = MessageRole.ASSISTANT,
                    text = replyText,
                    timestamp = System.currentTimeMillis(),
                    isOfflineResponse = false
                )
            )
        } catch (e: Throwable) {
            val friendlyErrorMsg = when {
                e.message?.contains("QUOTA", ignoreCase = true) == true ->
                    "AI quota or rate limit exceeded. Please wait a moment and try again."
                e.message?.contains("SAFETY", ignoreCase = true) == true ->
                    "Response was restricted due to safety filters. Please rephrase your query."
                e.message?.contains("NETWORK", ignoreCase = true) == true || e.message?.contains("UNAVAILABLE", ignoreCase = true) == true || e.message?.contains("PERMISSION", ignoreCase = true) == true ->
                    "Network connection issue. AI features require an active internet connection."
                else -> "AI service error: ${e.localizedMessage ?: "Unknown error"}"
            }
            Result.failure(Exception(friendlyErrorMsg, e))
        }
    }

    override fun streamResponse(
        userQuery: String,
        conversationHistory: List<ChatMessage>,
        contextualVerses: List<Verse>,
        targetLanguageCode: String
    ): Flow<String> = flow {
        val promptText = buildPrompt(userQuery, conversationHistory, contextualVerses, targetLanguageCode)
        val responseStream = generativeModel.generateContentStream(
            content {
                text(promptText)
            }
        )
        responseStream.collect { chunk ->
            chunk.text?.let { emit(it) }
        }
    }.catch { e ->
        emit("AI service error: ${e.localizedMessage ?: "Unable to stream response."}")
    }.flowOn(Dispatchers.IO)

    private fun buildPrompt(
        query: String,
        history: List<ChatMessage>,
        verses: List<Verse>,
        languageCode: String
    ): String {
        val contextSection = if (verses.isNotEmpty()) {
            val verseDetails = verses.joinToString("\n\n") { v ->
                """
                • [Passage ID: ${v.id}] ${v.workId.uppercase()} Chapter ${v.chapterNumber}, Verse ${v.verseNumber}
                  Sanskrit: ${v.sanskritText}
                  English Translation: ${v.translationEnglish}
                  Hindi Translation: ${v.translationHindi}
                  Commentary: ${v.commentary ?: "None"}
                  Source: ${v.sourceAttribution}
                """.trimIndent()
            }
            "=== VERIFIED LOCAL SCRIPTURE CONTEXT ===\n$verseDetails\n========================================\n"
        } else {
            "=== LOCAL SCRIPTURE CONTEXT ===\nNo exact verse match was found in the offline scripture database.\n=================================\n"
        }

        // Keep context window modest (last 6 messages max)
        val historySection = if (history.isNotEmpty()) {
            val historyLines = history.takeLast(6).joinToString("\n") { m ->
                "${m.role.name}: ${m.text}"
            }
            "=== RECENT CONVERSATION HISTORY ===\n$historyLines\n====================================\n"
        } else ""

        val languageInstruction = when (languageCode) {
            "hi" -> "Respond in clear, respectful Hindi (हिन्दी)."
            "hinglish" -> "Respond in Hinglish (Hindi written in Roman script)."
            "kn" -> "Respond in Kannada."
            "te" -> "Respond in Telugu."
            "ta" -> "Respond in Tamil."
            "mr" -> "Respond in Marathi."
            "bn" -> "Respond in Bengali."
            "gu" -> "Respond in Gujarati."
            else -> "Respond in clear, respectful English."
        }

        return """
            SYSTEM INSTRUCTION:
            You are 'Dharmasya AI', a wise, humble, and compassionate spiritual guide for Indian scriptures including the Bhagavad Gita, Ramayana, and Mahabharata.
            
            Language Guidance: $languageInstruction
            
            $contextSection
            $historySection
            User Question: $query
            
            GUIDELINES FOR ANSWER GENERATION:
            1. Respond naturally and compassionately to practical questions about fear, discipline, responsibility, anger, and decision-making.
            2. Ground your explanations in the verified scripture context provided above whenever possible.
            3. Clearly distinguish direct scripture quotations from commentary and AI explanations.
            4. Cite chapter and verse numbers (e.g. 'Chapter 2, Verse 47') ONLY when supported by the verified context above.
            5. Do NOT invent or fabricate chapter numbers, verse numbers, or quotations that do not exist.
            6. If no exact verse context is provided above, state that your guidance is based on general scriptural wisdom rather than a verified text citation.
            7. Never claim divine authority or pretend to speak on behalf of a deity.
            8. Provide a concise answer by default.
        """.trimIndent()
    }
}
