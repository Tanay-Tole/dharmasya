package com.yadha.dharmasya.domain.model

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    HINDI("hi", "Hindi", "हिन्दी"),
    HINGLISH("hinglish", "Hinglish", "Hinglish"),
    KANNADA("kn", "Kannada", "ಕನ್ನಡ"),
    TELUGU("te", "Telugu", "తెలుగు"),
    TAMIL("ta", "Tamil", "தமிழ்"),
    MARATHI("mr", "Marathi", "मराठी"),
    BENGALI("bn", "Bengali", "বাংলা"),
    GUJARATI("gu", "Gujarati", "ગુજરાતી")
}

data class UserPreferences(
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val isOfflineModeOnly: Boolean = false,
    val isVoiceEnabled: Boolean = true,
    val saveChatHistoryLocally: Boolean = true
)
