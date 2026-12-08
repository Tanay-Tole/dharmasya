package com.yadha.dharmasya.domain.model

enum class ScriptureWork(val id: String, val titleEnglish: String, val titleDevanagari: String) {
    BHAGAVAD_GITA("gita", "Bhagavad Gita", "श्रीमद्भगवद्गीता"),
    RAMAYANA("ramayana", "Ramayana", "रामायणम्"),
    MAHABHARATA("mahabharata", "Mahabharata", "महाभारतम्")
}

data class Chapter(
    val workId: String,
    val chapterNumber: Int,
    val titleEnglish: String,
    val titleSanskrit: String,
    val summary: String,
    val totalVerses: Int
)

data class Verse(
    val id: String,
    val workId: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val sanskritText: String,
    val transliteration: String,
    val translationEnglish: String,
    val translationHindi: String,
    val commentary: String? = null,
    val sourceAttribution: String = "Traditional Sanskrit Text",
    val isBookmarked: Boolean = false,
    val personalNote: String? = null
)

data class Citation(
    val workId: String,
    val workTitle: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val quotedText: String,
    val sourceAttribution: String,
    val isVerified: Boolean
)
