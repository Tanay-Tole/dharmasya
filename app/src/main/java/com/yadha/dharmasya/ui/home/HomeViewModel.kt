package com.yadha.dharmasya.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.repository.ScriptureRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val dailyVerse: Verse? = null,
    val isLoading: Boolean = false
)

class HomeViewModel(
    private val scriptureRepository: ScriptureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDailyVerse()
    }

    private fun loadDailyVerse() {
        viewModelScope.launch {
            val verse = scriptureRepository.getDailyVerse()
            _uiState.value = HomeUiState(dailyVerse = verse, isLoading = false)
        }
    }

    fun toggleBookmark(verse: Verse) {
        viewModelScope.launch {
            scriptureRepository.setVerseBookmark(verse.id, !verse.isBookmarked)
            loadDailyVerse()
        }
    }
}
