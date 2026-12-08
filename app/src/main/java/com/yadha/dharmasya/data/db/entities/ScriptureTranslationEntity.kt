package com.yadha.dharmasya.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scripture_translations",
    foreignKeys = [
        ForeignKey(
            entity = ScripturePassageEntity::class,
            parentColumns = ["passageId"],
            childColumns = ["passageId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("passageId"), Index("languageCode")]
)
data class ScriptureTranslationEntity(
    @PrimaryKey
    val translationId: String,
    val passageId: String,
    val languageCode: String,
    val translatedText: String,
    val translator: String,
    val sourceMetadata: String
)
