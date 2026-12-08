package com.yadha.dharmasya.data.service

import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.repository.ScriptureRepository
import com.yadha.dharmasya.domain.service.RetrievalService
import kotlinx.coroutines.flow.first

class DefaultRetrievalService(
    private val scriptureRepository: ScriptureRepository
) : RetrievalService {

    override suspend fun retrieveRelevantVerses(query: String, maxResults: Int): List<Verse> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val resultsList = mutableListOf<Verse>()

        // 1. Check for exact Chapter & Verse numbers (e.g., "2.47", "2:47", "Ch 2 V 47", "Chapter 2 Verse 47")
        val numberRegex = Regex("""(?i)(?:chapter|ch)?\s*(\d+)[.\s:,-]+(?:verse|v)?\s*(\d+)""")
        val match = numberRegex.find(trimmed)
        if (match != null) {
            val chapterNum = match.groupValues[1].toIntOrNull()
            val verseNum = match.groupValues[2].toIntOrNull()
            if (chapterNum != null && verseNum != null) {
                val exactVerse = scriptureRepository.getVerse("gita", chapterNum, verseNum)
                if (exactVerse != null) {
                    resultsList.add(exactVerse)
                }
            }
        }

        // 2. Perform local scripture text search in Room
        val searchMatches = scriptureRepository.searchLocalScriptures(trimmed).first()
        for (v in searchMatches) {
            if (resultsList.none { it.id == v.id }) {
                resultsList.add(v)
            }
        }

        // 3. Fallback keyword matching if no direct search results found
        if (resultsList.isEmpty()) {
            val lower = trimmed.lowercase()
            when {
                lower.contains("duty") || lower.contains("action") || lower.contains("work") || lower.contains("karma") -> {
                    listOfNotNull(
                        scriptureRepository.getVerse("gita", 2, 47),
                        scriptureRepository.getVerse("gita", 3, 19)
                    ).forEach { if (resultsList.none { v -> v.id == it.id }) resultsList.add(it) }
                }
                lower.contains("peace") || lower.contains("mind") || lower.contains("sorrow") || lower.contains("fear") || lower.contains("anxiety") -> {
                    listOfNotNull(
                        scriptureRepository.getVerse("gita", 2, 14),
                        scriptureRepository.getVerse("gita", 6, 5)
                    ).forEach { if (resultsList.none { v -> v.id == it.id }) resultsList.add(it) }
                }
            }
        }

        return resultsList.take(maxResults)
    }
}
