package com.yadha.dharmasya.domain.model

enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM
}

data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val citations: List<Citation> = emptyList(),
    val isDirectQuoteSeparated: Boolean = true,
    val isOfflineResponse: Boolean = false,
    val isError: Boolean = false
)
