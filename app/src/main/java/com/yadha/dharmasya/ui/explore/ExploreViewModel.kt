package com.yadha.dharmasya.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yadha.dharmasya.domain.model.Chapter
import com.yadha.dharmasya.domain.model.ScriptureWork
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.repository.ScriptureRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExploreUiState(
    val selectedWork: ScriptureWork = ScriptureWork.BHAGAVAD_GITA,
    val chapters: List<Chapter> = emptyList(),
    val selectedChapterNumber: Int? = 2,
    val verses: List<Verse> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)

class ExploreViewModel(
    private val scriptureRepository: ScriptureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var chaptersJob: Job? = null
    private var versesJob: Job? = null

    init {
        selectWork(ScriptureWork.BHAGAVAD_GITA)
    }

    fun selectWork(work: ScriptureWork) {
        chaptersJob?.cancel()
        chaptersJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(selectedWork = work, isLoading = true)
            scriptureRepository.getChapters(work).collect { chapterList ->
                val targetChapter = chapterList.firstOrNull()?.chapterNumber ?: 1
                _uiState.value = _uiState.value.copy(
                    chapters = chapterList,
                    selectedChapterNumber = targetChapter,
                    isLoading = false
                )
                loadVersesForSelectedChapter()
            }
        }
    }

    fun selectChapter(chapterNumber: Int) {
        _uiState.value = _uiState.value.copy(selectedChapterNumber = chapterNumber)
        loadVersesForSelectedChapter()
    }

    private fun loadVersesForSelectedChapter() {
        val workId = _uiState.value.selectedWork.id
        val chapterNum = _uiState.value.selectedChapterNumber ?: 1

        versesJob?.cancel()
        versesJob = viewModelScope.launch {
            scriptureRepository.getVersesForChapter(workId, chapterNum).collect { verseList ->
                _uiState.value = _uiState.value.copy(verses = verseList)
            }
        }
    }

    fun search(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        versesJob?.cancel()
        versesJob = viewModelScope.launch {
            if (query.isBlank()) {
                loadVersesForSelectedChapter()
            } else {
                scriptureRepository.searchLocalScriptures(query).collect { results ->
                    _uiState.value = _uiState.value.copy(verses = results)
                }
            }
        }
    }

    fun toggleBookmark(verse: Verse) {
        viewModelScope.launch {
            scriptureRepository.setVerseBookmark(verse.id, !verse.isBookmarked)
            if (_uiState.value.searchQuery.isBlank()) {
                loadVersesForSelectedChapter()
            } else {
                search(_uiState.value.searchQuery)
            }
        }
    }
}
