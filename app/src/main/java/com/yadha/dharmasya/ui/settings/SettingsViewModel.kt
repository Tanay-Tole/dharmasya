package com.yadha.dharmasya.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yadha.dharmasya.domain.model.AppLanguage
import com.yadha.dharmasya.domain.model.UserPreferences
import com.yadha.dharmasya.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val conversationRepository: ConversationRepository
) : ViewModel() {

    private val _preferences = MutableStateFlow(UserPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        _preferences.value = _preferences.value.copy(selectedLanguage = language)
    }

    fun setOfflineOnly(offlineOnly: Boolean) {
        _preferences.value = _preferences.value.copy(isOfflineModeOnly = offlineOnly)
    }

    fun setVoiceEnabled(voiceEnabled: Boolean) {
        _preferences.value = _preferences.value.copy(isVoiceEnabled = voiceEnabled)
    }

    fun clearLocalHistory() {
        viewModelScope.launch {
            conversationRepository.clearHistory()
        }
    }
}
