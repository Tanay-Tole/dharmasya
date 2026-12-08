package com.yadha.dharmasya.data.provider

import android.content.Context
import android.speech.tts.TextToSpeech
import com.yadha.dharmasya.domain.provider.SpeechSynthesisProvider
import java.util.Locale

class AndroidSpeechSynthesisProvider(
    context: Context
) : SpeechSynthesisProvider, TextToSpeech.OnInitListener {

    override var isSupported: Boolean = false
        private set
    override val requiresInternet: Boolean = false

    private var tts: TextToSpeech? = try {
        TextToSpeech(context.applicationContext, this)
    } catch (_: Throwable) {
        null
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isSupported = true
            try {
                tts?.language = Locale.ENGLISH
            } catch (_: Throwable) {}
        } else {
            isSupported = false
        }
    }

    override fun speak(text: String, languageCode: String, onComplete: () -> Unit) {
        if (!isSupported || tts == null) return
        
        try {
            val locale = when(languageCode) {
                "hi", "hinglish" -> Locale.forLanguageTag("hi-IN")
                else -> Locale.ENGLISH
            }
            
            tts?.language = locale
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "DharmasyaTTS")
        } catch (_: Throwable) {}
    }

    override fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {}
    }

    override fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {}
        tts = null
    }
}
