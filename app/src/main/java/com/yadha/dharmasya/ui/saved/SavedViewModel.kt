package com.yadha.dharmasya.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.repository.ScriptureRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SavedUiState(
    val bookmarkedVerses: List<Verse> = emptyList(),
    val isLoading: Boolean = false
)

class SavedViewModel(
    private val scriptureRepository: ScriptureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState(isLoading = true))
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    init {
        loadBookmarkedVerses()
    }

    private fun loadBookmarkedVerses() {
        viewModelScope.launch {
            scriptureRepository.getBookmarkedVerses().collect { verses ->
                _uiState.value = SavedUiState(bookmarkedVerses = verses, isLoading = false)
            }
        }
    }

    fun removeBookmark(verse: Verse) {
        viewModelScope.launch {
            scriptureRepository.setVerseBookmark(verse.id, false)
        }
    }

    fun saveNote(verse: Verse, noteText: String?) {
        viewModelScope.launch {
            val trimmed = noteText?.trim()
            scriptureRepository.updateBookmarkNote(verse.id, if (trimmed.isNullOrBlank()) null else trimmed)
        }
    }
}
