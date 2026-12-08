package com.yadha.dharmasya.data.repository

import com.yadha.dharmasya.domain.model.ChatMessage
import com.yadha.dharmasya.domain.model.MessageRole
import com.yadha.dharmasya.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryConversationRepository : ConversationRepository {
    private val initialMessages = listOf(
        ChatMessage(
            id = "welcome_1",
            role = MessageRole.ASSISTANT,
            text = "Pranam! Welcome to Dharmasya. How may I assist your spiritual journey or answer questions about the teachings of the Gita, Ramayana, or Mahabharata today?",
            timestamp = System.currentTimeMillis()
        )
    )

    private val messagesState = MutableStateFlow(initialMessages)

    override fun getMessages(): Flow<List<ChatMessage>> = messagesState.asStateFlow()

    override suspend fun saveMessage(message: ChatMessage) {
        messagesState.value = messagesState.value + message
    }

    override suspend fun clearHistory() {
        messagesState.value = initialMessages
    }
}
