package com.yadha.dharmasya.domain.provider

import kotlinx.coroutines.flow.StateFlow

interface SpeechRecognitionProvider {
    val isSupported: Boolean
    val requiresInternet: Boolean
    val isListening: StateFlow<Boolean>

    fun startListening(languageCode: String, onResult: (String) -> Unit, onError: (String) -> Unit)
    fun stopListening()
}
