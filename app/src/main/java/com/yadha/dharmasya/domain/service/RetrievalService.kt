package com.yadha.dharmasya.domain.service

import com.yadha.dharmasya.domain.model.Verse

interface RetrievalService {
    suspend fun retrieveRelevantVerses(query: String, maxResults: Int = 5): List<Verse>
}
