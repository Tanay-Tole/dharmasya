package com.yadha.dharmasya.data.db.importer

import android.content.Context
import com.yadha.dharmasya.data.db.DharmasyaDatabase
import com.yadha.dharmasya.data.db.entities.ScriptureBookEntity
import com.yadha.dharmasya.data.db.entities.ScriptureCommentaryEntity
import com.yadha.dharmasya.data.db.entities.ScriptureEditionEntity
import com.yadha.dharmasya.data.db.entities.ScripturePassageEntity
import com.yadha.dharmasya.data.db.entities.ScriptureTranslationEntity
import com.yadha.dharmasya.data.db.entities.ScriptureWorkEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ScriptureDatasetImporter(
    private val database: DharmasyaDatabase
) {

    suspend fun importFromAssets(context: Context, assetPath: String) = withContext(Dispatchers.IO) {
        val jsonString = context.assets.open(assetPath).bufferedReader().use { it.readText() }
        importFromJsonString(jsonString)
    }

    suspend fun importFromJsonString(jsonString: String) = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonString)
        val dao = database.scriptureDao()

        // 1. Work
        if (root.has("work")) {
            val wObj = root.getJSONObject("work")
            val work = ScriptureWorkEntity(
                workId = wObj.getString("workId"),
                titleEnglish = wObj.getString("titleEnglish"),
                titleDevanagari = wObj.getString("titleDevanagari"),
                tradition = wObj.optString("tradition", "Itihasa"),
                description = wObj.optString("description", "")
            )
            dao.insertWork(work)
        }

        // 2. Edition
        if (root.has("edition")) {
            val eObj = root.getJSONObject("edition")
            val edition = ScriptureEditionEntity(
                editionId = eObj.getString("editionId"),
                workId = eObj.getString("workId"),
                editionName = eObj.getString("editionName"),
                language = eObj.optString("language", "sa"),
                sourceAttribution = eObj.optString("sourceAttribution", "Traditional Text"),
                licenseMetadata = eObj.optString("licenseMetadata", "Public Domain")
            )
            dao.insertEdition(edition)
        }

        // 3. Books
        if (root.has("books")) {
            val booksArr = root.getJSONArray("books")
            val booksList = mutableListOf<ScriptureBookEntity>()
            for (i in 0 until booksArr.length()) {
                val bObj = booksArr.getJSONObject(i)
                booksList.add(
                    ScriptureBookEntity(
                        bookId = bObj.getString("bookId"),
                        editionId = bObj.getString("editionId"),
                        title = bObj.getString("title"),
                        sequence = bObj.getInt("sequence"),
                        parentHierarchy = if (bObj.has("parentHierarchy")) bObj.getString("parentHierarchy") else null
                    )
                )
            }
            dao.insertBooks(booksList)
        }

        // 4. Passages, Translations, Commentaries
        if (root.has("passages")) {
            val passagesArr = root.getJSONArray("passages")
            val passagesList = mutableListOf<ScripturePassageEntity>()
            val translationsList = mutableListOf<ScriptureTranslationEntity>()
            val commentariesList = mutableListOf<ScriptureCommentaryEntity>()

            for (i in 0 until passagesArr.length()) {
                val pObj = passagesArr.getJSONObject(i)
                val passageId = pObj.getString("passageId")

                passagesList.add(
                    ScripturePassageEntity(
                        passageId = passageId,
                        bookId = pObj.getString("bookId"),
                        editionId = pObj.getString("editionId"),
                        chapterNumber = pObj.getInt("chapterNumber"),
                        verseNumber = pObj.getInt("verseNumber"),
                        originalText = pObj.getString("originalText"),
                        transliteration = pObj.optString("transliteration", null)
                    )
                )

                if (pObj.has("translations")) {
                    val transArr = pObj.getJSONArray("translations")
                    for (t in 0 until transArr.length()) {
                        val tObj = transArr.getJSONObject(t)
                        translationsList.add(
                            ScriptureTranslationEntity(
                                translationId = tObj.getString("translationId"),
                                passageId = passageId,
                                languageCode = tObj.getString("languageCode"),
                                translatedText = tObj.getString("translatedText"),
                                translator = tObj.optString("translator", "Standard"),
                                sourceMetadata = tObj.optString("sourceMetadata", "")
                            )
                        )
                    }
                }

                if (pObj.has("commentaries")) {
                    val commArr = pObj.getJSONArray("commentaries")
                    for (c in 0 until commArr.length()) {
                        val cObj = commArr.getJSONObject(c)
                        commentariesList.add(
                            ScriptureCommentaryEntity(
                                commentaryId = cObj.getString("commentaryId"),
                                passageId = passageId,
                                languageCode = cObj.optString("languageCode", "en"),
                                explanation = cObj.getString("explanation"),
                                author = cObj.optString("author", "Traditional"),
                                sourceMetadata = cObj.optString("sourceMetadata", "")
                            )
                        )
                    }
                }
            }

            dao.insertPassages(passagesList)
            dao.insertTranslations(translationsList)
            dao.insertCommentaries(commentariesList)
        }
    }
}
