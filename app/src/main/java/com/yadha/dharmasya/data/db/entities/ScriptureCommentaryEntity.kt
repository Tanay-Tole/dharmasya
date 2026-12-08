package com.yadha.dharmasya.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scripture_commentaries",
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
data class ScriptureCommentaryEntity(
    @PrimaryKey
    val commentaryId: String,
    val passageId: String,
    val languageCode: String,
    val explanation: String,
    val author: String,
    val sourceMetadata: String
)
