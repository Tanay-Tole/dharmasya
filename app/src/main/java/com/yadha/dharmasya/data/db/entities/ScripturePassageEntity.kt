package com.yadha.dharmasya.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scripture_passages",
    foreignKeys = [
        ForeignKey(
            entity = ScriptureBookEntity::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ScriptureEditionEntity::class,
            parentColumns = ["editionId"],
            childColumns = ["editionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId"), Index("editionId"), Index("chapterNumber", "verseNumber")]
)
data class ScripturePassageEntity(
    @PrimaryKey
    val passageId: String,
    val bookId: String,
    val editionId: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val originalText: String,
    val transliteration: String? = null
)
