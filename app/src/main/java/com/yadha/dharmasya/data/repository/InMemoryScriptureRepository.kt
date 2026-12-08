package com.yadha.dharmasya.data.repository

import com.yadha.dharmasya.domain.model.Chapter
import com.yadha.dharmasya.domain.model.ScriptureWork
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.domain.repository.ScriptureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class InMemoryScriptureRepository : ScriptureRepository {

    private val sampleChapters = listOf(
        Chapter(
            workId = "gita",
            chapterNumber = 1,
            titleEnglish = "Observing the Armies",
            titleSanskrit = "सैन्यनिरीक्षणयोगः",
            summary = "Arjuna sees his relatives and teachers prepared to fight and is overcome with sorrow and doubt.",
            totalVerses = 47
        ),
        Chapter(
            workId = "gita",
            chapterNumber = 2,
            titleEnglish = "Contents of the Gita Summarized",
            titleSanskrit = "साङ्ख्ययोगः",
            summary = "Krishna begins His teachings, explaining the eternal nature of the soul, duty (dharma), and selfless action.",
            totalVerses = 72
        ),
        Chapter(
            workId = "gita",
            chapterNumber = 3,
            titleEnglish = "Karma Yoga",
            titleSanskrit = "कर्मयोगः",
            summary = "The path of selfless action performed without attached fruits for the welfare of the world.",
            totalVerses = 43
        )
    )

    private val initialVerses = listOf(
        Verse(
            id = "gita_2_47",
            workId = "gita",
            chapterNumber = 2,
            verseNumber = 47,
            sanskritText = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि॥",
            transliteration = "karmaṇy-evādhikāras te mā phaleṣu kadācana |\nmā karma-phala-hetur bhūr mā te saṅgo 'stv akarmaṇi ||",
            translationEnglish = "You have a right to perform your prescribed duty, but never to its fruits. Never consider yourself the cause of the results of your activities, nor be attached to inaction.",
            translationHindi = "तुम्हारा अधिकार केवल कर्म करने में है, उसके फलों में कभी नहीं। इसलिए कर्म के फल का हेतु मत बनो और न ही अकर्म में तुम्हारी आसक्ति हो।",
            commentary = "Focus on the execution of prescribed duties with sincerity. Anxiety about outcomes distracts from performing excellence today.",
            sourceAttribution = "Bhagavad Gita 2.47 - Traditional Sanskrit Text",
            isBookmarked = true
        ),
        Verse(
            id = "gita_2_14",
            workId = "gita",
            chapterNumber = 2,
            verseNumber = 14,
            sanskritText = "मात्रास्पर्शास्तु कौन्तेय शीतोष्णसुखदुःखदाः।\nआगमापायिनोऽनित्यास्तांस्तितिक्षस्व भारत॥",
            transliteration = "mātrā-sparśās tu kaunteya śītoṣṇa-sukha-duḥkha-dāḥ |\nāgamāpāyino 'nityās tāṁs titikṣasva bhārata ||",
            translationEnglish = "O son of Kunti, the contact of the senses with their objects gives rise to cold and heat, pleasure and pain. They come and go, impermanent; endure them patiently, O Bharata.",
            translationHindi = "हे कुन्तीपुत्र! इन्द्रियों और विषयों का संयोग शीत-उष्ण तथा सुख-दुःख देने वाला है। वे आने-जाने वाले और अनित्य हैं, उन्हें सहन करो।",
            commentary = "Outer circumstances and fleeting emotional weather should not disturb inner composure.",
            sourceAttribution = "Bhagavad Gita 2.14 - Traditional Sanskrit Text",
            isBookmarked = false
        ),
        Verse(
            id = "gita_3_19",
            workId = "gita",
            chapterNumber = 3,
            verseNumber = 19,
            sanskritText = "तस्मादसक्तः सततम् कार्यम् कर्म समाचर।\nअसक्तो ह्याचरन्कर्म परमाप्नोति पूरुषः॥",
            transliteration = "tasmād asaktaḥ satataṁ kāryaṁ karma samācara |\nasakto hy ācaran karma param āpnoti pūruṣaḥ ||",
            translationEnglish = "Therefore, without attachment, perform always the work that ought to be done; for by performing work without attachment, a person attains the Supreme.",
            translationHindi = "इसलिए आसक्ति से रहित होकर सदा कर्तव्य कर्म का अच्छी तरह आचरण करो, क्योंकि आसक्तिरहित होकर कर्म करता हुआ मनुष्य परमात्मा को प्राप्त होता है।",
            commentary = "Selfless service uplifting others without personal ego leads to ultimate spiritual fulfillment.",
            sourceAttribution = "Bhagavad Gita 3.19 - Traditional Sanskrit Text",
            isBookmarked = false
        )
    )

    private val versesState = MutableStateFlow(initialVerses)

    override fun getChapters(work: ScriptureWork): Flow<List<Chapter>> {
        return MutableStateFlow(sampleChapters.filter { it.workId == work.id })
    }

    override fun getVersesForChapter(workId: String, chapterNumber: Int): Flow<List<Verse>> {
        return versesState.map { list ->
            list.filter { it.workId == workId && it.chapterNumber == chapterNumber }
        }
    }

    override suspend fun getVerse(workId: String, chapterNumber: Int, verseNumber: Int): Verse? {
        return versesState.value.firstOrNull {
            it.workId == workId && it.chapterNumber == chapterNumber && it.verseNumber == verseNumber
        }
    }

    override fun searchLocalScriptures(query: String): Flow<List<Verse>> {
        return versesState.map { list ->
            if (query.isBlank()) list
            else list.filter { verse ->
                verse.translationEnglish.contains(query, ignoreCase = true) ||
                verse.translationHindi.contains(query, ignoreCase = true) ||
                verse.sanskritText.contains(query) ||
                verse.transliteration.contains(query, ignoreCase = true)
            }
        }
    }

    override fun getBookmarkedVerses(): Flow<List<Verse>> {
        return versesState.map { list -> list.filter { it.isBookmarked } }
    }

    override suspend fun setVerseBookmark(verseId: String, isBookmarked: Boolean, note: String?) {
        versesState.value = versesState.value.map { verse ->
            if (verse.id == verseId) verse.copy(isBookmarked = isBookmarked, personalNote = note) else verse
        }
    }

    override suspend fun updateBookmarkNote(verseId: String, note: String?) {
        versesState.value = versesState.value.map { verse ->
            if (verse.id == verseId) verse.copy(personalNote = note) else verse
        }
    }

    override suspend fun getDailyVerse(): Verse? {
        return versesState.value.firstOrNull()
    }
}
