package com.yadha.dharmasya.domain.service

import com.yadha.dharmasya.domain.model.Citation

interface CitationValidator {
    suspend fun validateAndGroundCitations(
        rawResponseText: String,
        providedVerses: List<com.yadha.dharmasya.domain.model.Verse>
    ): Pair<String, List<Citation>>
}
