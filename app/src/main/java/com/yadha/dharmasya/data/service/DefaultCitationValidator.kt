package com.yadha.dharmasya.data.service

import com.yadha.dharmasya.domain.model.Citation
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.service.CitationValidator

class DefaultCitationValidator : CitationValidator {

    override suspend fun validateAndGroundCitations(
        rawResponseText: String,
        providedVerses: List<Verse>
    ): Pair<String, List<Citation>> {
        val citationsList = mutableListOf<Citation>()
        val seenPassageIds = mutableSetOf<String>()

        for (verse in providedVerses) {
            val chapterVersePattern = "${verse.chapterNumber}.${verse.verseNumber}"
            val chapterVerseText = "Chapter ${verse.chapterNumber}, Verse ${verse.verseNumber}"
            val chVText = "Ch ${verse.chapterNumber} V ${verse.verseNumber}"

            if (rawResponseText.contains(chapterVersePattern, ignoreCase = true) ||
                rawResponseText.contains(chapterVerseText, ignoreCase = true) ||
                rawResponseText.contains(chVText, ignoreCase = true) ||
                rawResponseText.contains(verse.id, ignoreCase = true)
            ) {
                if (seenPassageIds.add(verse.id)) {
                    citationsList.add(
                        Citation(
                            workId = verse.workId,
                            workTitle = when (verse.workId.lowercase()) {
                                "gita" -> "Bhagavad Gita"
                                "ramayana" -> "Ramayana"
                                "mahabharata" -> "Mahabharata"
                                else -> verse.workId.replaceFirstChar { it.uppercase() }
                            },
                            chapterNumber = verse.chapterNumber,
                            verseNumber = verse.verseNumber,
                            quotedText = verse.sanskritText,
                            sourceAttribution = verse.sourceAttribution,
                            isVerified = true
                        )
                    )
                }
            }
        }

        return Pair(rawResponseText, citationsList)
    }
}
