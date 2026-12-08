package com.yadha.dharmasya.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scripture_books",
    foreignKeys = [
        ForeignKey(
            entity = ScriptureEditionEntity::class,
            parentColumns = ["editionId"],
            childColumns = ["editionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("editionId")]
)
data class ScriptureBookEntity(
    @PrimaryKey
    val bookId: String,
    val editionId: String,
    val title: String,
    val sequence: Int,
    val parentHierarchy: String? = null
)
