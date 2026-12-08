package com.yadha.dharmasya.domain.provider

interface SpeechSynthesisProvider {
    val isSupported: Boolean
    val requiresInternet: Boolean

    fun speak(text: String, languageCode: String, onComplete: () -> Unit = {})
    fun stop()
    fun shutdown()
}
