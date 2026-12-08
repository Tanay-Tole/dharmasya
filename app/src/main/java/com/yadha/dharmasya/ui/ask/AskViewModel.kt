package com.yadha.dharmasya.ui.ask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yadha.dharmasya.domain.model.ChatMessage
import com.yadha.dharmasya.domain.model.MessageRole
import com.yadha.dharmasya.domain.provider.AiProvider
import com.yadha.dharmasya.domain.provider.SpeechRecognitionProvider
import com.yadha.dharmasya.domain.provider.SpeechSynthesisProvider
import com.yadha.dharmasya.domain.repository.ConversationRepository
import com.yadha.dharmasya.domain.service.CitationValidator
import com.yadha.dharmasya.domain.service.RetrievalService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AskUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val isOffline: Boolean = false,
    val isListening: Boolean = false,
    val selectedLanguageCode: String = "en",
    val errorNotice: String? = null
)

class AskViewModel(
    private val aiProvider: AiProvider,
    private val conversationRepository: ConversationRepository,
    private val retrievalService: RetrievalService,
    private val citationValidator: CitationValidator,
    private val speechRecognitionProvider: SpeechRecognitionProvider,
    private val speechSynthesisProvider: SpeechSynthesisProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(AskUiState())
    val uiState: StateFlow<AskUiState> = _uiState.asStateFlow()

    private var activeGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            conversationRepository.getMessages().collect { history ->
                _uiState.value = _uiState.value.copy(messages = history)
            }
        }
        viewModelScope.launch {
            speechRecognitionProvider.isListening.collect { listening ->
                _uiState.value = _uiState.value.copy(isListening = listening)
            }
        }
    }

    fun sendMessage(userText: String) {
        if (userText.isBlank() || _uiState.value.isGenerating) return

        val userMessage = ChatMessage(
            id = System.currentTimeMillis().toString(),
            role = MessageRole.USER,
            text = userText
        )

        activeGenerationJob?.cancel()

        activeGenerationJob = viewModelScope.launch {
            conversationRepository.saveMessage(userMessage)
            _uiState.value = _uiState.value.copy(isGenerating = true, errorNotice = null)

            // Step 1: Local scripture retrieval
            val relevantVerses = retrievalService.retrieveRelevantVerses(userText)

            // Step 2: Query AI Provider (Gemini via Firebase AI Logic)
            val result = aiProvider.generateResponse(
                userQuery = userText,
                conversationHistory = _uiState.value.messages.takeLast(6),
                contextualVerses = relevantVerses,
                targetLanguageCode = _uiState.value.selectedLanguageCode
            )

            result.onSuccess { rawAssistantMsg ->
                // Step 3: Citation grounding & validation
                val (groundedText, citations) = citationValidator.validateAndGroundCitations(
                    rawAssistantMsg.text,
                    relevantVerses
                )

                val finalMessage = rawAssistantMsg.copy(
                    text = groundedText,
                    citations = citations
                )

                conversationRepository.saveMessage(finalMessage)
                _uiState.value = _uiState.value.copy(isGenerating = false)
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    isOffline = true,
                    errorNotice = exception.localizedMessage ?: "Online AI query failed. Please verify connection."
                )

                // Save fallback offline guidance message
                val offlineFallbackText = if (relevantVerses.isNotEmpty()) {
                    "Online AI is currently unavailable. However, here are relevant offline scriptures matching your query:\n\n" +
                            relevantVerses.joinToString("\n\n") { v ->
                                "• ${v.workId.uppercase()} Ch:${v.chapterNumber} V:${v.verseNumber}\n\"${v.translationEnglish}\"\n(${v.translationHindi})"
                            }
                } else {
                    "Online AI is unavailable and no local scripture matches were found. Please verify your internet connection or browse local scriptures in Explore."
                }

                conversationRepository.saveMessage(
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        role = MessageRole.ASSISTANT,
                        text = offlineFallbackText,
                        isOfflineResponse = true
                    )
                )
            }
        }
    }

    fun stopGeneration() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        _uiState.value = _uiState.value.copy(isGenerating = false)
    }

    fun startVoiceInput() {
        speechRecognitionProvider.startListening(
            languageCode = _uiState.value.selectedLanguageCode,
            onResult = { recognizedText ->
                sendMessage(recognizedText)
            },
            onError = { error ->
                _uiState.value = _uiState.value.copy(errorNotice = error)
            }
        )
    }

    fun speakMessage(text: String) {
        speechSynthesisProvider.speak(text, _uiState.value.selectedLanguageCode)
    }

    fun clearHistory() {
        viewModelScope.launch {
            conversationRepository.clearHistory()
        }
    }

    fun setLanguage(langCode: String) {
        _uiState.value = _uiState.value.copy(selectedLanguageCode = langCode)
    }

    override fun onCleared() {
        activeGenerationJob?.cancel()
        speechSynthesisProvider.shutdown()
        speechRecognitionProvider.stopListening()
    }
}
