package com.yadha.dharmasya.domain.provider

import com.yadha.dharmasya.domain.model.ChatMessage
import com.yadha.dharmasya.domain.model.Verse
import kotlinx.coroutines.flow.Flow

interface AiProvider {
    val providerName: String
    val isAvailableOffline: Boolean

    suspend fun generateResponse(
        userQuery: String,
        conversationHistory: List<ChatMessage>,
        contextualVerses: List<Verse>,
        targetLanguageCode: String
    ): Result<ChatMessage>

    fun streamResponse(
        userQuery: String,
        conversationHistory: List<ChatMessage>,
        contextualVerses: List<Verse>,
        targetLanguageCode: String
    ): Flow<String>
}
